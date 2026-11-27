package com.example.satuhati.data.remote.service

import com.example.satuhati.domain.model.Couple
import com.example.satuhati.domain.model.CoupleStatus
import com.example.satuhati.domain.model.User
import com.example.satuhati.domain.model.UserRole
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreCoupleService(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val usersCollection = firestore.collection("users")
    private val couplesCollection = firestore.collection("couples")

    suspend fun saveUser(user: User) {
        val userMap = hashMapOf(
            "id" to user.id,
            "name" to user.name,
            "email" to user.email,
            "role" to user.role.name,
            "coupleId" to user.coupleId,
            "partnerId" to user.partnerId,
            "partnerName" to user.partnerName,
            "pairingCode" to user.pairingCode
        )
        usersCollection.document(user.id).set(userMap, SetOptions.merge()).await()
    }

    suspend fun clearUserCoupleInfo(userId: String) {
        val updates = hashMapOf<String, Any?>(
            "coupleId" to null,
            "partnerId" to null,
            "partnerName" to null
        )
        usersCollection.document(userId).set(updates, SetOptions.merge()).await()
    }

    suspend fun getUser(userId: String): User? {
        val doc = usersCollection.document(userId).get().await()
        if (!doc.exists()) return null
        return doc.toUser(userId)
    }

    fun observeUser(userId: String): Flow<User?> = callbackFlow {
        val listener: ListenerRegistration = usersCollection.document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    trySend(snapshot.toUser(userId))
                } else {
                    trySend(null)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun createOrUpdateCouple(couple: Couple) {
        val coupleMap = hashMapOf(
            "id" to couple.id,
            "wifeId" to couple.wifeId,
            "wifeName" to couple.wifeName,
            "wifeEmail" to couple.wifeEmail,
            "husbandId" to couple.husbandId,
            "husbandName" to couple.husbandName,
            "husbandEmail" to couple.husbandEmail,
            "pairingCode" to couple.pairingCode,
            "status" to couple.status.name,
            "pregnancyStartDate" to couple.pregnancyStartDate,
            "createdAt" to couple.createdAt
        )
        couplesCollection.document(couple.id).set(coupleMap, SetOptions.merge()).await()
    }

    suspend fun updatePregnancyStartDate(coupleId: String, pregnancyStartDate: Long) {
        val updates = hashMapOf<String, Any>(
            "pregnancyStartDate" to pregnancyStartDate
        )
        couplesCollection.document(coupleId).set(updates, SetOptions.merge()).await()
    }

    suspend fun getCoupleByCode(code: String): Couple? {
        val normalized = code.uppercase().trim()
        val snapshot = couplesCollection
            .whereEqualTo("pairingCode", normalized)
            .get()
            .await()

        if (snapshot.isEmpty) return null
        val doc = snapshot.documents.first()
        return doc.toCouple(fallbackCode = normalized)
    }

    suspend fun getCoupleByWifeId(wifeId: String): Couple? {
        val snapshot = couplesCollection
            .whereEqualTo("wifeId", wifeId)
            .get()
            .await()

        if (snapshot.isEmpty) return null
        val couples = snapshot.documents.map { it.toCouple() }
        return couples.firstOrNull { it.status == CoupleStatus.CONNECTED }
            ?: couples.maxByOrNull { it.createdAt }
    }

    suspend fun getCoupleByHusbandId(husbandId: String): Couple? {
        val snapshot = couplesCollection
            .whereEqualTo("husbandId", husbandId)
            .get()
            .await()

        if (snapshot.isEmpty) return null
        val couples = snapshot.documents.map { it.toCouple() }
        return couples.firstOrNull { it.status == CoupleStatus.CONNECTED }
            ?: couples.firstOrNull { it.status == CoupleStatus.PENDING_APPROVAL }
            ?: couples.maxByOrNull { it.createdAt }
    }

    suspend fun getCouple(coupleId: String): Couple? {
        val doc = couplesCollection.document(coupleId).get().await()
        if (!doc.exists()) return null
        return doc.toCouple(fallbackId = coupleId)
    }

    fun observeCouple(coupleId: String): Flow<Couple?> = callbackFlow {
        val listener: ListenerRegistration = couplesCollection.document(coupleId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    trySend(snapshot.toCouple(fallbackId = coupleId))
                } else {
                    trySend(null)
                }
            }
        awaitClose { listener.remove() }
    }

    private fun DocumentSnapshot.toUser(fallbackId: String = id): User {
        return User(
            id = getString("id") ?: fallbackId,
            name = getString("name") ?: "",
            email = getString("email") ?: "",
            role = try {
                UserRole.valueOf(getString("role") ?: "ISTRI")
            } catch (_: Exception) {
                UserRole.ISTRI
            },
            coupleId = getString("coupleId"),
            partnerId = getString("partnerId"),
            partnerName = getString("partnerName"),
            pairingCode = getString("pairingCode")
        )
    }

    private fun DocumentSnapshot.toCouple(
        fallbackId: String = id,
        fallbackCode: String = ""
    ): Couple {
        return Couple(
            id = getString("id") ?: fallbackId,
            wifeId = getString("wifeId") ?: "",
            wifeName = getString("wifeName") ?: "",
            wifeEmail = getString("wifeEmail") ?: "",
            husbandId = getString("husbandId"),
            husbandName = getString("husbandName"),
            husbandEmail = getString("husbandEmail"),
            pairingCode = getString("pairingCode") ?: fallbackCode,
            status = try {
                CoupleStatus.valueOf(getString("status") ?: "CODE_GENERATED")
            } catch (_: Exception) {
                CoupleStatus.CODE_GENERATED
            },
            pregnancyStartDate = getLong("pregnancyStartDate"),
            createdAt = getLong("createdAt") ?: System.currentTimeMillis()
        )
    }
}
