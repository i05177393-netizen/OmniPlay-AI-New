package com.omniplay.ai.audio

import android.content.Context
import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.omniplay.ai.data.LocalSong
import com.omniplay.ai.data.LiveStream
import com.omniplay.ai.data.PlayerState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class PlayerManager(context: Context) {

    companion object {
        private const val TAG = "PlayerManager"
    }

    private val scope = CoroutineScope(Dispatchers.Main + Job())
    val audioFx = AudioFxController()
    
    // यह गूगल का सबसे एडवांस म्यूजिक प्लेयर (ExoPlayer) है
    val player: ExoPlayer = ExoPlayer.Builder(context.applicationContext).build()

    private val _state = MutableStateFlow(PlayerState())
    val state: StateFlow<PlayerState> = _state

    init {
        // प्लेयर में बदलावों को ट्रैक करने के लिए
        player.addListener(object : Player.Listener {
            
            // जब ऑडियो सेशन बदले (जरूरी है Bass Boost के लिए)
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                audioFx.onAudioSessionChanged(audioSessionId)
            }

            // जब गाना चालू या बंद हो
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _state.value = _state.value.copy(isPlaying = isPlaying)
            }

            // जब गाना लोड हो जाए और उसकी लंबाई पता चले
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    _state.value = _state.value.copy(durationMs = player.duration.coerceAtLeast(0))
                }
            }
        })

        // अगर शुरुआत में ही ऑडियो सेशन मिल जाए
        if (player.audioSessionId != 0) {
            audioFx.onAudioSessionChanged(player.audioSessionId)
        }

        // हर आधे सेकंड में गाने का टाइम (सिकंद) अपडेट करने के लिए
        scope.launch {
            while (isActive) {
                _state.value = _state.value.copy(
                    positionMs = player.currentPosition.coerceAtLeast(0)
                )
                delay(500)
            }
        }
    }

    // फोन के स्टोरेज वाला गाना चलाने के लिए
    fun playSong(song: LocalSong) {
        runCatching {
            player.setMediaItem(MediaItem.fromUri(song.contentUri))
            player.prepare()
            player.play()
            _state.value = PlayerState(
                currentSong = song,
                isPlaying = true,
                durationMs = song.durationMs
            )
        }.onFailure { Log.e(TAG, "playSong failed", it) }
    }

    // इंटरनेट वाला लाइव स्ट्रीम चलाने के लिए
    fun playStream(stream: LiveStream) {
        runCatching {
            player.setMediaItem(MediaItem.fromUri(stream.streamUrl))
            player.prepare()
            player.play()
            _state.value = PlayerState(currentStream = stream, isPlaying = true)
        }.onFailure { Log.e(TAG, "playStream failed", it) }
    }

    // प्ले और पॉज़ करने के लिए
    fun playPause() {
        if (player.isPlaying) player.pause() else player.play()
    }

    // गाने को आगे-पीछे करने के लिए
    fun seekTo(ms: Long) {
        player.seekTo(ms.coerceAtLeast(0))
    }

    // जब ऐप बंद हो तो सबकुछ मेमोरी से साफ करने के लिए
    fun release() {
        scope.coroutineContext[Job]?.cancel()
        audioFx.release()
        player.release()
    }
}
