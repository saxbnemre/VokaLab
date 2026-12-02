package com.vokalab.app.model

enum class ProductCategory(val displayName: String) {
    MICROPHONE("Mikrofon"),
    AUDIO_INTERFACE("Ses Kartı"),
    HEADPHONES("Kulaklık"),
    POP_FILTER("Pop Filtre"),
    STAND("Mikrofon Standı"),
    CABLE("Kablo ve Aksesuar");

    companion object {
        fun fromDisplayName(raw: String?): ProductCategory =
            entries.firstOrNull {
                it.displayName.equals(raw, ignoreCase = true) ||
                    it.name.equals(raw, ignoreCase = true)
            } ?: MICROPHONE
    }
}

data class Product(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val category: String = ProductCategory.MICROPHONE.displayName,
    val priceTry: Double = 0.0,
    val stock: Int = 0,
    val isOnSale: Boolean = false,
    val images: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val coverImage: String?
        get() = images.firstOrNull { it.isNotBlank() }

    val canBePutOnSale: Boolean
        get() = stock > 0

    val isAvailableForPurchase: Boolean
        get() = isOnSale && stock > 0

    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "name" to name.trim(),
        "description" to description.trim(),
        "category" to category.trim(),
        "priceTry" to priceTry,
        "stock" to stock,
        "isOnSale" to (isOnSale && stock > 0),
        "images" to images,
        "createdAt" to createdAt,
        "updatedAt" to updatedAt
    )

    companion object {
        @Suppress("UNCHECKED_CAST")
        fun fromFirestoreMap(id: String, data: Map<String, Any?>): Product {
            val rawImages = (data["images"] as? List<*>)
                ?.mapNotNull { it as? String }
                ?.filter { it.isNotBlank() }
                ?: emptyList()
            val stockVal = (data["stock"] as? Number)?.toInt() ?: 0
            val rawOnSale = data["isOnSale"] as? Boolean ?: false

            return Product(
                id = id,
                name = data["name"] as? String ?: "",
                description = data["description"] as? String ?: "",
                category = data["category"] as? String ?: ProductCategory.MICROPHONE.displayName,
                priceTry = (data["priceTry"] as? Number)?.toDouble() ?: 0.0,
                stock = stockVal,
                isOnSale = rawOnSale && stockVal > 0,
                images = rawImages,
                createdAt = (data["createdAt"] as? Number)?.toLong() ?: 0L,
                updatedAt = (data["updatedAt"] as? Number)?.toLong() ?: 0L
            )
        }
    }
}
