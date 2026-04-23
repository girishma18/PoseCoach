package com.posecoach

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.posecoach.data.local.PoseCoachDatabase
import com.posecoach.data.repository.PoseRepositoryImpl
import com.posecoach.ui.navigation.PoseCoachNavGraph

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = PoseCoachDatabase.getInstance(applicationContext)
        val repository = PoseRepositoryImpl(applicationContext, db)

        setContent {
            AppTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    PoseCoachNavGraph(repository = repository)
                }
            }
        }
    }
}

@Composable
private fun AppTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val colorScheme = if (dark) {
        androidx.compose.material3.darkColorScheme(
            primary = Color(0xFFEFBF04),
            secondary = Color(0xFF79D4FF),
            background = Color(0xFF111827),
            surface = Color(0xFF1F2937)
        )
    } else {
        androidx.compose.material3.lightColorScheme(
            primary = Color(0xFFD97706),
            secondary = Color(0xFF0369A1),
            background = Color(0xFFF8FAFC),
            surface = Color(0xFFFFFFFF)
        )
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}
