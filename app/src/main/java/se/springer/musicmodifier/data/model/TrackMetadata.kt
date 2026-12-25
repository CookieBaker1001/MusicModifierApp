package se.springer.musicmodifier.data.model

data class TrackMetadata(
    val id: String,
    val title: String,
    val artist: String? = null,
    val album: String? = null,
    val lyrics: String? = null,
    val importedAt: Long = 0L
)