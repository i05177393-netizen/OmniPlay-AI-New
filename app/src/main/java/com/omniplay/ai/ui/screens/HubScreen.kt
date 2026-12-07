package com.omniplay.ai.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.omniplay.ai.ui.components.SafeWebView

@Composable
fun HubScreen() {
    // Step 13 वाले SafeWebView का इस्तेमाल करके YouTube Music खोल रहे हैं
    SafeWebView(
        url = "https://music.youtube.com",
        modifier = Modifier.fillMaxSize()
    )
}
