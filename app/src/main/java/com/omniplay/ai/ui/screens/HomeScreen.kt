package com.omniplay.ai.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    onOpenMusic: () -> Unit,
    onOpenHub: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "OmniPlay AI",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Your all-in-one music companion",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(40.dp))

        // Music Player वाला बटन
        Button(
            onClick = onOpenMusic, 
            modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            Text("🎵 Music Player")
        }
        
        Spacer(Modifier.height(16.dp))
        
        // YouTube Music Hub वाला बटन
        Button(
            onClick = onOpenHub, 
            modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            Text("🌐 YouTube Music Hub")
        }
    }
}
