package se.springer.musicmodifier.data.model

import android.net.Uri

data class AudioTrack(
    val id: String,
    val title: String,
    val fileUri: Uri,
    val duration: Long = 0L,
    val artist: String? = null,
    val album: String? = null,
    val lyrics: String? = null,
    val importedAt: Long = 0L
)