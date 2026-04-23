package com.posecoach.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.posecoach.domain.model.PoseTemplate

@Composable
fun PoseCard(
    pose: PoseTemplate,
    isFavorite: Boolean,
    onToggleFavorite: (String) -> Unit,
    onClick: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(pose.id) }
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = pose.name, fontWeight = FontWeight.SemiBold)
                Text(text = "${pose.category} - ${pose.difficulty}")
            }
            TextButton(onClick = { onToggleFavorite(pose.id) }) {
                Text(if (isFavorite) "Unfavorite" else "Favorite")
            }
        }
    }
}
