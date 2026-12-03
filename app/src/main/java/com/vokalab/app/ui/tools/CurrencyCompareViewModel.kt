package com.vokalab.app.ui.tools

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vokalab.app.data.repository.CurrencyRepository
import com.vokalab.app.data.repository.ProductRepository
import com.vokalab.app.model.CurrencyOption
import com.vokalab.app.model.Product
import com.vokalab.app.model.SupportedCurrencies
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CurrencyCompareUiState(
    val selectedCurrency: CurrencyOption = SupportedCurrencies.all.first(),
    val ratesDate: String = "",
    val ratesFromTry: Map<String, Double> = emptyMap(),
    val customTryInput: String = "10000",
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
) {
    val activeRate: Double?
        get() = ratesFromTry[selectedCurrency.code]

    val parsedCustomTry: Double
        get() = customTryInput.replace(",", ".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

    fun convertFromTry(amountTry: Double, currencyCode: String = selectedCurrency.code): Double? {
        val rate = ratesFromTry[currencyCode] ?: return null
        return amountTry * rate
    }

    fun tryPerOneUnit(currencyCode: String): Double? {
        val rate = ratesFromTry[currencyCode] ?: return null
        return if (rate > 0.0) 1.0 / rate else null
    }
}

private data class RatesState(
    val selectedCurrency: CurrencyOption = SupportedCurrencies.all.first(),
    val ratesDate: String = "",
    val ratesFromTry: Map<String, Double> = emptyMap(),
    val customTryInput: String = "10000",
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class CurrencyCompareViewModel(
    private val currencyRepository: CurrencyRepository,
    productRepository: ProductRepository
) : ViewModel() {

    private val ratesState = MutableStateFlow(RatesState())

    val uiState: StateFlow<CurrencyCompareUiState> = combine(
        ratesState,
        productRepository.observeActiveCatalogProducts()
    ) { rates, products ->
        CurrencyCompareUiState(
            selectedCurrency = rates.selectedCurrency,
            ratesDate = rates.ratesDate,
            ratesFromTry = rates.ratesFromTry,
            customTryInput = rates.customTryInput,
            products = products,
            isLoading = rates.isLoading,
            errorMessage = rates.errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = CurrencyCompareUiState()
    )

    init {
        loadRates(forceRefresh = false)
    }

    fun loadRates(forceRefresh: Boolean = true) {
        viewModelScope.launch {
            ratesState.update { it.copy(isLoading = true, errorMessage = null) }
            currencyRepository.getTryExchangeRates(forceRefresh = forceRefresh).fold(
                onSuccess = { response ->
                    ratesState.update {
                        it.copy(
                            ratesDate = response.date,
                            ratesFromTry = response.rates,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { err ->
                    ratesState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.localizedMessage ?: "Döviz kurları alınamadı."
                        )
                    }
                }
            )
        }
    }

    fun onCurrencySelected(option: CurrencyOption) {
        ratesState.update { it.copy(selectedCurrency = option) }
    }

    fun onCustomAmountChange(input: String) {
        val filtered = input.filter { it.isDigit() || it == '.' || it == ',' }.take(12)
        ratesState.update { it.copy(customTryInput = filtered) }
    }

    companion object {
        fun factory(
            currencyRepository: CurrencyRepository,
            productRepository: ProductRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CurrencyCompareViewModel(currencyRepository, productRepository) as T
            }
        }
    }
}
