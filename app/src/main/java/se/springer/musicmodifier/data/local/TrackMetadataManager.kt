package se.springer.musicmodifier.data.local

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import se.springer.musicmodifier.data.model.TrackMetadata
import java.io.File

class TrackMetadataManager(
    context: Context
) {
    private val metadataFile = File(
        context.filesDir,
        "metadata/tracks.json"
    )

    init {
        metadataFile.parentFile?.mkdirs()
    }

    fun getAllMetadata(): List<TrackMetadata> {
        if (!metadataFile.exists()) return emptyList()

        val json = JSONArray(metadataFile.readText())

        return List(json.length()) { index ->
            val item = json.getJSONObject(index)

            TrackMetadata(
                id = item.getString("id"),
                title = item.getString("title"),
                artist = item.optString("artist").takeIf { it.isNotBlank() },
                album = item.optString("album").takeIf { it.isNotBlank() },
                lyrics = item.optString("lyrics").takeIf { it.isNotBlank() },
                importedAt = item.optLong("importedAt", 0L)
            )
        }
    }

    fun getMetadata(id: String): TrackMetadata? {
        return getAllMetadata().find { it.id == id }
    }

    fun saveMetadata(metadata: TrackMetadata) {
        val existing = getAllMetadata().toMutableList()

        val index = existing.indexOfFirst { it.id == metadata.id }

        if (index >= 0) {
            existing[index] = metadata
        } else {
            existing.add(metadata)
        }

        saveAllMetadata(existing)
    }

    fun deleteMetadata(id: String) {
        val updated = getAllMetadata().filterNot { it.id == id }

        saveAllMetadata(updated)
    }

    private fun saveAllMetadata(metadata: List<TrackMetadata>) {
        val json = JSONArray()

        metadata.forEach { track ->
            json.put(
                JSONObject().apply {
                    put("id", track.id)
                    put("title", track.title)
                    put("artist", track.artist)
                    put("album", track.album)
                    put("lyrics", track.lyrics)
                    put("importedAt", track.importedAt)
                }
            )
        }

        metadataFile.writeText(json.toString(4))
    }
}