package com.mochyy.mochymusic.shared.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

@Composable
internal fun PlayerRecord(url: String?, playing: Boolean, modifier: Modifier = Modifier) {
    val rotation = remember { Animatable(0f) }
    LaunchedEffect(playing) {
        // Cancellation freezes the record at its current angle; resume continues from there.
        if (playing) while (true) {
            rotation.animateTo(rotation.value + 360f, tween(18_000, easing = LinearEasing))
            rotation.snapTo(rotation.value % 360f)
        }
    }
    Box(modifier.size(62.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(60.dp).graphicsLayer { rotationZ = rotation.value }, contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(60.dp)) {
                drawCircle(Brush.linearGradient(listOf(Color(0xFF454545), Color(0xFF141414), Color(0xFF373737))))
                for (ring in 0..4) drawCircle(Color.White.copy(alpha = 0.10f), radius = size.minDimension * (0.31f + ring * 0.04f), style = Stroke(0.7f))
            }
            ArtworkBox(url, 32.dp, 16.dp)
            Canvas(Modifier.size(4.dp)) { drawCircle(Color(0xFF101010)) }
        }
    }
}
