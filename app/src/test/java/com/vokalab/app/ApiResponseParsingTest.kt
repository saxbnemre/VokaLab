package com.vokalab.app

import com.google.gson.Gson
import com.vokalab.app.model.DeezerSearchResponse
import com.vokalab.app.model.DeezerTrackDetail
import com.vokalab.app.model.FrankfurterResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ApiResponseParsingTest {

    private val gson = Gson()

    @Test
    fun parsesDeezerTrackSearchResponse() {
        val json = """
            {
              "total": 300,
              "data": [
                {
                  "id": 136889400,
                  "title": "Starboy",
                  "duration": 230,
                  "preview": "https://cdnt-preview.dzcdn.net/sample.mp3",
                  "artist": { "id": 4050205, "name": "The Weeknd" },
                  "album": {
                    "id": 14652356,
                    "title": "Starboy",
                    "cover_medium": "https://cdn-images.dzcdn.net/images/cover/abc/250x250.jpg",
                    "cover_big": "https://cdn-images.dzcdn.net/images/cover/abc/500x500.jpg"
                  }
                }
              ]
            }
        """.trimIndent()

        val parsed = gson.fromJson(json, DeezerSearchResponse::class.java)
        assertEquals(1, parsed.data.size)
        val track = parsed.data.first()
        assertEquals("Starboy", track.displayTitle)
        assertEquals("The Weeknd", track.artistName)
        assertEquals("Starboy", track.albumTitle)
        assertEquals(230, track.duration)
        assertEquals("https://cdnt-preview.dzcdn.net/sample.mp3", track.preview)
    }

    @Test
    fun parsesDeezerTrackDetailWithBpmAndGain() {
        val json = """
            {
              "id": 136889400,
              "title": "Starboy",
              "duration": 230,
              "bpm": 186.23,
              "gain": -8.2,
              "release_date": "2016-11-25",
              "preview": "https://cdnt-preview.dzcdn.net/sample.mp3"
            }
        """.trimIndent()

        val detail = gson.fromJson(json, DeezerTrackDetail::class.java)
        assertEquals(186, detail.roundedBpm)
        assertEquals(-8.2, detail.gain ?: 0.0, 0.01)
        assertEquals("2016", detail.releaseYear)
    }

    @Test
    fun parsesFrankfurterLatestTryRatesResponse() {
        val json = """
            {
              "amount": 1.0,
              "base": "TRY",
              "date": "2026-12-02",
              "rates": {
                "USD": 0.019661,
                "EUR": 0.018111,
                "GBP": 0.015102
              }
            }
        """.trimIndent()

        val parsed = gson.fromJson(json, FrankfurterResponse::class.java)
        assertEquals("TRY", parsed.base)
        assertEquals("2026-12-02", parsed.date)
        assertNotNull(parsed.rates["USD"])
        assertEquals(0.019661, parsed.rates["USD"] ?: 0.0, 0.000001)
    }
}
