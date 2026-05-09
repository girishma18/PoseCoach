package com.posecoach.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.posecoach.domain.model.Pose
import kotlinx.coroutines.flow.StateFlow

@Composable
fun FavoritesScreen(
    poses: StateFlow<List<Pose>>,
    onPoseClick: (String) -> Unit
) {
    val favoritePoses = poses.collectAsState()

    if (favoritePoses.value.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "No favorites yet.\nTap a pose to save it.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(favoritePoses.value, key = { it.id }) { pose ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier.padding(14.dp)
                ) {
                    Text(text = pose.name, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = listOfNotNull(pose.complexity, pose.occasion).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

