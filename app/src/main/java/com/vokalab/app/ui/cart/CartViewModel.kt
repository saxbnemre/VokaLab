package com.vokalab.app.ui.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vokalab.app.data.repository.CartRepository
import com.vokalab.app.data.repository.OrderRepository
import com.vokalab.app.data.repository.ProductRepository
import com.vokalab.app.model.CartItem
import com.vokalab.app.model.Product
import com.vokalab.app.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CartUiState(
    val items: List<CartItem> = emptyList(),
    val stockByProductId: Map<String, Int> = emptyMap(),
    val totalTry: Double = 0.0,
    val totalItemCount: Int = 0,
    val isSubmittingOrder: Boolean = false,
    val message: String? = null,
    val errorMessage: String? = null,
    val lastOrderId: String? = null
)

private data class CartActionState(
    val isSubmittingOrder: Boolean = false,
    val message: String? = null,
    val errorMessage: String? = null,
    val lastOrderId: String? = null
)

class CartViewModel(
    private val uid: String,
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository,
    productRepository: ProductRepository
) : ViewModel() {

    private val actionState = MutableStateFlow(CartActionState())

    val uiState: StateFlow<CartUiState> = combine(
        cartRepository.observeCart(uid),
        productRepository.observeAllProducts(),
        actionState
    ) { items, products, action ->
        val stockMap = products.associate { it.id to it.stock }
        CartUiState(
            items = items,
            stockByProductId = stockMap,
            totalTry = items.sumOf { it.lineTotalTry },
            totalItemCount = items.sumOf { it.quantity },
            isSubmittingOrder = action.isSubmittingOrder,
            message = action.message,
            errorMessage = action.errorMessage,
            lastOrderId = action.lastOrderId
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = CartUiState()
    )

    fun addToCart(product: Product, quantity: Int = 1) {
        viewModelScope.launch {
            cartRepository.addToCart(uid, product, quantity).fold(
                onSuccess = {
                    actionState.update {
                        it.copy(
                            message = "${product.name} sepete eklendi.",
                            errorMessage = null
                        )
                    }
                },
                onFailure = { err ->
                    actionState.update {
                        it.copy(
                            message = err.localizedMessage ?: "Sepete eklenemedi.",
                            errorMessage = err.localizedMessage
                        )
                    }
                }
            )
        }
    }

    fun increment(item: CartItem) {
        val stock = uiState.value.stockByProductId[item.productId]
        viewModelScope.launch {
            cartRepository.updateQuantity(uid, item.productId, item.quantity + 1, stock).onFailure { err ->
                actionState.update { it.copy(errorMessage = err.localizedMessage) }
            }
        }
    }

    fun decrement(item: CartItem) {
        viewModelScope.launch {
            cartRepository.updateQuantity(uid, item.productId, item.quantity - 1).onFailure { err ->
                actionState.update { it.copy(errorMessage = err.localizedMessage) }
            }
        }
    }

    fun removeItem(productId: String) {
        viewModelScope.launch {
            cartRepository.removeFromCart(uid, productId).onFailure { err ->
                actionState.update { it.copy(errorMessage = err.localizedMessage) }
            }
        }
    }

    fun placeOrder(user: User, shippingAddress: String, note: String) {
        val currentItems = uiState.value.items
        if (currentItems.isEmpty()) {
            actionState.update { it.copy(errorMessage = "Sepetiniz boş.") }
            return
        }
        if (shippingAddress.trim().length < 5) {
            actionState.update { it.copy(errorMessage = "Lütfen eksiksiz bir teslimat adresi girin.") }
            return
        }

        viewModelScope.launch {
            actionState.update {
                it.copy(isSubmittingOrder = true, errorMessage = null, message = null, lastOrderId = null)
            }
            orderRepository.placeOrder(user, currentItems, shippingAddress, note).fold(
                onSuccess = { orderId ->
                    actionState.update {
                        it.copy(
                            isSubmittingOrder = false,
                            message = "Siparişiniz başarıyla oluşturuldu. Yönetici onayı bekleniyor.",
                            errorMessage = null,
                            lastOrderId = orderId
                        )
                    }
                },
                onFailure = { err ->
                    actionState.update {
                        it.copy(
                            isSubmittingOrder = false,
                            errorMessage = err.localizedMessage ?: "Sipariş oluşturulamadı."
                        )
                    }
                }
            )
        }
    }

    fun clearMessages() {
        actionState.update { it.copy(message = null, errorMessage = null) }
    }

    companion object {
        fun factory(
            uid: String,
            cartRepository: CartRepository,
            orderRepository: OrderRepository,
            productRepository: ProductRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CartViewModel(uid, cartRepository, orderRepository, productRepository) as T
            }
        }
    }
}
