package com.omniplay.ai.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.omniplay.ai.ui.components.PlayerBar
import com.omniplay.ai.ui.screens.HomeScreen
import com.omniplay.ai.ui.screens.HubScreen
import com.omniplay.ai.ui.screens.MusicScreen
import com.omniplay.ai.viewmodel.PlayerViewModel

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val playerVm: PlayerViewModel = viewModel()
    val playerState by playerVm.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("OmniPlay AI") },
                navigationIcon = {
                    // अगर होम स्क्रीन पर नहीं हैं, तो पीछे जाने (Back) का बटन दिखाओ
                    if (nav.previousBackStackEntry != null) {
                        IconButton(onClick = { nav.popBackStack() }) {
                            Icon(Icons.Filled.ArrowBack, "Back")
                        }
                    }
                }
            )
        },
        bottomBar = {
            // अगर कोई गाना या स्ट्रीम चल रही है, तो नीचे प्लेयर बार दिखाओ
            if (playerState.currentSong != null || playerState.currentStream != null) {
                PlayerBar(
                    state = playerState,
                    onPlayPause = { playerVm.playPause() }
                )
            }
        }
    ) { padding ->
        // स्क्रीन्स के बीच आने-जाने का रास्ता
        NavHost(
            navController = nav,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {
            composable("home") {
                HomeScreen(
                    onOpenMusic = { nav.navigate("music") },
                    onOpenHub = { nav.navigate("hub") }
                )
            }
            composable("music") { MusicScreen() }
            composable("hub") { HubScreen() }
        }
    }
}
