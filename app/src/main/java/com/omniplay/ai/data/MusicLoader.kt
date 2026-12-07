package com.omniplay.ai.data

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

class MusicLoader(private val context: Context) {

    companion object {
        private const val TAG = "MusicLoader"
    }

    // 1. फोन के अंदर से गानों को लोड करने के लिए (Storage से)
    suspend fun loadLocalSongs(): List<LocalSong> = withContext(Dispatchers.IO) {
        val result = mutableListOf<LocalSong>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION
        )
        runCatching {
            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                "${MediaStore.Audio.Media.IS_MUSIC} != 0",
                null,
                "${MediaStore.Audio.Media.TITLE} ASC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleIdx = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistIdx = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumIdx = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val durIdx = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idIdx)
                    val uri = ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id
                    ).toString()
                    result += LocalSong(
                        id = id,
                        title = cursor.getString(titleIdx) ?: "Unknown",
                        artist = cursor.getString(artistIdx) ?: "Unknown",
                        album = cursor.getString(albumIdx) ?: "",
                        durationMs = cursor.getLong(durIdx),
                        contentUri = uri
                    )
                }
            }
        }.onFailure { Log.e(TAG, "loadLocalSongs failed", it) }
        result
    }

    // 2. इंटरनेट (API) से लाइव रेडियो स्ट्रीम लोड करने के लिए
    suspend fun loadLiveStreams(apiUrl: String): List<LiveStream> = withContext(Dispatchers.IO) {
        if (apiUrl.isBlank()) return@withContext emptyList()
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                Log.w(TAG, "Live streams HTTP $code")
                return@withContext emptyList()
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val arr = JSONArray(body)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        LiveStream(
                            id = o.optString("id", i.toString()),
                            name = o.optString("name", "Station $i"),
                            streamUrl = o.optString("url", ""),
                            logoUrl = o.optString("logo").ifBlank { null }
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "loadLiveStreams failed", e)
            emptyList()
        } finally {
            conn?.disconnect() // कनेक्शन लीक नहीं होगा
        }
    }

    // 3. दोनों को एक साथ (Parallel) लोड करने के लिए
    suspend fun loadEverything(apiUrl: String): Pair<List<LocalSong>, List<LiveStream>> =
        withContext(Dispatchers.IO) {
            val localDeferred = async { loadLocalSongs() }
            val liveDeferred = async { loadLiveStreams(apiUrl) }
            localDeferred.await() to liveDeferred.await()
        }
}
