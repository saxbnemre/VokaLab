package com.vokalab.app.ui.catalog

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

data class CatalogUiState(
    val products: List<Product> = emptyList(),
    val totalCatalogCount: Int = 0,
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val isLoading: Boolean = true
)

class CatalogViewModel(
    productRepository: ProductRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<String?>(null)

    val uiState: StateFlow<CatalogUiState> = combine(
        productRepository.observeActiveCatalogProducts(),
        searchQuery,
        selectedCategory
    ) { allProducts, query, category ->
        val cleanQuery = query.trim()
        val filtered = allProducts.filter { product ->
            val matchesCategory = category == null ||
                product.category.equals(category, ignoreCase = true)
            val matchesQuery = cleanQuery.isEmpty() ||
                product.name.contains(cleanQuery, ignoreCase = true) ||
                product.description.contains(cleanQuery, ignoreCase = true) ||
                product.category.contains(cleanQuery, ignoreCase = true)
            matchesCategory && matchesQuery
        }

        CatalogUiState(
            products = filtered,
            totalCatalogCount = allProducts.size,
            searchQuery = query,
            selectedCategory = category,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = CatalogUiState(isLoading = true)
    )

    fun onSearchQueryChange(newQuery: String) {
        searchQuery.value = newQuery
    }

    fun onCategorySelected(category: String?) {
        selectedCategory.value = category
    }

    companion object {
        fun factory(productRepository: ProductRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CatalogViewModel(productRepository) as T
                }
            }
    }
}
