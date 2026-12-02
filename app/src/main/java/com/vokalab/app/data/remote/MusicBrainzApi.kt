package com.vokalab.app.data.remote

import com.vokalab.app.model.ArtistSearchResponse
import com.vokalab.app.model.RecordingSearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface MusicBrainzApi {
    @GET("artist/")
    suspend fun searchArtists(
        @Query("query") query: String,
        @Query("limit") limit: Int = 15,
        @Query("fmt") format: String = "json"
    ): ArtistSearchResponse

    @GET("recording/")
    suspend fun searchRecordings(
        @Query("query") query: String,
        @Query("limit") limit: Int = 15,
        @Query("fmt") format: String = "json"
    ): RecordingSearchResponse
}
