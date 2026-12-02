package com.vokalab.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vokalab.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)

class ProfileViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun updateFullName(uid: String, firstName: String, lastName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            authRepository.updateFullName(uid, firstName, lastName).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(isLoading = false, successMessage = "Ad ve soyad bilgileri güncellendi.")
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Bilgiler güncellenemedi.")
                    }
                }
            )
        }
    }

    fun requestEmailChange(currentPassword: String, newEmail: String) {
        if (currentPassword.length < 6) {
            _uiState.update { it.copy(errorMessage = "İşlem için mevcut şifrenizi girin.", successMessage = null) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            authRepository.requestEmailChange(currentPassword, newEmail).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Yeni e-posta adresine doğrulama bağlantısı gönderildi. Bağlantıyı onayladıktan sonra yeni e-postanız aktifleşecektir."
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "E-posta değiştirilemedi.")
                    }
                }
            )
        }
    }

    fun changePassword(currentPassword: String, newPassword: String, confirmNewPassword: String) {
        if (currentPassword.length < 6) {
            _uiState.update { it.copy(errorMessage = "Mevcut şifrenizi girin.", successMessage = null) }
            return
        }
        if (newPassword.length < 6) {
            _uiState.update { it.copy(errorMessage = "Yeni şifre en az 6 karakter olmalıdır.", successMessage = null) }
            return
        }
        if (newPassword != confirmNewPassword) {
            _uiState.update { it.copy(errorMessage = "Yeni şifreler birbiriyle eşleşmiyor.", successMessage = null) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            authRepository.changePassword(currentPassword, newPassword).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(isLoading = false, successMessage = "Şifreniz başarıyla güncellendi.")
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Şifre değiştirilemedi.")
                    }
                }
            )
        }
    }

    fun sendPasswordResetEmail(email: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            authRepository.sendPasswordReset(email).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Şifre sıfırlama bağlantısı $email adresine gönderildi."
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Sıfırlama e-postası gönderilemedi.")
                    }
                }
            )
        }
    }

    fun deactivateAccount(uid: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            authRepository.deactivateOwnAccount(uid).fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false) }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.localizedMessage ?: "Hesap pasifleştirilemedi.")
                    }
                }
            )
        }
    }

    fun logout() {
        authRepository.logout()
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    companion object {
        fun factory(authRepository: AuthRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ProfileViewModel(authRepository) as T
                }
            }
    }
}
