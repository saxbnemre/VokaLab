package com.vokalab.app.data.repository

import com.vokalab.app.data.remote.MusicBrainzApi
import com.vokalab.app.model.MbArtist
import com.vokalab.app.model.MbRecording
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class MusicBrainzRepository(
    private val api: MusicBrainzApi
) {
    suspend fun searchArtists(query: String): Result<List<MbArtist>> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.length < 2) {
            return@withContext Result.failure(IllegalArgumentException("Arama için en az 2 karakter girin."))
        }
        runCatching {
            api.searchArtists(query = clean).artists
        }.recoverCatching { throw mapNetworkError(it) }
    }

    suspend fun searchRecordings(query: String): Result<List<MbRecording>> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.length < 2) {
            return@withContext Result.failure(IllegalArgumentException("Arama için en az 2 karakter girin."))
        }
        runCatching {
            api.searchRecordings(query = clean).recordings
        }.recoverCatching { throw mapNetworkError(it) }
    }

    private fun mapNetworkError(error: Throwable): Exception = when (error) {
        is HttpException -> when (error.code()) {
            503 -> IllegalStateException("MusicBrainz sunucusu şu an yoğun (HTTP 503). Birkaç saniye sonra tekrar deneyin.")
            400 -> IllegalArgumentException("Arama ifadesi geçersiz.")
            else -> IllegalStateException("MusicBrainz API hatası (HTTP ${error.code()}).")
        }
        is IOException -> IllegalStateException("İnternet bağlantısı kurulamadı. Bağlantınızı kontrol edin.")
        else -> IllegalStateException(error.localizedMessage ?: "Bilinmeyen bir hata oluştu.")
    }
}
