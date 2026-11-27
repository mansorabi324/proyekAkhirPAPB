package com.example.satuhati.domain.repository

import com.example.satuhati.core.common.Resource
import com.example.satuhati.domain.model.Couple
import com.example.satuhati.domain.model.User
import com.example.satuhati.domain.model.UserRole
import kotlinx.coroutines.flow.Flow

data class AuthSession(
    val user: User,
    val couple: Couple?
)

interface IAuthRepository {
    fun loginWithEmail(email: String, password: String): Flow<Resource<AuthSession>>
    fun sendSignInLinkToEmail(email: String): Flow<Resource<Unit>>
    fun registerWithEmail(name: String, email: String, password: String, role: UserRole): Flow<Resource<AuthSession>>
    fun observeAuthSession(): Flow<AuthSession?>
    fun hasActiveFirebaseSession(): Boolean
    fun getLastUsedEmail(): Flow<String>
    fun getCurrentUser(): Flow<User?>
    fun generatePairingCode(user: User): Flow<Resource<Couple>>
    fun requestLinkWithCode(husband: User, code: String): Flow<Resource<Couple>>
    fun acceptLinkRequest(coupleId: String): Flow<Resource<Couple>>
    fun rejectLinkRequest(coupleId: String): Flow<Resource<Unit>>
    fun updatePregnancyStartDate(coupleId: String, pregnancyStartDate: Long): Flow<Resource<Couple>>
    fun observeCouple(coupleId: String): Flow<Couple?>
    fun observeUser(userId: String): Flow<User?>
    suspend fun logout()
}
