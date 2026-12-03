package com.vokalab.app.ui.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vokalab.app.data.repository.OrderRepository
import com.vokalab.app.model.Order
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class UserOrdersUiState(
    val orders: List<Order> = emptyList(),
    val isLoading: Boolean = true
)

class OrderViewModel(
    uid: String,
    orderRepository: OrderRepository
) : ViewModel() {

    val uiState: StateFlow<UserOrdersUiState> = orderRepository.observeUserOrders(uid)
        .map { UserOrdersUiState(orders = it, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = UserOrdersUiState(isLoading = true)
        )

    companion object {
        fun factory(uid: String, orderRepository: OrderRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return OrderViewModel(uid, orderRepository) as T
                }
            }
    }
}
