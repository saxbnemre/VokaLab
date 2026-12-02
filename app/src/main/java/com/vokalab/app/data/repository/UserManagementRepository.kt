package com.vokalab.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.vokalab.app.data.seed.SampleCatalogData
import com.vokalab.app.model.User
import com.vokalab.app.model.UserRole
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class UserManagementRepository(
    private val firestore: FirebaseFirestore
) {
    private val usersCollection get() = firestore.collection("users")

    fun observeAllUsers(): Flow<List<User>> = callbackFlow {
        val registration = usersCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val users = snapshot?.documents.orEmpty()
                .mapNotNull { doc -> doc.data?.let { User.fromFirestoreMap(doc.id, it) } }
                .sortedByDescending { it.createdAt }
            trySend(users)
        }
        awaitClose { registration.remove() }
    }

    suspend fun updateUser(
        uid: String,
        firstName: String,
        lastName: String,
        email: String,
        role: UserRole
    ): Result<Unit> = runCatching {
        require(firstName.trim().isNotEmpty() && lastName.trim().isNotEmpty()) {
            "Ad ve soyad boş bırakılamaz."
        }
        require(email.trim().contains("@")) {
            "Geçerli bir e-posta adresi girin."
        }
        usersCollection.document(uid).update(
            mapOf(
                "firstName" to firstName.trim(),
                "lastName" to lastName.trim(),
                "email" to email.trim(),
                "role" to role.value,
                "updatedAt" to System.currentTimeMillis()
            )
        ).await()
    }

    suspend fun setUserActive(uid: String, isActive: Boolean, currentAdminUid: String?): Result<Unit> = runCatching {
        if (!isActive && uid == currentAdminUid) {
            error("Kendi yönetici hesabınızı bu ekrandan donduramazsınız.")
        }
        usersCollection.document(uid).update(
            mapOf(
                "isActive" to isActive,
                "updatedAt" to System.currentTimeMillis()
            )
        ).await()
    }

    suspend fun deleteUser(uid: String, currentAdminUid: String?): Result<Unit> = runCatching {
        if (uid == currentAdminUid) {
            error("Kendi aktif yönetici hesabınızı silemezsiniz.")
        }
        usersCollection.document(uid).delete().await()
    }

    suspend fun seedSampleUsers(): Result<Int> = runCatching {
        val existing = usersCollection.get().await().documents.map { it.id }.toSet()
        val samples = SampleCatalogData.sampleUsers()
        var inserted = 0
        val batch = firestore.batch()
        for (user in samples) {
            if (user.uid !in existing) {
                batch.set(usersCollection.document(user.uid), user.toFirestoreMap())
                inserted++
            }
        }
        if (inserted > 0) {
            batch.commit().await()
        }
        inserted
    }
}
