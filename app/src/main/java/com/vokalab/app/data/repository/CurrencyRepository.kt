package com.vokalab.app.data.repository

import com.vokalab.app.data.remote.FrankfurterApi
import com.vokalab.app.model.FrankfurterResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class CurrencyRepository(
    private val api: FrankfurterApi
) {
    private var cachedResponse: FrankfurterResponse? = null
    private var cachedAtMs: Long = 0L

    suspend fun getTryExchangeRates(forceRefresh: Boolean = false): Result<FrankfurterResponse> =
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val cache = cachedResponse
            if (!forceRefresh && cache != null && (now - cachedAtMs) < 10 * 60 * 1000L) {
                return@withContext Result.success(cache)
            }

            runCatching {
                val response = api.getLatestRates(base = "TRY")
                cachedResponse = response
                cachedAtMs = now
                response
            }.recoverCatching { error ->
                if (cache != null) {
                    cache
                } else {
                    throw when (error) {
                        is HttpException -> IllegalStateException("Kur servisi yanıt vermedi (HTTP ${error.code()}).")
                        is IOException -> IllegalStateException("Kur verisi alınamadı. İnternet bağlantınızı kontrol edin.")
                        else -> IllegalStateException(error.localizedMessage ?: "Kur verisi alınırken hata oluştu.")
                    }
                }
            }
        }
}
