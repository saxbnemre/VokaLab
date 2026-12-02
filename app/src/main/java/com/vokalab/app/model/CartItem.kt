package com.vokalab.app.model

data class CartItem(
    val productId: String = "",
    val productName: String = "",
    val productImage: String = "",
    val unitPriceTry: Double = 0.0,
    val quantity: Int = 1,
    val addedAt: Long = System.currentTimeMillis()
) {
    val lineTotalTry: Double
        get() = unitPriceTry * quantity

    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "productId" to productId,
        "productName" to productName,
        "productImage" to productImage,
        "unitPriceTry" to unitPriceTry,
        "quantity" to quantity,
        "addedAt" to addedAt
    )

    companion object {
        fun fromFirestoreMap(docId: String, data: Map<String, Any?>): CartItem {
            return CartItem(
                productId = (data["productId"] as? String).takeUnless { it.isNullOrBlank() } ?: docId,
                productName = data["productName"] as? String ?: "",
                productImage = data["productImage"] as? String ?: "",
                unitPriceTry = (data["unitPriceTry"] as? Number)?.toDouble() ?: 0.0,
                quantity = (data["quantity"] as? Number)?.toInt()?.coerceAtLeast(1) ?: 1,
                addedAt = (data["addedAt"] as? Number)?.toLong() ?: 0L
            )
        }
    }
}
