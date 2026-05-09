package com.posecoach.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.posecoach.domain.model.Pose
import com.posecoach.viewmodel.IngestState
import com.posecoach.viewmodel.PoseViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PoseLibraryScreen(
    vm: PoseViewModel,
    onPoseClick: (String) -> Unit,
    onBack: () -> Unit
) {
    val trending by vm.trending.collectAsState()
    val latest   by vm.latest.collectAsState()
    val ingestState by vm.ingestState.collectAsState()
    val ingestProgress by vm.ingestProgress.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pose Library") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { inner ->
        Column(Modifier.fillMaxSize().padding(inner)) {

            // ── Ingest progress banner ────────────────────────────────────
            AnimatedVisibility(visible = ingestState == IngestState.RUNNING) {
                IngestProgressBanner(ingestProgress)
            }

            if (trending.isEmpty() && latest.isEmpty() && ingestState == IngestState.RUNNING) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                return@Scaffold
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                // ── Library count ─────────────────────────────────────────
                if (trending.isNotEmpty()) {
                    item {
                        Text(
                            text = "${trending.size} poses in library",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                }

                // ── Trending section ──────────────────────────────────────
                if (trending.isNotEmpty()) {
                    item {
                        SectionHeader(title = "Trending 🔥", subtitle = "Most-viewed poses right now")
                    }
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(trending.take(20), key = { it.id }) { pose ->
                                TrendingCard(pose = pose, onClick = { onPoseClick(pose.id) })
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }

                // ── Latest section ────────────────────────────────────────
                if (latest.isNotEmpty()) {
                    item {
                        SectionHeader(title = "New Arrivals", subtitle = "Recently added poses")
                    }
                    items(latest, key = { "l_${it.id}" }) { pose ->
                        LatestRow(pose = pose, onClick = { onPoseClick(pose.id) })
                    }
                }

                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

// ---- Ingest progress banner ----

@Composable
private fun IngestProgressBanner(progress: Pair<Int, Int>) {
    val (done, total) = progress
    val fraction = if (total > 0) done.toFloat() / total.toFloat() else 0f
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Downloading pose library…",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (total > 0) {
                    Text(
                        text = "$done / $total categories",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            if (total > 0) {
                LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth())
            } else {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

// ---- Section header ----

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )
    }
}

// ---- Trending horizontal card ----

@Composable
private fun TrendingCard(pose: Pose, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(bottom = 8.dp)) {
            AsyncImage(
                model = poseImageModel(pose),
                contentDescription = pose.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .height(200.dp)
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f)
            )
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                Text(
                    text = pose.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = pose.complexity.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// ---- Latest list row ----

@Composable
private fun LatestRow(pose: Pose, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = poseImageModel(pose),
                contentDescription = pose.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .height(72.dp)
                    .aspectRatio(3f / 4f)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(pose.name, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                Text(
                    pose.outfit.take(2).joinToString(" · ") { it.replace("_", " ") },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}

/**
 * Returns the best image model for Coil:
 *  - A local [File] if the image has been downloaded to device storage.
 *  - The remote URL otherwise (Coil will disk-cache it automatically).
 */
private fun poseImageModel(pose: Pose): Any =
    if (!pose.localImagePath.isNullOrBlank()) File(pose.localImagePath) else pose.imageUrl

