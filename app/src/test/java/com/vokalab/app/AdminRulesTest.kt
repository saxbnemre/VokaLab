package com.vokalab.app

import com.vokalab.app.data.seed.SampleCatalogData
import com.vokalab.app.model.ProductCategory
import com.vokalab.app.model.User
import com.vokalab.app.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminRulesTest {

    @Test
    fun sampleDataMeetsMinimumTenProductsAndTenUsersRequirement() {
        val products = SampleCatalogData.sampleProducts()
        val users = SampleCatalogData.sampleUsers()

        assertTrue("En az 10 ürün kaydı olmalı", products.size >= 10)
        assertTrue("En az 10 kullanıcı kaydı olmalı", users.size >= 10)
        assertTrue("Tüm örnek ürünlerin stoğu pozitif olmalı", products.all { it.stock > 0 && it.isOnSale })
        assertTrue("Örnek veride en az 1 admin bulunmalı", users.any { it.role == UserRole.ADMIN })
    }

    @Test
    fun userRoleAndActiveStateRoundTripInFirestoreMap() {
        val user = User(
            uid = "u_admin_1",
            firstName = "Emre",
            lastName = "Geyikçioğlu",
            email = "admin@vokalab.com",
            role = UserRole.ADMIN,
            isActive = false
        )

        val restored = User.fromFirestoreMap("u_admin_1", user.toFirestoreMap())
        assertEquals("Emre Geyikçioğlu", restored.fullName)
        assertEquals(UserRole.ADMIN, restored.role)
        assertEquals(false, restored.isActive)
    }

    @Test
    fun productCategoriesCoverStudioEquipmentDomains() {
        val names = ProductCategory.entries.map { it.displayName }
        assertTrue(names.contains("Mikrofon"))
        assertTrue(names.contains("Ses Kartı"))
        assertTrue(names.contains("Kulaklık"))
        assertTrue(names.contains("Pop Filtre"))
    }
}
