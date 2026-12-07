package com.omniplay.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.omniplay.ai.ui.navigation.AppNavigation
import com.omniplay.ai.ui.theme.OmniPlayTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // स्क्रीन को पूरा इस्तेमाल करने के लिए (Status bar के पीछे तक)
        enableEdgeToEdge()
        
        setContent {
            // हमारा बनाया हुआ थीम (Step 7)
            OmniPlayTheme {
                // हमारा बनाया हुआ नेविगेशन (Step 20)
                AppNavigation()
            }
        }
    }
}
