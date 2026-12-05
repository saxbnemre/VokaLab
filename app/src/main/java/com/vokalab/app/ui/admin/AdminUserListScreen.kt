package com.vokalab.app.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vokalab.app.model.User
import com.vokalab.app.model.UserRole
import com.vokalab.app.ui.components.ConfirmActionDialog
import com.vokalab.app.ui.components.EmptyStateView
import com.vokalab.app.ui.components.LoadingView
import com.vokalab.app.ui.components.StatusPill
import com.vokalab.app.ui.components.StudioCard
import com.vokalab.app.ui.components.StudioKpiTile
import com.vokalab.app.ui.theme.StatusError
import com.vokalab.app.ui.theme.StatusErrorContainer
import com.vokalab.app.ui.theme.StatusSuccess
import com.vokalab.app.ui.theme.StatusSuccessContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUserListScreen(
    currentAdminUid: String,
    viewModel: AdminUserViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var userToEdit by remember { mutableStateOf<User?>(null) }
    var userToDelete by remember { mutableStateOf<User?>(null) }

    val activeCount = uiState.users.count { it.isActive }
    val frozenCount = uiState.users.count { !it.isActive }

    LaunchedEffect(uiState.message, uiState.errorMessage) {
        val text = uiState.errorMessage ?: uiState.message
        if (!text.isNullOrBlank()) {
            snackbarHostState.showSnackbar(text)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    title = {
                        Column {
                            Text("Kullanıcı Yönetimi", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = "ROL · DONDURMA · HESAP KONTROLÜ",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        TextButton(
                            onClick = viewModel::seedSampleUsers,
                            enabled = !uiState.isBusy
                        ) {
                            Icon(Icons.Rounded.GroupAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Örnek Yükle")
                        }
                    }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StudioKpiTile(
                    label = "Toplam",
                    value = uiState.totalCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                StudioKpiTile(
                    label = "Aktif",
                    value = activeCount.toString(),
                    accentColor = StatusSuccess,
                    modifier = Modifier.weight(1f)
                )
                StudioKpiTile(
                    label = "Pasif",
                    value = frozenCount.toString(),
                    accentColor = if (frozenCount > 0) StatusError else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                placeholder = { Text("Ad, soyad veya e-posta ara...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Temizle")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp)
            )

            when {
                uiState.isLoading -> LoadingView("Kullanıcılar yükleniyor...")
                uiState.users.isEmpty() -> EmptyStateView(
                    icon = Icons.Rounded.Group,
                    title = "Kullanıcı Bulunamadı",
                    description = "Üstteki 'Örnek Yükle' ile 10 örnek kullanıcı kaydı oluşturabilirsiniz."
                )
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.users, key = { it.uid }) { user ->
                            AdminUserCard(
                                user = user,
                                isSelf = user.uid == currentAdminUid,
                                onEdit = { userToEdit = user },
                                onToggleFreeze = { viewModel.toggleUserActive(user) },
                                onDelete = { userToDelete = user }
                            )
                        }
                    }
                }
            }
        }
    }

    userToEdit?.let { target ->
        EditUserDialog(
            user = target,
            onDismiss = { userToEdit = null },
            onSave = { first, last, email, role ->
                viewModel.updateUser(target.uid, first, last, email, role)
                userToEdit = null
            }
        )
    }

    userToDelete?.let { target ->
        ConfirmActionDialog(
            title = "Kullanıcıyı Sil",
            message = "'${target.fullName}' (${target.email}) kaydını sistemden silmek istediğinize emin misiniz? Bu işlem geri alınamaz.",
            confirmText = "Sil",
            isDestructive = true,
            onConfirm = {
                viewModel.deleteUser(target)
                userToDelete = null
            },
            onDismiss = { userToDelete = null }
        )
    }
}

@Composable
private fun AdminUserCard(
    user: User,
    isSelf: Boolean,
    onEdit: () -> Unit,
    onToggleFreeze: () -> Unit,
    onDelete: () -> Unit
) {
    StudioCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isSelf) "${user.fullName} (Siz)" else user.fullName,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = user.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(
                        text = user.role.displayName.uppercase(),
                        containerColor = if (user.role == UserRole.ADMIN) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                        contentColor = if (user.role == UserRole.ADMIN) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        showDot = false
                    )
                    StatusPill(
                        text = if (user.isActive) "AKTİF" else "PASİF",
                        containerColor = if (user.isActive) StatusSuccessContainer else StatusErrorContainer,
                        contentColor = if (user.isActive) StatusSuccess else StatusError
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Düzenle")
                }

                if (!isSelf) {
                    TextButton(onClick = onToggleFreeze) {
                        Icon(
                            imageVector = if (user.isActive) Icons.Rounded.AcUnit else Icons.Rounded.CheckCircleOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (user.isActive) "Dondur" else "Aktifleştir")
                    }

                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Kullanıcıyı sil",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditUserDialog(
    user: User,
    onDismiss: () -> Unit,
    onSave: (String, String, String, UserRole) -> Unit
) {
    var firstName by remember(user.uid) { mutableStateOf(user.firstName) }
    var lastName by remember(user.uid) { mutableStateOf(user.lastName) }
    var email by remember(user.uid) { mutableStateOf(user.email) }
    var role by remember(user.uid) { mutableStateOf(user.role) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(18.dp),
        title = { Text("Kullanıcı Bilgilerini Güncelle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = { Text("Ad") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = { Text("Soyad") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("E-posta") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Kullanıcı Rolü", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UserRole.entries.forEach { option ->
                        FilterChip(
                            selected = role == option,
                            onClick = { role = option },
                            label = { Text(option.displayName) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                shape = RoundedCornerShape(10.dp),
                onClick = { onSave(firstName, lastName, email, role) }
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Vazgeç")
            }
        }
    )
}
