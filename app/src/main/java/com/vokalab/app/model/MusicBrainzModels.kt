package com.vokalab.app.model

import com.google.gson.annotations.SerializedName

data class ArtistSearchResponse(
    val count: Int = 0,
    val artists: List<MbArtist> = emptyList()
)

data class MbArtist(
    val id: String = "",
    val name: String = "",
    val type: String? = null,
    val country: String? = null,
    val disambiguation: String? = null,
    val score: Int = 0,
    val area: MbArea? = null,
    @SerializedName("life-span")
    val lifeSpan: MbLifeSpan? = null,
    val tags: List<MbTag> = emptyList()
)

data class MbArea(
    val name: String? = null
)

data class MbLifeSpan(
    val begin: String? = null,
    val end: String? = null,
    val ended: Boolean? = null
)

data class MbTag(
    val name: String = "",
    val count: Int = 0
)

data class RecordingSearchResponse(
    val count: Int = 0,
    val recordings: List<MbRecording> = emptyList()
)

data class MbRecording(
    val id: String = "",
    val title: String = "",
    val length: Long? = null,
    val score: Int = 0,
    @SerializedName("first-release-date")
    val firstReleaseDate: String? = null,
    @SerializedName("artist-credit")
    val artistCredit: List<MbArtistCredit> = emptyList(),
    val releases: List<MbRelease> = emptyList()
) {
    val primaryArtistName: String
        get() = artistCredit.joinToString(", ") { it.name ?: it.artist?.name.orEmpty() }
            .ifBlank { "Bilinmeyen Sanatçı" }

    val primaryReleaseTitle: String?
        get() = releases.firstOrNull()?.title
}

data class MbArtistCredit(
    val name: String? = null,
    val artist: MbArtistRef? = null
)

data class MbArtistRef(
    val id: String = "",
    val name: String = ""
)

data class MbRelease(
    val id: String = "",
    val title: String = "",
    val date: String? = null
)
