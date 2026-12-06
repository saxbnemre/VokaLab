package com.vokalab.app.data.repository

import com.vokalab.app.data.remote.DeezerApi
import com.vokalab.app.model.DeezerTrack
import com.vokalab.app.model.DeezerTrackDetail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class DeezerRepository(
    private val api: DeezerApi
) {
    private val detailCache = mutableMapOf<Long, DeezerTrackDetail>()

    suspend fun searchTracks(query: String): Result<List<DeezerTrack>> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.length < 2) {
            return@withContext Result.failure(IllegalArgumentException("Arama için en az 2 karakter girin."))
        }
        runCatching {
            api.searchTracks(query = clean).data
        }.recoverCatching { throw mapError(it) }
    }

    suspend fun getTrackDetail(trackId: Long): Result<DeezerTrackDetail> = withContext(Dispatchers.IO) {
        detailCache[trackId]?.let { return@withContext Result.success(it) }
        runCatching {
            val detail = api.getTrackDetail(trackId)
            detailCache[trackId] = detail
            detail
        }.recoverCatching { throw mapError(it) }
    }

    private fun mapError(error: Throwable): Exception = when (error) {
        is HttpException -> IllegalStateException("Deezer servisi yanıt vermedi (HTTP ${error.code()}).")
        is IOException -> IllegalStateException("İnternet bağlantısı kurulamadı. Bağlantınızı kontrol edin.")
        else -> IllegalStateException(error.localizedMessage ?: "Parça bilgisi alınırken hata oluştu.")
    }
}
