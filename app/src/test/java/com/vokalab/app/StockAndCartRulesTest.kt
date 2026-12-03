package com.vokalab.app

import com.vokalab.app.model.CartItem
import com.vokalab.app.model.Order
import com.vokalab.app.model.OrderItem
import com.vokalab.app.model.OrderStatus
import com.vokalab.app.model.Product
import com.vokalab.app.util.Formatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StockAndCartRulesTest {

    @Test
    fun productWithZeroStockCannotBePutOnSale() {
        val product = Product(
            id = "p1",
            name = "Test Mikrofon",
            description = "Açıklama",
            priceTry = 4500.0,
            stock = 0,
            isOnSale = true
        )

        assertFalse(product.canBePutOnSale)
        assertFalse(product.isAvailableForPurchase)

        val map = product.toFirestoreMap()
        assertEquals(false, map["isOnSale"])
    }

    @Test
    fun productFromFirestoreWithZeroStockForcesOffSale() {
        val product = Product.fromFirestoreMap(
            id = "p2",
            data = mapOf(
                "name" to "Ses Kartı",
                "description" to "USB-C",
                "priceTry" to 8900.0,
                "stock" to 0L,
                "isOnSale" to true
            )
        )

        assertFalse(product.isOnSale)
        assertFalse(product.isAvailableForPurchase)
    }

    @Test
    fun productWithPositiveStockAndOnSaleIsAvailable() {
        val product = Product(
            id = "p3",
            name = "Referans Kulaklık",
            description = "Kapalı arka",
            priceTry = 7200.0,
            stock = 4,
            isOnSale = true
        )

        assertTrue(product.canBePutOnSale)
        assertTrue(product.isAvailableForPurchase)
    }

    @Test
    fun cartItemsComputeAccurateLineAndGrandTotals() {
        val items = listOf(
            CartItem(productId = "a", productName = "Mikrofon", unitPriceTry = 5450.0, quantity = 2),
            CartItem(productId = "b", productName = "Pop Filtre", unitPriceTry = 890.0, quantity = 3)
        )

        assertEquals(10900.0, items[0].lineTotalTry, 0.001)
        assertEquals(2670.0, items[1].lineTotalTry, 0.001)
        assertEquals(13570.0, items.sumOf { it.lineTotalTry }, 0.001)
    }

    @Test
    fun orderSerializationPreservesItemsAndStatus() {
        val order = Order(
            id = "ord_1",
            userId = "u1",
            userFullName = "Emre Test",
            userEmail = "emre@test.com",
            shippingAddress = "Kocaeli",
            totalTry = 9750.0,
            status = OrderStatus.APPROVED,
            items = listOf(
                OrderItem(productId = "p4", productName = "Scarlett 2i2", unitPriceTry = 9750.0, quantity = 1)
            )
        )

        val restored = Order.fromFirestoreMap("ord_1", order.toFirestoreMap())
        assertEquals(OrderStatus.APPROVED, restored.status)
        assertEquals(1, restored.items.size)
        assertEquals(9750.0, restored.totalTry, 0.001)
    }

    @Test
    fun durationFormatterFormatsMillisecondsCorrectly() {
        assertEquals("3:45", Formatters.formatDurationMs(225_000L))
        assertEquals("--:--", Formatters.formatDurationMs(null))
    }
}
