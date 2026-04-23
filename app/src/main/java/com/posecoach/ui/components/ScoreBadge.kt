package com.posecoach.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ScoreBadge(score: Float) {
    val tone = when {
        score >= 85f -> Color(0xFF16A34A)
        score >= 65f -> Color(0xFFD97706)
        else -> Color(0xFFDC2626)
    }

    Column(
        modifier = Modifier
            .background(tone.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(text = "Live Score", fontSize = 12.sp, color = Color(0xFF334155))
        Text(text = score.toInt().toString(), fontSize = 26.sp, color = tone, fontWeight = FontWeight.Bold)
    }
}
