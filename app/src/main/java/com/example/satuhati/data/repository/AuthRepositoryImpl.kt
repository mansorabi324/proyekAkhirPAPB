package com.example.satuhati.data.repository

import com.example.satuhati.core.common.Resource
import com.example.satuhati.data.local.AuthPreferencesDataStore
import com.example.satuhati.data.remote.service.FirebaseAuthService
import com.example.satuhati.data.remote.service.FirestoreCoupleService
import com.example.satuhati.domain.model.Couple
import com.example.satuhati.domain.model.CoupleStatus
import com.example.satuhati.domain.model.User
import com.example.satuhati.domain.model.UserRole
import com.example.satuhati.domain.repository.AuthSession
import com.example.satuhati.domain.repository.IAuthRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.security.SecureRandom
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class AuthRepositoryImpl(
    private val authService: FirebaseAuthService,
    private val firestoreService: FirestoreCoupleService,
    private val authPreferencesDataStore: AuthPreferencesDataStore
) : IAuthRepository {

    override fun hasActiveFirebaseSession(): Boolean {
        return authService.currentUser != null
    }

    override fun getLastUsedEmail(): Flow<String> {
        return authPreferencesDataStore.lastUsedEmail
    }

    override fun loginWithEmail(email: String, password: String): Flow<Resource<AuthSession>> = flow {
        emit(Resource.Loading)
        try {
            val firebaseUser = authService.loginWithEmail(email, password)
            authPreferencesDataStore.saveLastUsedEmail(email)
            var user = firestoreService.getUser(firebaseUser.uid)
            if (user == null) {
                user = User(
                    id = firebaseUser.uid,
                    name = firebaseUser.displayName ?: email.substringBefore("@"),
                    email = email,
                    role = UserRole.ISTRI
                )
                firestoreService.saveUser(user)
            }

            val session = resolveAndSyncSession(user)
            emit(Resource.Success(session))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Gagal masuk ke akun."))
        }
    }

    override fun sendSignInLinkToEmail(email: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            authService.sendSignInLinkToEmail(email)
            authPreferencesDataStore.saveLastUsedEmail(email)
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Gagal mengirimkan tautan masuk ke email."))
        }
    }

    override fun registerWithEmail(
        name: String,
        email: String,
        password: String,
        role: UserRole
    ): Flow<Resource<AuthSession>> = flow {
        emit(Resource.Loading)
        try {
            val firebaseUser = authService.registerWithEmail(email, password)
            authPreferencesDataStore.saveLastUsedEmail(email)
            if (role == UserRole.ISTRI) {
                val coupleId = UUID.randomUUID().toString()
                val code = generateUnique6DigitCode()
                val couple = Couple(
                    id = coupleId,
                    wifeId = firebaseUser.uid,
                    wifeName = name,
                    wifeEmail = email,
                    pairingCode = code,
                    status = CoupleStatus.CODE_GENERATED
                )
                val user = User(
                    id = firebaseUser.uid,
                    name = name,
                    email = email,
                    role = role,
                    coupleId = coupleId,
                    pairingCode = code
                )
                // Save couple before user so session listeners see both immediately
                firestoreService.createOrUpdateCouple(couple)
                firestoreService.saveUser(user)
                emit(Resource.Success(AuthSession(user = user, couple = couple)))
            } else {
                val user = User(
                    id = firebaseUser.uid,
                    name = name,
                    email = email,
                    role = role
                )
                firestoreService.saveUser(user)
                emit(Resource.Success(AuthSession(user = user, couple = null)))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Pendaftaran gagal."))
        }
    }

    override fun observeAuthSession(): Flow<AuthSession?> {
        return authService.observeAuthState().flatMapLatest { firebaseUser ->
            if (firebaseUser == null) {
                flowOf(null)
            } else {
                firestoreService.observeUser(firebaseUser.uid).flatMapLatest { user ->
                    if (user == null) {
                        flowOf(null)
                    } else {
                        val coupleId = user.coupleId
                        if (!coupleId.isNullOrBlank()) {
                            firestoreService.observeCouple(coupleId).map { couple ->
                                AuthSession(user = user, couple = couple)
                            }
                        } else {
                            flow {
                                val resolved = resolveAndSyncSession(user)
                                if (resolved.couple != null && resolved.user.coupleId != null) {
                                    firestoreService.observeCouple(resolved.user.coupleId).collect { liveCouple ->
                                        emit(AuthSession(user = resolved.user, couple = liveCouple))
                                    }
                                } else {
                                    emit(AuthSession(user = resolved.user, couple = null))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun getCurrentUser(): Flow<User?> {
        return observeAuthSession().map { it?.user }
    }

    /**
     * Explicitly regenerates the wife's pairing code when requested by the user.
     * Existing pairing codes are never modified unless this function is explicitly called.
     */
    override fun generatePairingCode(user: User): Flow<Resource<Couple>> = flow {
        emit(Resource.Loading)
        try {
            val existingCouple = user.coupleId?.let { firestoreService.getCouple(it) }
                ?: firestoreService.getCoupleByWifeId(user.id)

            // Never break an already connected couple
            if (existingCouple != null && existingCouple.status == CoupleStatus.CONNECTED) {
                emit(Resource.Success(existingCouple))
                return@flow
            }

            // If there was a pending husband request on the old code, clear their pending link
            existingCouple?.husbandId?.let { pendingHusbandId ->
                firestoreService.clearUserCoupleInfo(pendingHusbandId)
            }

            val code = generateUnique6DigitCode(excludeCode = existingCouple?.pairingCode)
            val coupleId = existingCouple?.id ?: user.coupleId ?: UUID.randomUUID().toString()
            val couple = Couple(
                id = coupleId,
                wifeId = user.id,
                wifeName = user.name,
                wifeEmail = user.email,
                husbandId = null,
                husbandName = null,
                husbandEmail = null,
                pairingCode = code,
                status = CoupleStatus.CODE_GENERATED,
                pregnancyStartDate = existingCouple?.pregnancyStartDate,
                createdAt = existingCouple?.createdAt ?: System.currentTimeMillis()
            )
            firestoreService.createOrUpdateCouple(couple)

            val updatedUser = user.copy(
                coupleId = coupleId,
                pairingCode = code,
                partnerId = null,
                partnerName = null
            )
            firestoreService.saveUser(updatedUser)

            emit(Resource.Success(couple))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Gagal membuat kode pasangan."))
        }
    }

    override fun requestLinkWithCode(husband: User, code: String): Flow<Resource<Couple>> = flow {
        emit(Resource.Loading)
        try {
            val couple = firestoreService.getCoupleByCode(code)
                ?: throw Exception("Kode undangan tidak ditemukan. Pastikan kode dimasukkan dengan benar.")

            if (couple.status == CoupleStatus.CONNECTED && couple.husbandId != husband.id) {
                throw Exception("Kode undangan ini sudah terhubung dengan akun pasangan lain.")
            }

            val updatedCouple = couple.copy(
                husbandId = husband.id,
                husbandName = husband.name,
                husbandEmail = husband.email,
                status = CoupleStatus.PENDING_APPROVAL
            )
            firestoreService.createOrUpdateCouple(updatedCouple)

            val updatedHusband = husband.copy(
                coupleId = couple.id,
                partnerId = couple.wifeId,
                partnerName = couple.wifeName
            )
            firestoreService.saveUser(updatedHusband)

            emit(Resource.Success(updatedCouple))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Gagal menautkan kode pasangan."))
        }
    }

    override fun acceptLinkRequest(coupleId: String): Flow<Resource<Couple>> = flow {
        emit(Resource.Loading)
        try {
            val couple = firestoreService.getCouple(coupleId)
                ?: throw Exception("Data pasangan tidak ditemukan.")

            val connectedCouple = couple.copy(status = CoupleStatus.CONNECTED)
            firestoreService.createOrUpdateCouple(connectedCouple)

            // Update wife's partner info in Firestore
            val wife = firestoreService.getUser(couple.wifeId)
            if (wife != null) {
                val updatedWife = wife.copy(
                    partnerId = couple.husbandId,
                    partnerName = couple.husbandName,
                    coupleId = coupleId,
                    pairingCode = couple.pairingCode
                )
                firestoreService.saveUser(updatedWife)
            }

            // Update husband's partner info in Firestore
            couple.husbandId?.let { hId ->
                val husband = firestoreService.getUser(hId)
                if (husband != null) {
                    val updatedHusband = husband.copy(
                        partnerId = couple.wifeId,
                        partnerName = couple.wifeName,
                        coupleId = coupleId
                    )
                    firestoreService.saveUser(updatedHusband)
                }
            }

            emit(Resource.Success(connectedCouple))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Gagal menerima permintaan."))
        }
    }

    override fun rejectLinkRequest(coupleId: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            val couple = firestoreService.getCouple(coupleId)
                ?: throw Exception("Data pasangan tidak ditemukan.")

            // Clear husband's pending couple reference so he can try again
            couple.husbandId?.let { hId ->
                firestoreService.clearUserCoupleInfo(hId)
            }

            // Reset couple to CODE_GENERATED while preserving wife's existing pairing code
            val resetCouple = couple.copy(
                husbandId = null,
                husbandName = null,
                husbandEmail = null,
                status = CoupleStatus.CODE_GENERATED
            )
            firestoreService.createOrUpdateCouple(resetCouple)
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Gagal menolak permintaan."))
        }
    }

    override fun updatePregnancyStartDate(
        coupleId: String,
        pregnancyStartDate: Long
    ): Flow<Resource<Couple>> = flow {
        emit(Resource.Loading)
        try {
            firestoreService.updatePregnancyStartDate(coupleId, pregnancyStartDate)
            val updatedCouple = firestoreService.getCouple(coupleId)
                ?: throw Exception("Data pasangan tidak ditemukan.")
            emit(Resource.Success(updatedCouple))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Gagal menyimpan tanggal kehamilan."))
        }
    }

    override fun observeCouple(coupleId: String): Flow<Couple?> {
        return firestoreService.observeCouple(coupleId)
    }

    override fun observeUser(userId: String): Flow<User?> {
        return firestoreService.observeUser(userId)
    }

    override suspend fun logout() {
        // Persist last used email locally before signing out; all user & couple data remains in Firestore
        authService.currentUser?.email?.let { currentEmail ->
            authPreferencesDataStore.saveLastUsedEmail(currentEmail)
        }
        authService.signOut()
    }

    private suspend fun resolveAndSyncSession(user: User): AuthSession {
        var couple = user.coupleId?.takeIf { it.isNotBlank() }?.let {
            firestoreService.getCouple(it)
        }

        if (couple == null) {
            couple = if (user.role == UserRole.ISTRI) {
                firestoreService.getCoupleByWifeId(user.id)
            } else {
                firestoreService.getCoupleByHusbandId(user.id)
            }
        }

        // For an existing wife account that has never had a couple doc in Firestore, create one once
        if (couple == null && user.role == UserRole.ISTRI) {
            val coupleId = user.coupleId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
            val code = user.pairingCode?.takeIf { it.isNotBlank() } ?: generateUnique6DigitCode()
            val newCouple = Couple(
                id = coupleId,
                wifeId = user.id,
                wifeName = user.name,
                wifeEmail = user.email,
                pairingCode = code,
                status = CoupleStatus.CODE_GENERATED
            )
            firestoreService.createOrUpdateCouple(newCouple)
            val updatedUser = user.copy(coupleId = coupleId, pairingCode = code)
            firestoreService.saveUser(updatedUser)
            return AuthSession(user = updatedUser, couple = newCouple)
        }

        if (couple != null) {
            val syncedUser = if (user.role == UserRole.ISTRI) {
                user.copy(
                    coupleId = couple.id,
                    pairingCode = couple.pairingCode,
                    partnerId = if (couple.status == CoupleStatus.CONNECTED) couple.husbandId else user.partnerId,
                    partnerName = if (couple.status == CoupleStatus.CONNECTED) couple.husbandName else user.partnerName
                )
            } else {
                user.copy(
                    coupleId = couple.id,
                    partnerId = couple.wifeId,
                    partnerName = couple.wifeName
                )
            }

            if (syncedUser != user) {
                firestoreService.saveUser(syncedUser)
            }
            return AuthSession(user = syncedUser, couple = couple)
        }

        return AuthSession(user = user, couple = null)
    }

    private suspend fun generateUnique6DigitCode(excludeCode: String? = null): String {
        repeat(10) {
            val candidate = generateRandom6DigitCode()
            if (candidate != excludeCode && firestoreService.getCoupleByCode(candidate) == null) {
                return candidate
            }
        }
        return generateRandom6DigitCode()
    }

    private fun generateRandom6DigitCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val random = SecureRandom()
        return (1..6)
            .map { chars[random.nextInt(chars.length)] }
            .joinToString("")
    }
}
