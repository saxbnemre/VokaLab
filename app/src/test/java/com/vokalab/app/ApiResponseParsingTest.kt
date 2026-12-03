package com.vokalab.app

import com.google.gson.Gson
import com.vokalab.app.model.ArtistSearchResponse
import com.vokalab.app.model.FrankfurterResponse
import com.vokalab.app.model.RecordingSearchResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ApiResponseParsingTest {

    private val gson = Gson()

    @Test
    fun parsesMusicBrainzArtistSearchResponse() {
        val json = """
            {
              "count": 1,
              "artists": [
                {
                  "id": "056e4f3e-d505-4dad-8ec1-d04f521cbb56",
                  "type": "Group",
                  "score": 100,
                  "name": "Daft Punk",
                  "country": "FR",
                  "disambiguation": "French electronic duo",
                  "area": { "name": "France" },
                  "life-span": { "begin": "1993", "end": "2021-02-22", "ended": true },
                  "tags": [
                    { "count": 42, "name": "electronic" },
                    { "count": 22, "name": "house" }
                  ]
                }
              ]
            }
        """.trimIndent()

        val parsed = gson.fromJson(json, ArtistSearchResponse::class.java)
        assertEquals(1, parsed.artists.size)
        val artist = parsed.artists.first()
        assertEquals("Daft Punk", artist.name)
        assertEquals("Group", artist.type)
        assertEquals("France", artist.area?.name)
        assertEquals("1993", artist.lifeSpan?.begin)
        assertEquals(2, artist.tags.size)
    }

    @Test
    fun parsesMusicBrainzRecordingSearchResponse() {
        val json = """
            {
              "count": 1,
              "recordings": [
                {
                  "id": "rec-123",
                  "title": "Around the World",
                  "length": 429000,
                  "first-release-date": "1997-01-20",
                  "artist-credit": [
                    { "name": "Daft Punk", "artist": { "id": "a1", "name": "Daft Punk" } }
                  ],
                  "releases": [
                    { "id": "r1", "title": "Homework", "date": "1997-01-20" }
                  ]
                }
              ]
            }
        """.trimIndent()

        val parsed = gson.fromJson(json, RecordingSearchResponse::class.java)
        assertEquals(1, parsed.recordings.size)
        val recording = parsed.recordings.first()
        assertEquals("Around the World", recording.title)
        assertEquals("Daft Punk", recording.primaryArtistName)
        assertEquals("Homework", recording.primaryReleaseTitle)
        assertEquals(429_000L, recording.length)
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
