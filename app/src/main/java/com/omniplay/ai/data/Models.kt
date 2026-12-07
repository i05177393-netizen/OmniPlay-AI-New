package com.omniplay.ai.data

// 1. फोन में मौजूद गानों के लिए
data class LocalSong(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val contentUri: String
)

// 2. इंटरनेट पर चलने वाले रेडियो/लाइव स्ट्रीम के लिए
data class LiveStream(
    val id: String,
    val name: String,
    val streamUrl: String,
    val logoUrl: String?
)

// 3. लिरिक्स (गाने के बोल) सर्च करने के रिजल्ट के लिए
sealed interface LyricsResult {
    data class Success(val lyrics: String) : LyricsResult
    data class NotFound(val message: String) : LyricsResult
    data class NetworkError(val message: String) : LyricsResult
}

// 4. म्यूजिक प्लेयर की स्थिति (क्या चल रहा है, कितना बजा है आदि)
data class PlayerState(
    val currentSong: LocalSong? = null,
    val currentStream: LiveStream? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0,
    val durationMs: Long = 0
) {
    val title: String
        get() = currentSong?.title ?: currentStream?.name ?: "Nothing playing"
        
    val subtitle: String
        get() = currentSong?.artist ?: currentStream?.streamUrl?.let { "Live" } ?: ""
}
