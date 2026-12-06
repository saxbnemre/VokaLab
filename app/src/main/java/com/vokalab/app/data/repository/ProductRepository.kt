package com.vokalab.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.vokalab.app.data.seed.SampleCatalogData
import com.vokalab.app.model.Product
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ProductRepository(
    private val firestore: FirebaseFirestore
) {
    private val productsCollection get() = firestore.collection("products")

    fun observeAllProducts(): Flow<List<Product>> = callbackFlow {
        val registration = productsCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val list = snapshot?.documents.orEmpty()
                .mapNotNull { doc -> doc.data?.let { Product.fromFirestoreMap(doc.id, it) } }
                .sortedByDescending { it.createdAt }
            trySend(list)
        }
        awaitClose { registration.remove() }
    }

    fun observeActiveCatalogProducts(): Flow<List<Product>> =
        observeAllProducts().map { list -> list.filter { it.isAvailableForPurchase } }

    fun observeProduct(productId: String): Flow<Product?> = callbackFlow {
        val registration = productsCollection.document(productId)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null || !snapshot.exists()) {
                    trySend(null)
                    return@addSnapshotListener
                }
                val product = snapshot.data?.let { Product.fromFirestoreMap(snapshot.id, it) }
                trySend(product)
            }
        awaitClose { registration.remove() }
    }

    suspend fun getProductOnce(productId: String): Result<Product?> = runCatching {
        val doc = productsCollection.document(productId).get().await()
        if (doc.exists()) doc.data?.let { Product.fromFirestoreMap(doc.id, it) } else null
    }

    suspend fun addProduct(product: Product): Result<String> = runCatching {
        validateProduct(product)
        val now = System.currentTimeMillis()
        val docRef = if (product.id.isNotBlank()) {
            productsCollection.document(product.id)
        } else {
            productsCollection.document()
        }
        val normalized = product.copy(
            id = docRef.id,
            isOnSale = product.isOnSale && product.stock > 0,
            createdAt = now,
            updatedAt = now
        )
        docRef.set(normalized.toFirestoreMap()).await()
        docRef.id
    }

    suspend fun updateProduct(product: Product): Result<Unit> = runCatching {
        require(product.id.isNotBlank()) { "Güncellenecek ürün kimliği geçersiz." }
        validateProduct(product)
        val normalized = product.copy(
            isOnSale = product.isOnSale && product.stock > 0,
            updatedAt = System.currentTimeMillis()
        )
        productsCollection.document(product.id).set(normalized.toFirestoreMap()).await()
    }

    suspend fun deleteProduct(productId: String): Result<Unit> = runCatching {
        productsCollection.document(productId).delete().await()
    }

    suspend fun toggleSaleStatus(productId: String, targetOnSale: Boolean): Result<Unit> = runCatching {
        val docRef = productsCollection.document(productId)
        val snapshot = docRef.get().await()
        val product = snapshot.data?.let { Product.fromFirestoreMap(snapshot.id, it) }
            ?: error("Ürün bulunamadı.")

        if (targetOnSale && product.stock <= 0) {
            error("Stok adedi 0 iken ürün satışa sunulamaz. Önce stok ekleyin.")
        }

        docRef.update(
            mapOf(
                "isOnSale" to targetOnSale,
                "updatedAt" to System.currentTimeMillis()
            )
        ).await()
    }

    suspend fun seedSampleProducts(): Result<Int> = runCatching {
        val existingDocs = productsCollection.get().await().documents.associateBy { it.id }
        val samples = SampleCatalogData.sampleProducts()
        var affected = 0
        val now = System.currentTimeMillis()
        val batch = firestore.batch()
        for (product in samples) {
            val existingDoc = existingDocs[product.id]
            if (existingDoc == null) {
                batch.set(productsCollection.document(product.id), product.toFirestoreMap())
                affected++
            } else {
                val currentImages = (existingDoc.get("images") as? List<*>)
                    ?.mapNotNull { it as? String }
                    .orEmpty()
                val hasLegacyPlaceholder = currentImages.isEmpty() ||
                    currentImages.any { it.contains("images.unsplash.com", ignoreCase = true) }
                if (hasLegacyPlaceholder) {
                    batch.update(
                        productsCollection.document(product.id),
                        mapOf(
                            "images" to product.images,
                            "updatedAt" to now
                        )
                    )
                    affected++
                }
            }
        }
        if (affected > 0) {
            batch.commit().await()
        }
        affected
    }

    private fun validateProduct(product: Product) {
        require(product.name.trim().isNotEmpty()) { "Ürün adı boş bırakılamaz." }
        require(product.description.trim().isNotEmpty()) { "Ürün açıklaması boş bırakılamaz." }
        require(product.priceTry > 0.0) { "Ürün fiyatı 0'dan büyük olmalıdır." }
        require(product.stock >= 0) { "Stok adedi negatif olamaz." }
        if (product.isOnSale && product.stock <= 0) {
            error("Stok adedi 0 olan ürün satışa sunulamaz.")
        }
    }
}
