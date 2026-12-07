package com.omniplay.ai.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class LyricsRepository(
    private val baseUrl: String = "https://api.lyrics.ovh/v1"
) {
    companion object {
        private const val TAG = "LyricsRepo"
    }

    // गाने के कलाकार (Artist) और नाम (Title) से लिरिक्स खोजने के लिए
    suspend fun fetch(artist: String, title: String): LyricsResult =
        withContext(Dispatchers.IO) {
            val a = artist.trim().ifBlank { return@withContext LyricsResult.NotFound("Empty artist") }
            val t = title.trim().ifBlank { return@withContext LyricsResult.NotFound("Empty title") }
            val endpoint = "$baseUrl/${enc(a)}/${enc(t)}"
            
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 10_000
                    setRequestProperty("User-Agent", "OmniPlay-AI/1.0")
                    setRequestProperty("Accept", "application/json")
                }
                
                val code = conn.responseCode
                if (code == 404) return@withContext LyricsResult.NotFound("Not found")
                if (code !in 200..299) return@withContext LyricsResult.NetworkError("HTTP $code")
                
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val lyrics = JSONObject(body).optString("lyrics", "").trim()
                
                if (lyrics.isBlank()) {
                    LyricsResult.NotFound("No lyrics")
                } else {
                    LyricsResult.Success(lyrics)
                }
            } catch (e: Exception) {
                Log.e(TAG, "fetch failed", e)
                LyricsResult.NetworkError(e.message ?: "Unknown error")
            } finally {
                // 🔑 कनेक्शन को बंद करना ज़रूरी है ताकि मेमोरी लीक न हो
                conn?.disconnect() 
            }
        }

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")
}
