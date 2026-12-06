package com.vokalab.app.data.remote

import com.vokalab.app.model.DeezerSearchResponse
import com.vokalab.app.model.DeezerTrackDetail
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface DeezerApi {
    @GET("search")
    suspend fun searchTracks(
        @Query("q") query: String,
        @Query("limit") limit: Int = 18
    ): DeezerSearchResponse

    @GET("track/{id}")
    suspend fun getTrackDetail(
        @Path("id") trackId: Long
    ): DeezerTrackDetail
}
