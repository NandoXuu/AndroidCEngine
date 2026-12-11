package com.cengine.ide

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.Modifier
import com.cengine.ide.launcher.LaunchGate
import com.cengine.ide.ui.EngineScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    EngineScreen(
                        root = filesDir,
                        onOpenHomeSettings = { startActivity(LaunchGate.homeSettingsIntent()) },
                    )
                }
            }
        }
    }
}
