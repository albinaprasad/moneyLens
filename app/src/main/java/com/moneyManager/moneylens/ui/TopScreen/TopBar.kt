package com.moneyManager.moneylens.ui.TopScreen

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun TopBar(
    onVoiceClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "Good Day,",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "John Doe",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        VoiceButton(onClick = onVoiceClick)
    }
}

@Composable
private fun VoiceButton(onClick: () -> Unit) {
    val rotation = rememberInfiniteTransition(label = "Voice ring").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(6500, easing = LinearEasing)),
        label = "Ring rotation"
    )
    val ring = remember {
        Brush.sweepGradient(
            listOf(
                Color(0xFF7955FF), Color(0xFFD641C7), Color(0xFFFF435B),
                Color(0xFFFFAF38), Color(0xFFFF627B), Color(0xFF7955FF)
            )
        )
    }
    val center = remember {
        Brush.linearGradient(listOf(Color(0xFF7954EC), Color(0xFF4727B6)))
    }
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            Modifier.matchParentSize()
                .graphicsLayer { rotationZ = rotation.value }
                .padding(2.dp)
        ) {
            val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            repeat(3) { index ->
                drawArc(ring, index * 120f, 107f, useCenter = false, style = stroke)
            }
        }
        Icon(
            imageVector = Icons.Rounded.Mic,
            contentDescription = "Add transaction by voice",
            tint = Color.White,
            modifier = Modifier
                .size(42.dp)
                .background(center, CircleShape)
                .padding(9.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun previewTopBar() {
    TopBar()
}
