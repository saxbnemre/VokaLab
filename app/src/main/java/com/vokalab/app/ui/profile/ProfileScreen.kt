package com.vokalab.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vokalab.app.model.User
import com.vokalab.app.model.UserRole
import com.vokalab.app.ui.components.ConfirmActionDialog
import com.vokalab.app.ui.components.StatusPill
import com.vokalab.app.ui.components.StudioCard
import com.vokalab.app.ui.components.StudioInlineAlert
import com.vokalab.app.ui.components.StudioSectionHeader
import com.vokalab.app.ui.theme.HardwareDisplayBg
import com.vokalab.app.ui.theme.HardwareDisplayBorder
import com.vokalab.app.ui.theme.HardwareDisplayCream
import com.vokalab.app.ui.theme.StudioMonoFont
import com.vokalab.app.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    user: User,
    viewModel: ProfileViewModel,
    isAdminPreviewMode: Boolean = false,
    onToggleAdminViewMode: (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var firstName by rememberSaveable(user.uid, user.firstName) { mutableStateOf(user.firstName) }
    var lastName by rememberSaveable(user.uid, user.lastName) { mutableStateOf(user.lastName) }

    var emailCurrentPassword by rememberSaveable { mutableStateOf("") }
    var newEmail by rememberSaveable { mutableStateOf("") }

    var passCurrent by rememberSaveable { mutableStateOf("") }
    var passNew by rememberSaveable { mutableStateOf("") }
    var passConfirm by rememberSaveable { mutableStateOf("") }

    var showDeactivateDialog by rememberSaveable { mutableStateOf(false) }

    val initials = buildString {
        user.firstName.firstOrNull()?.let { append(it.uppercaseChar()) }
        user.lastName.firstOrNull()?.let { append(it.uppercaseChar()) }
    }.ifBlank { "VL" }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    title = {
                        Column {
                            Text(
                                text = if (user.role == UserRole.ADMIN) "Yönetici Profili" else "Hesabım",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = "KİMLİK · GÜVENLİK · OTURUM",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!uiState.errorMessage.isNullOrBlank()) {
                StudioInlineAlert(message = uiState.errorMessage.orEmpty(), isError = true)
            }

            if (!uiState.successMessage.isNullOrBlank()) {
                StudioInlineAlert(message = uiState.successMessage.orEmpty(), isError = false)
            }

            // Profil Özeti
            StudioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(HardwareDisplayBg)
                            .border(1.dp, HardwareDisplayBorder, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = StudioMonoFont,
                            color = HardwareDisplayCream,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = user.fullName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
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
                                }
                            )
                            Text(
                                text = Formatters.formatDateTime(user.createdAt),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = StudioMonoFont,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Admin için Görünüm Modu Geçiş Kartı (yalnızca ADMIN rolünde görünür)
            if (user.role == UserRole.ADMIN && onToggleAdminViewMode != null) {
                StudioCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StudioSectionHeader(
                            label = "Yönetici Görünüm Modu",
                            trailing = if (isAdminPreviewMode) "KULLANICI MODU" else "ADMİN PANELİ"
                        )
                        Text(
                            text = if (isAdminPreviewMode) {
                                "Şu an mağaza ve müzik araçlarını kullanıcı gözüyle görüntülüyorsunuz."
                            } else {
                                "Oturumu kapatmadan mağaza, sepet ve müzik araçları görünümüne geçebilirsiniz."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onToggleAdminViewMode,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                if (isAdminPreviewMode) {
                                    "Admin Paneline Dön"
                                } else {
                                    "Kullanıcı / Mağaza Görünümüne Geç"
                                }
                            )
                        }
                    }
                }
            }

            // Ad ve Soyad Güncelleme
            StudioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StudioSectionHeader(label = "01 · Kişisel Bilgiler")

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = firstName,
                            onValueChange = {
                                firstName = it
                                viewModel.clearMessages()
                            },
                            label = { Text("Ad") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = lastName,
                            onValueChange = {
                                lastName = it
                                viewModel.clearMessages()
                            },
                            label = { Text("Soyad") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Button(
                        onClick = { viewModel.updateFullName(user.uid, firstName, lastName) },
                        enabled = !uiState.isLoading,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ad Soyad Güncelle")
                    }
                }
            }

            // E-posta Değiştirme
            StudioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StudioSectionHeader(label = "02 · E-posta Değişikliği", trailing = "DOĞRULAMALI")
                    Text(
                        text = "Mevcut şifrenizi doğruladıktan sonra yeni e-posta adresine onay bağlantısı gönderilir.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = newEmail,
                        onValueChange = {
                            newEmail = it
                            viewModel.clearMessages()
                        },
                        label = { Text("Yeni E-posta Adresi") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = emailCurrentPassword,
                        onValueChange = {
                            emailCurrentPassword = it
                            viewModel.clearMessages()
                        },
                        label = { Text("Mevcut Şifreniz") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = {
                            viewModel.requestEmailChange(emailCurrentPassword, newEmail)
                            emailCurrentPassword = ""
                        },
                        enabled = !uiState.isLoading,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Doğrulama Gönder ve Değiştir")
                    }
                }
            }

            // Şifre Güncelleme ve Şifre Sıfırlama
            StudioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StudioSectionHeader(label = "03 · Şifre ve Güvenlik")
                    OutlinedTextField(
                        value = passCurrent,
                        onValueChange = {
                            passCurrent = it
                            viewModel.clearMessages()
                        },
                        label = { Text("Mevcut Şifre") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = passNew,
                        onValueChange = {
                            passNew = it
                            viewModel.clearMessages()
                        },
                        label = { Text("Yeni Şifre (en az 6 karakter)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = passConfirm,
                        onValueChange = {
                            passConfirm = it
                            viewModel.clearMessages()
                        },
                        label = { Text("Yeni Şifre Tekrarı") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            viewModel.changePassword(passCurrent, passNew, passConfirm)
                            passCurrent = ""
                            passNew = ""
                            passConfirm = ""
                        },
                        enabled = !uiState.isLoading,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Şifreyi Güncelle")
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                    OutlinedButton(
                        onClick = { viewModel.sendPasswordResetEmail(user.email) },
                        enabled = !uiState.isLoading,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("E-posta ile Şifre Sıfırlama Bağlantısı Gönder")
                    }
                }
            }

            // Oturum ve Pasifleştirme
            StudioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StudioSectionHeader(label = "04 · Oturum İşlemleri")
                    OutlinedButton(
                        onClick = { viewModel.logout() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Oturumu Kapat")
                    }

                    if (user.role == UserRole.USER) {
                        Button(
                            onClick = { showDeactivateDialog = true },
                            enabled = !uiState.isLoading,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Üyeliğimi Pasifleştir")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    if (showDeactivateDialog) {
        ConfirmActionDialog(
            title = "Üyeliği Pasifleştir",
            message = "Hesabınızı geçici olarak pasifleştirmek istediğinize emin misiniz? Bu işlemden sonra oturumunuz kapatılır ve yönetici hesabınızı tekrar aktifleştirene kadar giriş yapamazsınız.",
            confirmText = "Pasifleştir",
            isDestructive = true,
            onConfirm = {
                showDeactivateDialog = false
                viewModel.deactivateAccount(user.uid)
            },
            onDismiss = { showDeactivateDialog = false }
        )
    }
}
