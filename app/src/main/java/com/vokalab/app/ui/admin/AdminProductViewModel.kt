package com.vokalab.app.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vokalab.app.data.repository.ProductRepository
import com.vokalab.app.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminProductsUiState(
    val products: List<Product> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val isBusy: Boolean = false,
    val message: String? = null,
    val errorMessage: String? = null
)

private data class AdminProductActionState(
    val searchQuery: String = "",
    val isBusy: Boolean = false,
    val message: String? = null,
    val errorMessage: String? = null
)

class AdminProductViewModel(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val actionState = MutableStateFlow(AdminProductActionState())

    val uiState: StateFlow<AdminProductsUiState> = combine(
        productRepository.observeAllProducts(),
        actionState
    ) { allProducts, action ->
        val query = action.searchQuery.trim()
        val filtered = if (query.isEmpty()) {
            allProducts
        } else {
            allProducts.filter {
                it.name.contains(query, ignoreCase = true) ||
                    it.category.contains(query, ignoreCase = true)
            }
        }
        AdminProductsUiState(
            products = filtered,
            searchQuery = action.searchQuery,
            isLoading = false,
            isBusy = action.isBusy,
            message = action.message,
            errorMessage = action.errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = AdminProductsUiState(isLoading = true)
    )

    fun onSearchQueryChange(query: String) {
        actionState.update { it.copy(searchQuery = query) }
    }

    fun toggleSaleStatus(product: Product, targetOnSale: Boolean) {
        if (targetOnSale && product.stock <= 0) {
            actionState.update {
                it.copy(
                    errorMessage = "'${product.name}' için stok 0 olduğundan satışa sunulamaz. Önce stok adedini artırın.",
                    message = null
                )
            }
            return
        }

        viewModelScope.launch {
            actionState.update { it.copy(isBusy = true, errorMessage = null, message = null) }
            productRepository.toggleSaleStatus(product.id, targetOnSale).fold(
                onSuccess = {
                    val statusText = if (targetOnSale) "satışa sunuldu" else "satıştan kaldırıldı"
                    actionState.update {
                        it.copy(isBusy = false, message = "${product.name} $statusText.")
                    }
                },
                onFailure = { err ->
                    actionState.update {
                        it.copy(
                            isBusy = false,
                            errorMessage = err.localizedMessage ?: "Satış durumu güncellenemedi."
                        )
                    }
                }
            )
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            actionState.update { it.copy(isBusy = true, errorMessage = null, message = null) }
            productRepository.deleteProduct(product.id).fold(
                onSuccess = {
                    actionState.update {
                        it.copy(isBusy = false, message = "${product.name} silindi.")
                    }
                },
                onFailure = { err ->
                    actionState.update {
                        it.copy(
                            isBusy = false,
                            errorMessage = err.localizedMessage ?: "Ürün silinemedi."
                        )
                    }
                }
            )
        }
    }

    fun saveProduct(product: Product, isEdit: Boolean, onSaved: () -> Unit) {
        viewModelScope.launch {
            actionState.update { it.copy(isBusy = true, errorMessage = null, message = null) }
            val result = if (isEdit) {
                productRepository.updateProduct(product)
            } else {
                productRepository.addProduct(product).map { Unit }
            }

            result.fold(
                onSuccess = {
                    actionState.update {
                        it.copy(
                            isBusy = false,
                            message = if (isEdit) "Ürün bilgileri güncellendi." else "Yeni ürün eklendi."
                        )
                    }
                    onSaved()
                },
                onFailure = { err ->
                    actionState.update {
                        it.copy(
                            isBusy = false,
                            errorMessage = err.localizedMessage ?: "Ürün kaydedilemedi."
                        )
                    }
                }
            )
        }
    }

    fun seedSampleProducts() {
        viewModelScope.launch {
            actionState.update { it.copy(isBusy = true, errorMessage = null, message = null) }
            productRepository.seedSampleProducts().fold(
                onSuccess = { addedCount ->
                    val text = if (addedCount > 0) {
                        "$addedCount adet örnek stüdyo ekipmanı eklendi / görselleri güncellendi."
                    } else {
                        "Tüm örnek ürünler ve görseller güncel durumda."
                    }
                    actionState.update { it.copy(isBusy = false, message = text) }
                },
                onFailure = { err ->
                    actionState.update {
                        it.copy(
                            isBusy = false,
                            errorMessage = err.localizedMessage ?: "Örnek ürünler yüklenemedi."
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
        fun factory(productRepository: ProductRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AdminProductViewModel(productRepository) as T
                }
            }
    }
}
