package com.omniplay.ai.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.omniplay.ai.audio.PlayerManager
import com.omniplay.ai.data.LocalSong
import com.omniplay.ai.data.LiveStream
import com.omniplay.ai.data.PlayerState
import kotlinx.coroutines.flow.StateFlow

class PlayerViewModel(app: Application) : AndroidViewModel(app) {

    val manager = PlayerManager(app)
    val state: StateFlow<PlayerState> = manager.state

    fun playSong(song: LocalSong) = manager.playSong(song)
    fun playStream(stream: LiveStream) = manager.playStream(stream)
    fun playPause() = manager.playPause()
    fun seekTo(ms: Long) = manager.seekTo(ms)

    // जब ऐप पूरी तरह बंद हो, तो प्लेयर की मेमोरी फ्री करें
    override fun onCleared() {
        manager.release()
        super.onCleared()
    }
}
