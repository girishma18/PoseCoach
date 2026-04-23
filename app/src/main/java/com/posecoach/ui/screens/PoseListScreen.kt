package com.posecoach.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.posecoach.domain.model.PoseTemplate
import com.posecoach.ui.components.PoseCard
import kotlinx.coroutines.flow.StateFlow

@Composable
fun PoseListScreen(
    category: String,
    poses: StateFlow<List<PoseTemplate>>,
    favorites: StateFlow<Set<String>>,
    onToggleFavorite: (String) -> Unit,
    onPoseClick: (String) -> Unit
) {
    val poseItems = poses.collectAsState()
    val favoriteIds = favorites.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(poseItems.value, key = { it.id }) { pose ->
            PoseCard(
                pose = pose,
                isFavorite = pose.id in favoriteIds.value,
                onToggleFavorite = onToggleFavorite,
                onClick = onPoseClick
            )
        }
    }
}
