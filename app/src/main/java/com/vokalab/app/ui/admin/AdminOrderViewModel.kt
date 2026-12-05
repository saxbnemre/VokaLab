package com.vokalab.app.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vokalab.app.data.repository.OrderRepository
import com.vokalab.app.model.Order
import com.vokalab.app.model.OrderStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminOrdersUiState(
    val orders: List<Order> = emptyList(),
    val selectedStatus: OrderStatus? = null,
    val pendingCount: Int = 0,
    val isLoading: Boolean = true,
    val isBusy: Boolean = false,
    val message: String? = null,
    val errorMessage: String? = null
)

private data class AdminOrderActionState(
    val selectedStatus: OrderStatus? = null,
    val isBusy: Boolean = false,
    val message: String? = null,
    val errorMessage: String? = null
)

class AdminOrderViewModel(
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val actionState = MutableStateFlow(AdminOrderActionState())

    val uiState: StateFlow<AdminOrdersUiState> = combine(
        orderRepository.observeAllOrders(),
        actionState
    ) { allOrders, action ->
        val filtered = if (action.selectedStatus == null) {
            allOrders
        } else {
            allOrders.filter { it.status == action.selectedStatus }
        }
        AdminOrdersUiState(
            orders = filtered,
            selectedStatus = action.selectedStatus,
            pendingCount = allOrders.count { it.status == OrderStatus.PENDING },
            isLoading = false,
            isBusy = action.isBusy,
            message = action.message,
            errorMessage = action.errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = AdminOrdersUiState(isLoading = true)
    )

    fun onStatusFilterSelected(status: OrderStatus?) {
        actionState.update { it.copy(selectedStatus = status) }
    }

    fun approveOrder(order: Order) {
        viewModelScope.launch {
            actionState.update { it.copy(isBusy = true, errorMessage = null, message = null) }
            orderRepository.approveOrder(order.id).fold(
                onSuccess = {
                    actionState.update {
                        it.copy(
                            isBusy = false,
                            message = "Sipariş #${order.id.take(6).uppercase()} onaylandı."
                        )
                    }
                },
                onFailure = { err ->
                    actionState.update {
                        it.copy(
                            isBusy = false,
                            errorMessage = err.localizedMessage ?: "Sipariş onaylanamadı."
                        )
                    }
                }
            )
        }
    }

    fun rejectOrder(order: Order) {
        viewModelScope.launch {
            actionState.update { it.copy(isBusy = true, errorMessage = null, message = null) }
            orderRepository.rejectOrder(order.id).fold(
                onSuccess = {
                    actionState.update {
                        it.copy(
                            isBusy = false,
                            message = "Sipariş #${order.id.take(6).uppercase()} reddedildi ve ürün stokları iade edildi."
                        )
                    }
                },
                onFailure = { err ->
                    actionState.update {
                        it.copy(
                            isBusy = false,
                            errorMessage = err.localizedMessage ?: "Sipariş reddedilemedi."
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
        fun factory(orderRepository: OrderRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AdminOrderViewModel(orderRepository) as T
                }
            }
    }
}
