package com.posecoach.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.posecoach.ui.components.ScoreBadge
import com.posecoach.ui.screens.viewmodel.CameraCoachViewModel
import com.posecoach.voice.VoiceGuidanceManager

@Composable
fun CameraCoachScreen(viewModel: CameraCoachViewModel) {
    val context = LocalContext.current
    val score by viewModel.score.collectAsState()
    val hints by viewModel.hints.collectAsState()
    val voiceEnabled by viewModel.voiceEnabled.collectAsState()
    val autoCaptureEnabled by viewModel.autoCaptureEnabled.collectAsState()

    val voiceManager = remember(context) { VoiceGuidanceManager(context) }

    LaunchedEffect(voiceEnabled) {
        voiceManager.setEnabled(voiceEnabled)
    }

    LaunchedEffect(hints, voiceEnabled) {
        if (voiceEnabled) {
            hints.firstOrNull()?.let { voiceManager.speak(it) }
        }
    }

    DisposableEffect(Unit) {
        onDispose { voiceManager.shutdown() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Camera Preview")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)
                .background(Color(0xFF0F172A))
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Pose overlay", color = Color.White)
            ScoreBadge(score = score)
        }

        Text("Hints: ${hints.joinToString().ifBlank { "Hold still and align your shoulders" }}")
        Text(if (score >= 85f) "Perfect pose" else "Adjust posture")

        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("Voice guidance")
            Switch(checked = voiceEnabled, onCheckedChange = viewModel::toggleVoice)
        }

        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("Auto capture")
            Switch(checked = autoCaptureEnabled, onCheckedChange = viewModel::toggleAutoCapture)
        }

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { viewModel.saveSession(success = score >= 85f, autoCaptured = false) }
        ) {
            Text("Capture Now")
        }
    }
}
