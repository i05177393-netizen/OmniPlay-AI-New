package com.omniplay.ai.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.omniplay.ai.data.LocalSong
import com.omniplay.ai.data.LyricsRepository
import com.omniplay.ai.data.LyricsResult
import com.omniplay.ai.data.MusicLoader
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MusicViewModel(app: Application) : AndroidViewModel(app) {

    private val loader = MusicLoader(app)
    private val lyricsRepo = LyricsRepository()

    private val _songs = MutableStateFlow<List<LocalSong>>(emptyList())
    val songs: StateFlow<List<LocalSong>> = _songs

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _lyrics = MutableStateFlow<LyricsResult?>(null)
    val lyrics: StateFlow<LyricsResult?> = _lyrics

    // गानों को फोन से लोड करने के लिए
    fun loadSongs() {
        viewModelScope.launch {
            _loading.value = true
            runCatching { loader.loadLocalSongs() }
                .onSuccess { _songs.value = it }
                .onFailure { _songs.value = emptyList() }
            _loading.value = false
        }
    }

    // गाने के बोल (Lyrics) लाने के लिए
    fun fetchLyrics(artist: String, title: String) {
        viewModelScope.launch {
            _lyrics.value = null
            _lyrics.value = lyricsRepo.fetch(artist, title)
        }
    }
}
