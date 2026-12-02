package com.vokalab.app.data.remote

import com.vokalab.app.model.FrankfurterResponse
import com.vokalab.app.model.SupportedCurrencies
import retrofit2.http.GET
import retrofit2.http.Query

interface FrankfurterApi {
    @GET("v1/latest")
    suspend fun getLatestRates(
        @Query("base") base: String = "TRY",
        @Query("symbols") symbols: String = SupportedCurrencies.symbolsQuery
    ): FrankfurterResponse
}
