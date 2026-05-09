package com.posecoach.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.posecoach.viewmodel.PoseDetailViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PoseDetailScreen(
    vm: PoseDetailViewModel,
    onTryThisPose: (String) -> Unit,
    onBack: () -> Unit
) {
    val pose by vm.pose.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(pose?.name ?: "Pose Detail") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { inner ->

        if (pose == null) {
            Box(
                Modifier.fillMaxSize().padding(inner),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
            return@Scaffold
        }

        val p = pose!!

        Column(
            Modifier
                .fillMaxSize()
                .padding(inner)
                .verticalScroll(rememberScrollState())
        ) {
            // Hero image
            AsyncImage(
                model = p.imageUrl,
                contentDescription = p.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(320.dp)
            )

            Column(
                Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Name + complexity
                Text(p.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    "${p.complexity.replaceFirstChar { it.uppercase() }} · ${p.genderFocus.replace("_", " ")}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                // Steps
                if (p.steps.isNotEmpty()) {
                    SectionLabel("How to do it")
                    p.steps.forEachIndexed { i, step ->
                        Text("${i + 1}. $step", style = MaterialTheme.typography.bodyMedium)
                    }
                }

                // Micro tips
                if (p.microTips.isNotEmpty()) {
                    SectionLabel("Micro tips")
                    p.microTips.forEach { tip ->
                        Text("• $tip", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f))
                    }
                }

                // Common mistakes
                if (p.commonMistakes.isNotEmpty()) {
                    SectionLabel("Common mistakes to avoid")
                    p.commonMistakes.forEach { m ->
                        Text("✗ $m", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.8f))
                    }
                }

                // Camera guidance
                if (p.lightingTip != null || p.cameraDistance != null) {
                    SectionLabel("Camera guidance")
                    val guidance = listOfNotNull(
                        p.cameraDistance?.let { "Distance: ${it.replace("_", " ")}" },
                        p.cameraHeight?.let  { "Height: ${it.replace("_", " ")}" },
                        p.framing?.let       { "Framing: ${it.replace("_", " ")}" },
                        p.lightingTip
                    )
                    guidance.forEach { g ->
                        Text("📷 $g", style = MaterialTheme.typography.bodySmall)
                    }
                }

                // Tags
                if (p.allTags.isNotEmpty()) {
                    SectionLabel("Tags")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        p.allTags.distinct().forEach { tag ->
                            AssistChip(onClick = {}, label = { Text(tag.replace("_", " ")) })
                        }
                    }
                }

                // Attribution
                if (p.sourcePhotographer != null) {
                    Text(
                        "📸 Photo by ${p.sourcePhotographer} on Pexels",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                    )
                }

                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = { onTryThisPose(p.id) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Try This Pose")
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
}
