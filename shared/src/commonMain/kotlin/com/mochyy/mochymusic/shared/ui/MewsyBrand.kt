package com.mochyy.mochymusic.shared.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/** Mewsy's vector mark traces the supplied artwork; Mochy Music attribution is retained. */
val MewsyMark: ImageVector by lazy {
    // Traced from the user-provided reference. Source: desktop/assets/mewsy-mark.svg.
    ImageVector.Builder("Mewsy", 48.dp, 48.dp, 128f, 128f).apply {
        path(fill = Brush.linearGradient(listOf(Color(0xFF211247), Color(0xFF160D32)), Offset.Zero, Offset(128f, 128f))) {
            moveTo(36f, 4f)
            lineTo(92f, 4f)
            curveTo(110f, 4f, 124f, 18f, 124f, 36f)
            lineTo(124f, 92f)
            curveTo(124f, 110f, 110f, 124f, 92f, 124f)
            lineTo(36f, 124f)
            curveTo(18f, 124f, 4f, 110f, 4f, 92f)
            lineTo(4f, 36f)
            curveTo(4f, 18f, 18f, 4f, 36f, 4f)
            close()
        }
        path(fill = SolidColor(Color(0xFFFCFAFD))) {
            moveTo(36f, 80f)
            lineTo(36f, 46f)
            curveTo(36f, 35f, 36f, 27f, 39f, 26f)
            curveTo(42f, 24f, 52f, 35f, 59f, 41f)
            curveTo(63f, 40f, 68f, 40f, 72f, 41f)
            curveTo(79f, 34f, 87f, 25f, 90f, 26f)
            curveTo(94f, 26f, 95f, 35f, 95f, 43f)
            lineTo(95f, 83f)
            curveTo(95f, 91f, 91f, 96f, 84f, 98f)
            curveTo(76f, 101f, 69f, 99f, 68f, 93f)
            curveTo(65f, 86f, 70f, 79f, 77f, 76f)
            curveTo(82f, 73f, 87f, 73f, 89f, 74f)
            lineTo(89f, 54f)
            curveTo(89f, 49f, 87f, 49f, 83f, 51f)
            lineTo(69f, 60f)
            curveTo(66f, 62f, 64f, 62f, 61f, 60f)
            lineTo(48f, 51f)
            curveTo(44f, 49f, 44f, 50f, 44f, 55f)
            lineTo(44f, 88f)
            curveTo(44f, 96f, 39f, 103f, 30f, 104f)
            curveTo(22f, 105f, 17f, 100f, 18f, 94f)
            curveTo(19f, 86f, 27f, 79f, 36f, 80f)
            close()
        }
        path(fill = null, stroke = SolidColor(Color(0xFFA448F5)), strokeLineWidth = 3.3f, strokeLineCap = StrokeCap.Round) {
            moveTo(19f, 51f)
            curveTo(23f, 51.5f, 26f, 53f, 29f, 55f)
            moveTo(18f, 60f)
            curveTo(22f, 59f, 26f, 60f, 28f, 61f)
            moveTo(19f, 69f)
            curveTo(23f, 67f, 26f, 66.5f, 29f, 67f)
            moveTo(101f, 55f)
            curveTo(104f, 52.5f, 108f, 51f, 111f, 51f)
            moveTo(102f, 61f)
            curveTo(106f, 59.5f, 109f, 59.5f, 113f, 60f)
            moveTo(102f, 67f)
            curveTo(106f, 66.5f, 109f, 67.5f, 112f, 69f)
        }
    }.build()
}

@Composable
internal fun MewsyBrand(onHome: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val pressed by interaction.collectIsPressedAsState()
    val tilt by animateFloatAsState(if (hovered) -3f else 0f, spring(dampingRatio = 0.45f, stiffness = 300f))
    val scale by animateFloatAsState(if (pressed) 0.92f else if (hovered) 1.06f else 1f, spring(dampingRatio = 0.6f))
    val background by animateColorAsState(if (hovered) CardHoverBg else Color.Transparent)
    Row(Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(14.dp)).background(background)
        .hoverable(interaction).pointerHoverIcon(PointerIcon.Hand)
        .clickable(interaction, indication = null, onClickLabel = "Mewsy home", onClick = onHome)
        .padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(MewsyMark, contentDescription = null, tint = Color.Unspecified,
            modifier = Modifier.size(44.dp).graphicsLayer { rotationZ = tilt; scaleX = scale; scaleY = scale })
        Column {
            Text("Mewsy", fontSize = 28.sp, lineHeight = 31.sp, fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.05).em, color = TextPrimary)
            Text("made for your ears", fontSize = 10.sp, color = TextMuted, letterSpacing = 0.01.em)
        }
    }
}
