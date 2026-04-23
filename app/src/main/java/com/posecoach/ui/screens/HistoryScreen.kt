package com.posecoach.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.posecoach.domain.model.PoseSession
import kotlinx.coroutines.flow.StateFlow

@Composable
fun HistoryScreen(sessions: StateFlow<List<PoseSession>>) {
    val list = sessions.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(list.value, key = { it.sessionId }) { session ->
            Card {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Pose ID: ${session.poseId}")
                    Text("Best Score: ${session.bestScore.toInt()}")
                    Text(if (session.success) "Success" else "In progress")
                }
            }
        }
    }
}
