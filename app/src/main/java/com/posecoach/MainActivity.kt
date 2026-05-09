package com.posecoach

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.posecoach.ui.navigation.PoseCoachNavGraph
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    PoseCoachNavGraph()
                }
            }
        }
    }
}

@Composable
private fun AppTheme(content: @Composable () -> Unit) {
    val colorScheme = if (isSystemInDarkTheme()) {
        darkColorScheme(
            primary = Color(0xFFEFBF04),
            secondary = Color(0xFF79D4FF),
            background = Color(0xFF111827),
            surface = Color(0xFF1F2937)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFFD97706),
            secondary = Color(0xFF0369A1),
            background = Color(0xFFF8FAFC),
            surface = Color(0xFFFFFFFF)
        )
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}
