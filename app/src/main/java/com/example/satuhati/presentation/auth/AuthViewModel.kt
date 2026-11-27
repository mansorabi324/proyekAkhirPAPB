package com.example.satuhati.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.satuhati.core.common.Resource
import com.example.satuhati.domain.model.Couple
import com.example.satuhati.domain.model.CoupleStatus
import com.example.satuhati.domain.model.User
import com.example.satuhati.domain.model.UserRole
import com.example.satuhati.domain.repository.IAuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

data class AuthUiState(
    val currentUser: User? = null,
    val currentCouple: Couple? = null,
    val lastUsedEmail: String = "",
    val isSessionInitializing: Boolean = true,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val emailLinkSent: Boolean = false,
    val isLoginSuccess: Boolean = false,
    val isRegisterSuccess: Boolean = false,
    val isPairingSuccess: Boolean = false,
    val isUpdatingPregnancyDate: Boolean = false,
    val isPregnancyDateSaved: Boolean = false
)

class AuthViewModel(
    private val authRepository: IAuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(isSessionInitializing = authRepository.hasActiveFirebaseSession())
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        observeAuthSession()
        observeLastUsedEmail()
    }

    private fun observeLastUsedEmail() {
        authRepository.getLastUsedEmail()
            .onEach { email ->
                _uiState.value = _uiState.value.copy(lastUsedEmail = email)
            }
            .launchIn(viewModelScope)
    }

    private fun observeAuthSession() {
        authRepository.observeAuthSession()
            .onEach { session ->
                if (session != null) {
                    _uiState.value = _uiState.value.copy(
                        currentUser = session.user,
                        currentCouple = session.couple,
                        isSessionInitializing = false,
                        isPairingSuccess = session.couple?.status == CoupleStatus.CONNECTED
                    )
                } else {
                    // Only clear session state if we are not mid-auth mutation (e.g. registration writing user doc)
                    val isBusyAuthenticating = _uiState.value.isLoading && _uiState.value.currentUser == null
                    if (!isBusyAuthenticating) {
                        _uiState.value = _uiState.value.copy(
                            currentUser = null,
                            currentCouple = null,
                            isSessionInitializing = false,
                            isPairingSuccess = false
                        )
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Email dan kata sandi wajib diisi.")
            return
        }

        authRepository.loginWithEmail(email.trim(), pass.trim())
            .onEach { res ->
                when (res) {
                    is Resource.Loading -> _uiState.value = _uiState.value.copy(
                        isLoading = true,
                        errorMessage = null
                    )
                    is Resource.Success -> {
                        val session = res.data
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isSessionInitializing = false,
                            currentUser = session.user,
                            currentCouple = session.couple,
                            isLoginSuccess = true,
                            isPairingSuccess = session.couple?.status == CoupleStatus.CONNECTED
                        )
                    }
                    is Resource.Error -> _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = res.message
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun sendEmailLink(email: String) {
        if (email.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Email wajib diisi.")
            return
        }

        authRepository.sendSignInLinkToEmail(email.trim())
            .onEach { res ->
                when (res) {
                    is Resource.Loading -> _uiState.value = _uiState.value.copy(
                        isLoading = true,
                        errorMessage = null
                    )
                    is Resource.Success -> _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        emailLinkSent = true,
                        successMessage = "Tautan masuk telah dikirim ke $email"
                    )
                    is Resource.Error -> _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = res.message
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun register(name: String, email: String, pass: String, confirmPass: String, role: UserRole) {
        if (name.isBlank() || email.isBlank() || pass.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Semua kolom wajib diisi.")
            return
        }
        if (pass.length < 8) {
            _uiState.value = _uiState.value.copy(errorMessage = "Kata sandi minimal 8 karakter.")
            return
        }
        if (pass != confirmPass) {
            _uiState.value = _uiState.value.copy(errorMessage = "Konfirmasi kata sandi tidak cocok.")
            return
        }

        authRepository.registerWithEmail(name.trim(), email.trim(), pass.trim(), role)
            .onEach { res ->
                when (res) {
                    is Resource.Loading -> _uiState.value = _uiState.value.copy(
                        isLoading = true,
                        errorMessage = null
                    )
                    is Resource.Success -> {
                        val session = res.data
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isSessionInitializing = false,
                            currentUser = session.user,
                            currentCouple = session.couple,
                            isRegisterSuccess = true,
                            isPairingSuccess = session.couple?.status == CoupleStatus.CONNECTED
                        )
                    }
                    is Resource.Error -> _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = res.message
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun generatePairingCode() {
        val user = _uiState.value.currentUser ?: return
        authRepository.generatePairingCode(user)
            .onEach { res ->
                when (res) {
                    is Resource.Loading -> _uiState.value = _uiState.value.copy(
                        isLoading = true,
                        errorMessage = null
                    )
                    is Resource.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            currentCouple = res.data,
                            currentUser = _uiState.value.currentUser?.copy(
                                coupleId = res.data.id,
                                pairingCode = res.data.pairingCode
                            ),
                            isPairingSuccess = res.data.status == CoupleStatus.CONNECTED
                        )
                    }
                    is Resource.Error -> _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = res.message
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun submitPairingCode(code: String) {
        val user = _uiState.value.currentUser ?: return
        if (code.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Masukkan kode undangan.")
            return
        }

        authRepository.requestLinkWithCode(user, code.trim())
            .onEach { res ->
                when (res) {
                    is Resource.Loading -> _uiState.value = _uiState.value.copy(
                        isLoading = true,
                        errorMessage = null
                    )
                    is Resource.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            currentCouple = res.data,
                            successMessage = "Permintaan berhasil dikirim ke istri."
                        )
                    }
                    is Resource.Error -> _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = res.message
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun acceptRequest() {
        val coupleId = _uiState.value.currentCouple?.id ?: return
        authRepository.acceptLinkRequest(coupleId)
            .onEach { res ->
                when (res) {
                    is Resource.Loading -> _uiState.value = _uiState.value.copy(
                        isLoading = true,
                        errorMessage = null
                    )
                    is Resource.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            currentCouple = res.data,
                            isPairingSuccess = true,
                            successMessage = "Akun berhasil dihubungkan!"
                        )
                    }
                    is Resource.Error -> _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = res.message
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun rejectRequest() {
        val coupleId = _uiState.value.currentCouple?.id ?: return
        authRepository.rejectLinkRequest(coupleId)
            .onEach { res ->
                when (res) {
                    is Resource.Loading -> _uiState.value = _uiState.value.copy(
                        isLoading = true,
                        errorMessage = null
                    )
                    is Resource.Success -> _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Permintaan ditolak."
                    )
                    is Resource.Error -> _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = res.message
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun updatePregnancyStartDate(pregnancyStartDate: Long) {
        val user = _uiState.value.currentUser
        if (user?.role != UserRole.ISTRI) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Hanya akun istri yang dapat mengatur tanggal kehamilan."
            )
            return
        }
        val coupleId = _uiState.value.currentCouple?.id ?: user.coupleId
        if (coupleId.isNullOrBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Data pasangan belum ditemukan."
            )
            return
        }

        authRepository.updatePregnancyStartDate(coupleId, pregnancyStartDate)
            .onEach { res ->
                when (res) {
                    is Resource.Loading -> _uiState.value = _uiState.value.copy(
                        isUpdatingPregnancyDate = true,
                        isPregnancyDateSaved = false,
                        errorMessage = null,
                        successMessage = null
                    )
                    is Resource.Success -> _uiState.value = _uiState.value.copy(
                        isUpdatingPregnancyDate = false,
                        isPregnancyDateSaved = true,
                        currentCouple = res.data,
                        successMessage = "Tanggal kehamilan berhasil disimpan!"
                    )
                    is Resource.Error -> _uiState.value = _uiState.value.copy(
                        isUpdatingPregnancyDate = false,
                        isPregnancyDateSaved = false,
                        errorMessage = res.message
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun resetPregnancyDateSavedFlag() {
        _uiState.value = _uiState.value.copy(isPregnancyDateSaved = false)
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }

    fun logout() {
        viewModelScope.launch {
            val preservedEmail = _uiState.value.currentUser?.email
                ?.takeIf { it.isNotBlank() }
                ?: _uiState.value.lastUsedEmail
            authRepository.logout()
            _uiState.value = AuthUiState(
                lastUsedEmail = preservedEmail,
                isSessionInitializing = false
            )
        }
    }
}
