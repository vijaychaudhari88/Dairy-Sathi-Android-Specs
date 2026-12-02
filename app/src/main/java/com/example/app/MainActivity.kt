package com.example.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.app.ui.screens.HomeScreen
import com.example.app.ui.theme.BarnThemeMode
import com.example.app.ui.theme.DairySathiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var themeMode by rememberSaveable { mutableStateOf(BarnThemeMode.SUNLIGHT_FLAT) }
            DairySathiTheme(mode = themeMode) {
                HomeScreen(
                    themeMode = themeMode,
                    onToggleTheme = {
                        themeMode = if (themeMode == BarnThemeMode.SUNLIGHT_FLAT) {
                            BarnThemeMode.NIGHT_VISION_4AM
                        } else {
                            BarnThemeMode.SUNLIGHT_FLAT
                        }
                    },
                )
            }
        }
    }
}
