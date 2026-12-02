package com.vokalab.app.model

enum class OrderStatus(val value: String, val displayName: String) {
    PENDING("PENDING", "Onay Bekliyor"),
    APPROVED("APPROVED", "Onaylandı"),
    REJECTED("REJECTED", "Reddedildi");

    companion object {
        fun fromValue(raw: String?): OrderStatus =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

data class OrderItem(
    val productId: String = "",
    val productName: String = "",
    val productImage: String = "",
    val unitPriceTry: Double = 0.0,
    val quantity: Int = 1
) {
    val lineTotalTry: Double
        get() = unitPriceTry * quantity

    fun toMap(): Map<String, Any> = mapOf(
        "productId" to productId,
        "productName" to productName,
        "productImage" to productImage,
        "unitPriceTry" to unitPriceTry,
        "quantity" to quantity
    )

    companion object {
        fun fromMap(data: Map<String, Any?>): OrderItem {
            return OrderItem(
                productId = data["productId"] as? String ?: "",
                productName = data["productName"] as? String ?: "",
                productImage = data["productImage"] as? String ?: "",
                unitPriceTry = (data["unitPriceTry"] as? Number)?.toDouble() ?: 0.0,
                quantity = (data["quantity"] as? Number)?.toInt() ?: 1
            )
        }
    }
}

data class Order(
    val id: String = "",
    val userId: String = "",
    val userFullName: String = "",
    val userEmail: String = "",
    val shippingAddress: String = "",
    val note: String = "",
    val totalTry: Double = 0.0,
    val status: OrderStatus = OrderStatus.PENDING,
    val items: List<OrderItem> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "userFullName" to userFullName,
        "userEmail" to userEmail,
        "shippingAddress" to shippingAddress.trim(),
        "note" to note.trim(),
        "totalTry" to totalTry,
        "status" to status.value,
        "items" to items.map { it.toMap() },
        "createdAt" to createdAt,
        "updatedAt" to updatedAt
    )

    companion object {
        @Suppress("UNCHECKED_CAST")
        fun fromFirestoreMap(id: String, data: Map<String, Any?>): Order {
            val rawItems = (data["items"] as? List<*>)
                ?.mapNotNull { it as? Map<String, Any?> }
                ?.map { OrderItem.fromMap(it) }
                ?: emptyList()

            return Order(
                id = id,
                userId = data["userId"] as? String ?: "",
                userFullName = data["userFullName"] as? String ?: "",
                userEmail = data["userEmail"] as? String ?: "",
                shippingAddress = data["shippingAddress"] as? String ?: "",
                note = data["note"] as? String ?: "",
                totalTry = (data["totalTry"] as? Number)?.toDouble() ?: 0.0,
                status = OrderStatus.fromValue(data["status"] as? String),
                items = rawItems,
                createdAt = (data["createdAt"] as? Number)?.toLong() ?: 0L,
                updatedAt = (data["updatedAt"] as? Number)?.toLong() ?: 0L
            )
        }
    }
}
