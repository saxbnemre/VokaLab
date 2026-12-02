package com.vokalab.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vokalab.app.data.repository.AuthRepository
import com.vokalab.app.data.repository.SessionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    val sessionState: StateFlow<SessionState> = authRepository.observeSession()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = SessionState.Loading
        )

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isEmpty() || !trimmedEmail.contains("@")) {
            _uiState.update { it.copy(errorMessage = "Geçerli bir e-posta adresi girin.", infoMessage = null) }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(errorMessage = "Şifre en az 6 karakter olmalıdır.", infoMessage = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            val result = authRepository.login(trimmedEmail, password)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, errorMessage = null) }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = translateAuthError(error.localizedMessage)
                        )
                    }
                }
            )
        }
    }

    fun register(
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        confirmPassword: String
    ) {
        if (firstName.trim().isEmpty() || lastName.trim().isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Ad ve soyad alanlarını eksiksiz doldurun.") }
            return
        }
        if (!email.trim().contains("@") || !email.trim().contains(".")) {
            _uiState.update { it.copy(errorMessage = "Geçerli bir e-posta adresi girin.") }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(errorMessage = "Şifre en az 6 karakter olmalıdır.") }
            return
        }
        if (password != confirmPassword) {
            _uiState.update { it.copy(errorMessage = "Girilen şifreler birbiriyle eşleşmiyor.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            val result = authRepository.register(firstName, lastName, email, password)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, errorMessage = null) }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = translateAuthError(error.localizedMessage)
                        )
                    }
                }
            )
        }
    }

    fun sendPasswordReset(email: String) {
        val trimmed = email.trim()
        if (trimmed.isEmpty() || !trimmed.contains("@")) {
            _uiState.update { it.copy(errorMessage = "Şifre sıfırlama için geçerli bir e-posta girin.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            val result = authRepository.sendPasswordReset(trimmed)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            infoMessage = "Şifre sıfırlama bağlantısı $trimmed adresine gönderildi."
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = translateAuthError(error.localizedMessage)
                        )
                    }
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
    }

    fun logout() {
        authRepository.logout()
    }

    private fun translateAuthError(raw: String?): String {
        val message = raw.orEmpty()
        return when {
            message.contains("INVALID_LOGIN_CREDENTIALS", ignoreCase = true) ||
                message.contains("password is invalid", ignoreCase = true) ||
                message.contains("supplied auth credential", ignoreCase = true) ->
                "E-posta adresi veya şifre hatalı."
            message.contains("email address is already in use", ignoreCase = true) ->
                "Bu e-posta adresi ile kayıtlı bir hesap zaten mevcut."
            message.contains("badly formatted", ignoreCase = true) ->
                "E-posta adresi biçimi geçersiz."
            message.contains("network error", ignoreCase = true) ->
                "İnternet bağlantısı kurulamadı. Bağlantınızı kontrol edin."
            message.isNotBlank() -> message
            else -> "İşlem sırasında beklenmeyen bir hata oluştu."
        }
    }

    companion object {
        fun factory(authRepository: AuthRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AuthViewModel(authRepository) as T
                }
            }
    }
}
