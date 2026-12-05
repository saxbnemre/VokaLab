package com.vokalab.app.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vokalab.app.data.repository.UserManagementRepository
import com.vokalab.app.model.User
import com.vokalab.app.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminUsersUiState(
    val users: List<User> = emptyList(),
    val totalCount: Int = 0,
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val isBusy: Boolean = false,
    val message: String? = null,
    val errorMessage: String? = null
)

private data class AdminUserActionState(
    val searchQuery: String = "",
    val isBusy: Boolean = false,
    val message: String? = null,
    val errorMessage: String? = null
)

class AdminUserViewModel(
    private val currentAdminUid: String,
    private val repository: UserManagementRepository
) : ViewModel() {

    private val actionState = MutableStateFlow(AdminUserActionState())

    val uiState: StateFlow<AdminUsersUiState> = combine(
        repository.observeAllUsers(),
        actionState
    ) { allUsers, action ->
        val query = action.searchQuery.trim()
        val filtered = if (query.isEmpty()) {
            allUsers
        } else {
            allUsers.filter {
                it.fullName.contains(query, ignoreCase = true) ||
                    it.email.contains(query, ignoreCase = true) ||
                    it.role.displayName.contains(query, ignoreCase = true)
            }
        }
        AdminUsersUiState(
            users = filtered,
            totalCount = allUsers.size,
            searchQuery = action.searchQuery,
            isLoading = false,
            isBusy = action.isBusy,
            message = action.message,
            errorMessage = action.errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = AdminUsersUiState(isLoading = true)
    )

    fun onSearchQueryChange(query: String) {
        actionState.update { it.copy(searchQuery = query) }
    }

    fun updateUser(uid: String, firstName: String, lastName: String, email: String, role: UserRole) {
        viewModelScope.launch {
            actionState.update { it.copy(isBusy = true, errorMessage = null, message = null) }
            repository.updateUser(uid, firstName, lastName, email, role).fold(
                onSuccess = {
                    actionState.update { it.copy(isBusy = false, message = "Kullanıcı bilgileri güncellendi.") }
                },
                onFailure = { err ->
                    actionState.update {
                        it.copy(
                            isBusy = false,
                            errorMessage = err.localizedMessage ?: "Kullanıcı güncellenemedi."
                        )
                    }
                }
            )
        }
    }

    fun toggleUserActive(user: User) {
        val targetActive = !user.isActive
        viewModelScope.launch {
            actionState.update { it.copy(isBusy = true, errorMessage = null, message = null) }
            repository.setUserActive(user.uid, targetActive, currentAdminUid).fold(
                onSuccess = {
                    val label = if (targetActive) "aktifleştirildi" else "donduruldu (pasifleştirildi)"
                    actionState.update { it.copy(isBusy = false, message = "${user.fullName} $label.") }
                },
                onFailure = { err ->
                    actionState.update {
                        it.copy(
                            isBusy = false,
                            errorMessage = err.localizedMessage ?: "Hesap durumu güncellenemedi."
                        )
                    }
                }
            )
        }
    }

    fun deleteUser(user: User) {
        viewModelScope.launch {
            actionState.update { it.copy(isBusy = true, errorMessage = null, message = null) }
            repository.deleteUser(user.uid, currentAdminUid).fold(
                onSuccess = {
                    actionState.update { it.copy(isBusy = false, message = "${user.fullName} hesabı silindi.") }
                },
                onFailure = { err ->
                    actionState.update {
                        it.copy(
                            isBusy = false,
                            errorMessage = err.localizedMessage ?: "Kullanıcı silinemedi."
                        )
                    }
                }
            )
        }
    }

    fun seedSampleUsers() {
        viewModelScope.launch {
            actionState.update { it.copy(isBusy = true, errorMessage = null, message = null) }
            repository.seedSampleUsers().fold(
                onSuccess = { count ->
                    val text = if (count > 0) {
                        "$count adet örnek kullanıcı kaydı eklendi."
                    } else {
                        "Örnek kullanıcı kayıtları zaten mevcut."
                    }
                    actionState.update { it.copy(isBusy = false, message = text) }
                },
                onFailure = { err ->
                    actionState.update {
                        it.copy(
                            isBusy = false,
                            errorMessage = err.localizedMessage ?: "Örnek kullanıcılar eklenemedi."
                        )
                    }
                }
            )
        }
    }

    fun clearMessages() {
        actionState.update { it.copy(message = null, errorMessage = null) }
    }

    companion object {
        fun factory(
            currentAdminUid: String,
            repository: UserManagementRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AdminUserViewModel(currentAdminUid, repository) as T
            }
        }
    }
}
