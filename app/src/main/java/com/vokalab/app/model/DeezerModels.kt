package com.vokalab.app.model

import com.google.gson.annotations.SerializedName

data class DeezerSearchResponse(
    val total: Int = 0,
    val data: List<DeezerTrack> = emptyList()
)

data class DeezerTrack(
    val id: Long = 0L,
    val title: String = "",
    @SerializedName("title_short")
    val titleShort: String? = null,
    val duration: Int = 0,
    val preview: String = "",
    val artist: DeezerArtist? = null,
    val album: DeezerAlbum? = null
) {
    val displayTitle: String
        get() = title.ifBlank { titleShort.orEmpty() }

    val artistName: String
        get() = artist?.name.orEmpty().ifBlank { "Bilinmeyen Sanatçı" }

    val albumTitle: String
        get() = album?.title.orEmpty()

    val coverUrl: String?
        get() = album?.coverMedium?.takeIf { it.isNotBlank() }
            ?: album?.coverBig?.takeIf { it.isNotBlank() }

    val coverLargeUrl: String?
        get() = album?.coverBig?.takeIf { it.isNotBlank() }
            ?: album?.coverMedium?.takeIf { it.isNotBlank() }
}

data class DeezerTrackDetail(
    val id: Long = 0L,
    val title: String = "",
    val duration: Int = 0,
    val bpm: Double = 0.0,
    val gain: Double? = null,
    @SerializedName("release_date")
    val releaseDate: String? = null,
    val preview: String = "",
    val artist: DeezerArtist? = null,
    val album: DeezerAlbum? = null
) {
    val roundedBpm: Int
        get() = bpm.toInt()

    val releaseYear: String?
        get() = releaseDate?.take(4)?.takeIf { it.length == 4 }
}

data class DeezerArtist(
    val id: Long = 0L,
    val name: String = ""
)

data class DeezerAlbum(
    val id: Long = 0L,
    val title: String = "",
    @SerializedName("cover_medium")
    val coverMedium: String? = null,
    @SerializedName("cover_big")
    val coverBig: String? = null
)
