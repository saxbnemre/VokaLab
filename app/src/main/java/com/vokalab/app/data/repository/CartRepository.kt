package com.vokalab.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.vokalab.app.model.CartItem
import com.vokalab.app.model.Product
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class CartRepository(
    private val firestore: FirebaseFirestore
) {
    private fun cartCollection(uid: String) =
        firestore.collection("users").document(uid).collection("cartItems")

    fun observeCart(uid: String): Flow<List<CartItem>> = callbackFlow {
        val registration = cartCollection(uid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val items = snapshot?.documents.orEmpty()
                .mapNotNull { doc -> doc.data?.let { CartItem.fromFirestoreMap(doc.id, it) } }
                .sortedByDescending { it.addedAt }
            trySend(items)
        }
        awaitClose { registration.remove() }
    }

    suspend fun addToCart(uid: String, product: Product, quantityToAdd: Int = 1): Result<Unit> = runCatching {
        require(quantityToAdd > 0) { "Eklenecek adet en az 1 olmalıdır." }
        if (!product.isAvailableForPurchase) {
            error("Bu ürün şu anda satışta değil veya stoğu tükenmiş.")
        }

        val docRef = cartCollection(uid).document(product.id)
        val existingDoc = docRef.get().await()
        val currentQty = if (existingDoc.exists()) {
            (existingDoc.getLong("quantity") ?: 0L).toInt()
        } else {
            0
        }

        val newQty = currentQty + quantityToAdd
        if (newQty > product.stock) {
            error("Maksimum stok sınırına ulaşıldı (Mevcut stok: ${product.stock}).")
        }

        val item = CartItem(
            productId = product.id,
            productName = product.name,
            productImage = product.coverImage.orEmpty(),
            unitPriceTry = product.priceTry,
            quantity = newQty,
            addedAt = System.currentTimeMillis()
        )
        docRef.set(item.toFirestoreMap()).await()
    }

    suspend fun updateQuantity(
        uid: String,
        productId: String,
        newQuantity: Int,
        maxStock: Int? = null
    ): Result<Unit> = runCatching {
        val docRef = cartCollection(uid).document(productId)
        if (newQuantity <= 0) {
            docRef.delete().await()
            return@runCatching
        }
        if (maxStock != null && newQuantity > maxStock) {
            error("Yeterli stok bulunmuyor (Mevcut stok: $maxStock).")
        }
        docRef.update("quantity", newQuantity).await()
    }

    suspend fun removeFromCart(uid: String, productId: String): Result<Unit> = runCatching {
        cartCollection(uid).document(productId).delete().await()
    }

    suspend fun clearCart(uid: String): Result<Unit> = runCatching {
        val docs = cartCollection(uid).get().await().documents
        val batch = firestore.batch()
        docs.forEach { batch.delete(it.reference) }
        batch.commit().await()
    }
}
