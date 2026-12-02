package com.vokalab.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.vokalab.app.model.CartItem
import com.vokalab.app.model.Order
import com.vokalab.app.model.OrderItem
import com.vokalab.app.model.OrderStatus
import com.vokalab.app.model.Product
import com.vokalab.app.model.User
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class OrderRepository(
    private val firestore: FirebaseFirestore
) {
    private val ordersCollection get() = firestore.collection("orders")
    private val productsCollection get() = firestore.collection("products")

    fun observeUserOrders(uid: String): Flow<List<Order>> = callbackFlow {
        val registration = ordersCollection
            .whereEqualTo("userId", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents.orEmpty()
                    .mapNotNull { doc -> doc.data?.let { Order.fromFirestoreMap(doc.id, it) } }
                    .sortedByDescending { it.createdAt }
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    fun observeAllOrders(): Flow<List<Order>> = callbackFlow {
        val registration = ordersCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val list = snapshot?.documents.orEmpty()
                .mapNotNull { doc -> doc.data?.let { Order.fromFirestoreMap(doc.id, it) } }
                .sortedByDescending { it.createdAt }
            trySend(list)
        }
        awaitClose { registration.remove() }
    }

    suspend fun placeOrder(
        user: User,
        cartItems: List<CartItem>,
        shippingAddress: String,
        note: String
    ): Result<String> = runCatching {
        require(cartItems.isNotEmpty()) { "Sepetinizde sipariş verilecek ürün bulunmuyor." }
        require(shippingAddress.trim().length >= 5) { "Lütfen geçerli bir teslimat adresi girin." }

        val orderRef = ordersCollection.document()
        val userCartRef = firestore.collection("users").document(user.uid).collection("cartItems")

        firestore.runTransaction { transaction ->
            val now = System.currentTimeMillis()
            val verifiedOrderItems = mutableListOf<OrderItem>()
            val productUpdates = mutableListOf<Triple<com.google.firebase.firestore.DocumentReference, Int, Boolean>>()

            for (cartItem in cartItems) {
                val productRef = productsCollection.document(cartItem.productId)
                val productSnap = transaction.get(productRef)
                if (!productSnap.exists()) {
                    throw IllegalStateException("'${cartItem.productName}' ürünü artık mevcut değil.")
                }
                val product = Product.fromFirestoreMap(productSnap.id, productSnap.data ?: emptyMap())
                if (!product.isOnSale) {
                    throw IllegalStateException("'${product.name}' ürünü satıştan kaldırılmış.")
                }
                if (product.stock < cartItem.quantity) {
                    throw IllegalStateException(
                        "'${product.name}' için yeterli stok yok (Kalan: ${product.stock})."
                    )
                }

                val remainingStock = product.stock - cartItem.quantity
                productUpdates.add(Triple(productRef, remainingStock, remainingStock > 0))
                verifiedOrderItems.add(
                    OrderItem(
                        productId = product.id,
                        productName = product.name,
                        productImage = product.coverImage.orEmpty(),
                        unitPriceTry = product.priceTry,
                        quantity = cartItem.quantity
                    )
                )
            }

            val totalTry = verifiedOrderItems.sumOf { it.lineTotalTry }
            val order = Order(
                id = orderRef.id,
                userId = user.uid,
                userFullName = user.fullName,
                userEmail = user.email,
                shippingAddress = shippingAddress.trim(),
                note = note.trim(),
                totalTry = totalTry,
                status = OrderStatus.PENDING,
                items = verifiedOrderItems,
                createdAt = now,
                updatedAt = now
            )

            for ((productRef, newStock, keepOnSale) in productUpdates) {
                transaction.update(
                    productRef,
                    mapOf(
                        "stock" to newStock,
                        "isOnSale" to keepOnSale,
                        "updatedAt" to now
                    )
                )
            }

            transaction.set(orderRef, order.toFirestoreMap())

            for (cartItem in cartItems) {
                transaction.delete(userCartRef.document(cartItem.productId))
            }

            orderRef.id
        }.await()
    }

    suspend fun approveOrder(orderId: String): Result<Unit> = runCatching {
        ordersCollection.document(orderId).update(
            mapOf(
                "status" to OrderStatus.APPROVED.value,
                "updatedAt" to System.currentTimeMillis()
            )
        ).await()
    }

    suspend fun rejectOrder(orderId: String): Result<Unit> = runCatching {
        val orderRef = ordersCollection.document(orderId)
        firestore.runTransaction { transaction ->
            val orderSnap = transaction.get(orderRef)
            if (!orderSnap.exists()) {
                throw IllegalStateException("Sipariş bulunamadı.")
            }
            val order = Order.fromFirestoreMap(orderSnap.id, orderSnap.data ?: emptyMap())
            if (order.status != OrderStatus.PENDING) {
                throw IllegalStateException("Yalnızca onay bekleyen siparişler reddedilebilir.")
            }

            val now = System.currentTimeMillis()
            val stockRestores = mutableListOf<Pair<com.google.firebase.firestore.DocumentReference, Int>>()
            for (item in order.items) {
                val productRef = productsCollection.document(item.productId)
                val productSnap = transaction.get(productRef)
                if (productSnap.exists()) {
                    val currentStock = (productSnap.getLong("stock") ?: 0L).toInt()
                    stockRestores.add(productRef to (currentStock + item.quantity))
                }
            }

            for ((productRef, restoredStock) in stockRestores) {
                transaction.update(
                    productRef,
                    mapOf(
                        "stock" to restoredStock,
                        "updatedAt" to now
                    )
                )
            }

            transaction.update(
                orderRef,
                mapOf(
                    "status" to OrderStatus.REJECTED.value,
                    "updatedAt" to now
                )
            )
        }.await()
    }
}
