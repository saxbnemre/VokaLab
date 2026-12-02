package com.vokalab.app.data.repository

import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.vokalab.app.model.User
import com.vokalab.app.model.UserRole
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

sealed interface SessionState {
    data object Loading : SessionState
    data class Authenticated(val user: User) : SessionState
    data class Unauthenticated(val message: String? = null) : SessionState
}

class AuthRepository(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    private val usersCollection get() = firestore.collection("users")

    fun currentUserId(): String? = auth.currentUser?.uid

    fun observeSession(): Flow<SessionState> = callbackFlow {
        var profileListener: com.google.firebase.firestore.ListenerRegistration? = null

        val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            profileListener?.remove()
            val firebaseUser = firebaseAuth.currentUser
            if (firebaseUser == null) {
                trySend(SessionState.Unauthenticated())
                return@AuthStateListener
            }

            trySend(SessionState.Loading)
            profileListener = usersCollection.document(firebaseUser.uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(SessionState.Unauthenticated("Oturum doğrulanamadı: ${error.localizedMessage}"))
                        return@addSnapshotListener
                    }

                    if (snapshot == null || !snapshot.exists()) {
                        auth.signOut()
                        trySend(SessionState.Unauthenticated("Hesap kaydı bulunamadı veya yönetici tarafından silindi."))
                        return@addSnapshotListener
                    }

                    val data = snapshot.data ?: emptyMap()
                    var user = User.fromFirestoreMap(firebaseUser.uid, data)

                    if (!user.isActive) {
                        auth.signOut()
                        trySend(SessionState.Unauthenticated("Hesabınız pasifleştirilmiştir. Tekrar aktifleştirmek için yönetici ile iletişime geçin."))
                        return@addSnapshotListener
                    }

                    val liveEmail = firebaseUser.email
                    if (!liveEmail.isNullOrBlank() && !liveEmail.equals(user.email, ignoreCase = true)) {
                        user = user.copy(email = liveEmail, updatedAt = System.currentTimeMillis())
                        usersCollection.document(firebaseUser.uid).update(
                            mapOf("email" to liveEmail, "updatedAt" to user.updatedAt)
                        )
                    }

                    trySend(SessionState.Authenticated(user))
                }
        }

        auth.addAuthStateListener(authListener)
        awaitClose {
            profileListener?.remove()
            auth.removeAuthStateListener(authListener)
        }
    }

    suspend fun register(
        firstName: String,
        lastName: String,
        email: String,
        password: String
    ): Result<User> = runCatching {
        val trimmedEmail = email.trim()
        val authResult = auth.createUserWithEmailAndPassword(trimmedEmail, password).await()
        val firebaseUser = authResult.user ?: error("Kullanıcı oluşturulamadı.")

        val now = System.currentTimeMillis()
        val user = User(
            uid = firebaseUser.uid,
            firstName = firstName.trim(),
            lastName = lastName.trim(),
            email = trimmedEmail,
            role = UserRole.USER,
            isActive = true,
            createdAt = now,
            updatedAt = now
        )

        firebaseUser.updateProfile(
            UserProfileChangeRequest.Builder()
                .setDisplayName(user.fullName)
                .build()
        ).await()

        usersCollection.document(firebaseUser.uid).set(user.toFirestoreMap()).await()
        user
    }

    suspend fun login(email: String, password: String): Result<User> = runCatching {
        val trimmedEmail = email.trim()
        val authResult = auth.signInWithEmailAndPassword(trimmedEmail, password).await()
        val firebaseUser = authResult.user ?: error("Giriş yapılamadı.")

        val doc = usersCollection.document(firebaseUser.uid).get().await()
        if (!doc.exists()) {
            auth.signOut()
            error("Hesap kaydı bulunamadı veya sistemden kaldırılmış.")
        }

        val user = User.fromFirestoreMap(firebaseUser.uid, doc.data ?: emptyMap())
        if (!user.isActive) {
            auth.signOut()
            error("Hesabınız pasifleştirilmiştir. Yönetici onayı olmadan giriş yapılamaz.")
        }

        val currentAuthEmail = firebaseUser.email
        if (!currentAuthEmail.isNullOrBlank() && !currentAuthEmail.equals(user.email, ignoreCase = true)) {
            usersCollection.document(firebaseUser.uid).update(
                mapOf("email" to currentAuthEmail, "updatedAt" to System.currentTimeMillis())
            ).await()
            user.copy(email = currentAuthEmail)
        } else {
            user
        }
    }

    suspend fun updateFullName(uid: String, firstName: String, lastName: String): Result<Unit> = runCatching {
        val cleanFirst = firstName.trim()
        val cleanLast = lastName.trim()
        require(cleanFirst.isNotEmpty() && cleanLast.isNotEmpty()) {
            "Ad ve soyad alanları boş bırakılamaz."
        }

        usersCollection.document(uid).update(
            mapOf(
                "firstName" to cleanFirst,
                "lastName" to cleanLast,
                "updatedAt" to System.currentTimeMillis()
            )
        ).await()

        auth.currentUser?.updateProfile(
            UserProfileChangeRequest.Builder()
                .setDisplayName("$cleanFirst $cleanLast")
                .build()
        )?.await()
    }

    suspend fun requestEmailChange(currentPassword: String, newEmail: String): Result<Unit> = runCatching {
        val firebaseUser = auth.currentUser ?: error("Aktif oturum bulunamadı.")
        val currentEmail = firebaseUser.email ?: error("Mevcut e-posta adresi alınamadı.")
        val targetEmail = newEmail.trim()
        require(targetEmail.contains("@") && targetEmail.contains(".")) {
            "Geçerli bir yeni e-posta adresi girin."
        }

        val credential = EmailAuthProvider.getCredential(currentEmail, currentPassword)
        firebaseUser.reauthenticate(credential).await()
        firebaseUser.verifyBeforeUpdateEmail(targetEmail).await()
    }

    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> = runCatching {
        val firebaseUser = auth.currentUser ?: error("Aktif oturum bulunamadı.")
        val currentEmail = firebaseUser.email ?: error("Mevcut e-posta adresi alınamadı.")
        require(newPassword.length >= 6) { "Yeni şifre en az 6 karakter olmalıdır." }

        val credential = EmailAuthProvider.getCredential(currentEmail, currentPassword)
        firebaseUser.reauthenticate(credential).await()
        firebaseUser.updatePassword(newPassword).await()
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching {
        val cleanEmail = email.trim()
        require(cleanEmail.isNotEmpty()) { "Lütfen e-posta adresinizi girin." }
        auth.sendPasswordResetEmail(cleanEmail).await()
    }

    suspend fun deactivateOwnAccount(uid: String): Result<Unit> = runCatching {
        usersCollection.document(uid).update(
            mapOf(
                "isActive" to false,
                "updatedAt" to System.currentTimeMillis()
            )
        ).await()
        auth.signOut()
    }

    fun logout() {
        auth.signOut()
    }
}
