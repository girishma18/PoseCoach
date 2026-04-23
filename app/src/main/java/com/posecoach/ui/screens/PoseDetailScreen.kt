package com.posecoach.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.posecoach.domain.model.PoseTemplate
import kotlinx.coroutines.flow.StateFlow

@Composable
fun PoseDetailScreen(
    pose: StateFlow<PoseTemplate?>,
    onStartCamera: () -> Unit
) {
    val item: State<PoseTemplate?> = pose.collectAsState()
    val poseData = item.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(text = poseData?.name ?: "Pose", fontWeight = FontWeight.Bold)
        Text(text = "Difficulty: ${poseData?.difficulty ?: "-"}")
        Text(text = "Tags: ${poseData?.tags?.joinToString() ?: "-"}")
        Text(text = "Tips: ${poseData?.hintRules?.take(2)?.joinToString { it.message } ?: "Stay relaxed"}")

        Button(
            onClick = onStartCamera,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Start Camera")
        }
    }
}
