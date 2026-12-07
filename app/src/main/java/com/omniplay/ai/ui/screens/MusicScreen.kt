package com.omniplay.ai.ui.screens

import android.Manifest
import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.omniplay.ai.data.LyricsResult
import com.omniplay.ai.ui.components.LyricsCard
import com.omniplay.ai.viewmodel.MusicViewModel
import com.omniplay.ai.viewmodel.PlayerViewModel

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MusicScreen(
    musicVm: MusicViewModel = viewModel(),
    playerVm: PlayerViewModel = viewModel()
) {
    // फोन के वर्जन के हिसाब से परमिशन
    val permission = if (Build.VERSION.SDK_INT >= 33) {
        rememberPermissionState(Manifest.permission.READ_MEDIA_AUDIO)
    } else {
        rememberPermissionState(Manifest.permission.READ_EXTERNAL_STORAGE)
    }

    val songs by musicVm.songs.collectAsState()
    val loading by musicVm.loading.collectAsState()
    val lyrics by musicVm.lyrics.collectAsState()

    var showLyricsFor by remember { mutableStateOf<String?>(null) }

    // जब परमिशन मिल जाए, तो गाने लोड करो
    LaunchedEffect(permission.status) {
        if (permission.status.isGranted) musicVm.loadSongs()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        Text("Music Library", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))

        // अगर परमिशन नहीं है तो बटन दिखाओ
        if (!permission.status.isGranted) {
            Button(onClick = { permission.launchPermissionRequest() }) {
                Text("Grant Audio Permission")
            }
            return@Column
        }

        // जब गाने लोड हो रहे हों
        if (loading) {
            CircularProgressIndicator()
            return@Column
        }

        Text("${songs.size} songs found", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(8.dp))

        // गानों की लिस्ट
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(songs) { song ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { playerVm.playSong(song) } // गाने पर क्लिक करने से बजेगा
                        .padding(vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(song.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                song.artist,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        // लिरिक्स देखने का बटन
                        OutlinedButton(onClick = {
                            showLyricsFor = "${song.artist}|${song.title}"
                            musicVm.fetchLyrics(song.artist, song.title)
                        }) {
                            Text("Lyrics")
                        }
                    }
                    HorizontalDivider()
                }
            }
        }

        // जब लिरिक्स दिखाने हों
        if (showLyricsFor != null) {
            Spacer(Modifier.height(8.dp))
            when (val r = lyrics) {
                is LyricsResult.Success -> LyricsCard(text = r.lyrics)
                is LyricsResult.NotFound -> Text("No lyrics: ${r.message}")
                is LyricsResult.NetworkError -> Text("Error: ${r.message}")
                null -> CircularProgressIndicator()
            }
        }
    }
}
