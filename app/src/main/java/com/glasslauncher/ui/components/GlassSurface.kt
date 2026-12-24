package com.glasslauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.glasslauncher.data.model.GlassSettings
import com.glasslauncher.data.model.GlassStyle
import com.glasslauncher.data.repository.TiltOffset

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    isLightBackdrop: Boolean = false,
    alpha: Float = 0.28f,
    elevation: Dp = 10.dp,
    borderWidth: Dp = 1.dp,
    glassSettings: GlassSettings? = null,
    accentColor: Color = Color(0xFF8EC5FF),
    amoledDark: Boolean = false,
    highContrast: Boolean = false,
    tiltOffset: TiltOffset = TiltOffset(),
    content: @Composable BoxScope.() -> Unit
) {
    val style = glassSettings?.style ?: GlassStyle.FROSTED
    val effectiveAlpha = if (highContrast) (alpha + 0.36f).coerceAtMost(0.9f) else alpha
    val effectiveBorder = if (highContrast) 1.5.dp else (glassSettings?.borderWidthDp?.dp ?: borderWidth)
    val effectiveElevation = glassSettings?.shadowDp?.dp ?: elevation

    val baseFill = when {
        amoledDark && style == GlassStyle.DARK -> Brush.verticalGradient(
            listOf(Color.Black.copy(alpha = 0.9f), Color.Black.copy(alpha = 0.95f))
        )
        style == GlassStyle.CLEAR -> Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = (effectiveAlpha * 0.45f).coerceAtMost(0.28f)),
                Color.White.copy(alpha = (effectiveAlpha * 0.18f).coerceAtMost(0.14f))
            )
        )
        style == GlassStyle.TINTED -> Brush.verticalGradient(
            listOf(
                accentColor.copy(alpha = (effectiveAlpha + 0.08f).coerceAtMost(0.65f)),
                Color(0xFF0E141E).copy(alpha = (effectiveAlpha + 0.08f).coerceAtMost(0.68f))
            )
        )
        style == GlassStyle.DARK -> Brush.verticalGradient(
            listOf(
                Color(0xFF10151E).copy(alpha = (effectiveAlpha + 0.38f).coerceAtMost(0.88f)),
                Color(0xFF070A0F).copy(alpha = (effectiveAlpha + 0.42f).coerceAtMost(0.92f))
            )
        )
        isLightBackdrop -> Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = (effectiveAlpha + 0.16f).coerceAtMost(0.78f)),
                Color(0xFFEAF0F8).copy(alpha = effectiveAlpha.coerceAtLeast(0.14f))
            )
        )
        else -> Brush.verticalGradient(
            listOf(
                Color(0xFF202A3A).copy(alpha = (effectiveAlpha + 0.16f).coerceAtMost(0.76f)),
                Color(0xFF0E141E).copy(alpha = (effectiveAlpha + 0.08f).coerceAtMost(0.70f))
            )
        )
    }

    val shiftX = if (glassSettings?.livingGlassTilt != false) tiltOffset.x * 260f else 0f
    val shiftY = if (glassSettings?.livingGlassTilt != false) tiltOffset.y * 260f else 0f

    val edgeBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = if (highContrast) 0.9f else if (isLightBackdrop) 0.72f else 0.44f),
            Color.White.copy(alpha = if (highContrast) 0.4f else 0.08f),
            accentColor.copy(alpha = if (style == GlassStyle.TINTED) 0.42f else 0.16f)
        ),
        start = Offset(shiftX, shiftY),
        end = Offset(500f - shiftX, 500f - shiftY)
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = effectiveElevation,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.32f),
                spotColor = Color.Black.copy(alpha = 0.26f)
            )
            .clip(shape)
            .background(baseFill)
            .border(width = effectiveBorder, brush = edgeBrush, shape = shape),
        content = content
    )
}
