package se.springer.musicmodifier.data.model

import android.net.Uri

data class PreparedAudioTrack (
    val originalTrack: AudioTrack,
    val reversedFileUri: Uri
)