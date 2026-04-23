package com.posecoach.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    onOpenCategories: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenFavorites: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "PoseCoach",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
        Text("AI pose recommendation and guided capture that works fully offline.")

        Button(onClick = onOpenCategories, modifier = Modifier.fillMaxWidth()) {
            Text("Browse Categories")
        }
        Button(onClick = onOpenFavorites, modifier = Modifier.fillMaxWidth()) {
            Text("Favorites")
        }
        Button(onClick = onOpenHistory, modifier = Modifier.fillMaxWidth()) {
            Text("Session History")
        }
    }
}
