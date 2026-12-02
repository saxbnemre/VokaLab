package com.vokalab.app.model

data class FrankfurterResponse(
    val amount: Double = 1.0,
    val base: String = "TRY",
    val date: String = "",
    val rates: Map<String, Double> = emptyMap()
)

data class CurrencyOption(
    val code: String,
    val displayName: String,
    val symbol: String
)

object SupportedCurrencies {
    val all = listOf(
        CurrencyOption("USD", "ABD Doları", "$"),
        CurrencyOption("EUR", "Euro", "€"),
        CurrencyOption("GBP", "İngiliz Sterlini", "£"),
        CurrencyOption("CHF", "İsviçre Frangı", "CHF"),
        CurrencyOption("JPY", "Japon Yeni", "¥")
    )

    val symbolsQuery: String = all.joinToString(",") { it.code }
}
