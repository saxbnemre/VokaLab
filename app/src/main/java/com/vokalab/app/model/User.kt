package com.vokalab.app.model

enum class UserRole(val value: String, val displayName: String) {
    USER("USER", "Kullanıcı"),
    ADMIN("ADMIN", "Yönetici");

    companion object {
        fun fromValue(raw: String?): UserRole =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: USER
    }
}

data class User(
    val uid: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val role: UserRole = UserRole.USER,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val fullName: String
        get() = listOf(firstName.trim(), lastName.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" ")
            .ifBlank { email }

    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "uid" to uid,
        "firstName" to firstName.trim(),
        "lastName" to lastName.trim(),
        "email" to email.trim(),
        "role" to role.value,
        "isActive" to isActive,
        "createdAt" to createdAt,
        "updatedAt" to updatedAt
    )

    companion object {
        fun fromFirestoreMap(uid: String, data: Map<String, Any?>): User {
            return User(
                uid = (data["uid"] as? String).takeUnless { it.isNullOrBlank() } ?: uid,
                firstName = data["firstName"] as? String ?: "",
                lastName = data["lastName"] as? String ?: "",
                email = data["email"] as? String ?: "",
                role = UserRole.fromValue(data["role"] as? String),
                isActive = data["isActive"] as? Boolean ?: true,
                createdAt = (data["createdAt"] as? Number)?.toLong() ?: 0L,
                updatedAt = (data["updatedAt"] as? Number)?.toLong() ?: 0L
            )
        }
    }
}
