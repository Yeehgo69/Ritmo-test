package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Material 3 Expressive organic morphing companion that reacts to streak, level, and taps.
 */
@Composable
fun RitmoCompanion(
    streak: Int,
    level: Int,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier,
    onTap: () -> Unit = {}
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary

    var bounceTarget by remember { mutableFloatStateOf(1f) }
    val bounce by animateFloatAsState(
        bounceTarget,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessMedium),
        label = "companionBounce"
    )
    LaunchedEffect(bounceTarget) {
        if (bounceTarget != 1f) {
            delay(180)
            bounceTarget = 1f
        }
    }

    val phase by rememberInfiniteTransition(label = "companionPhase").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )

    val blobColorTop = when {
        streak >= 30 -> Color(0xFFFFD166)
        streak >= 7 -> primary
        streak >= 1 -> tertiary
        else -> MaterialTheme.colorScheme.outline
    }
    val blobColorBottom = when {
        streak >= 30 -> secondary
        streak >= 7 -> tertiary
        else -> primary.copy(alpha = 0.72f)
    }

    Canvas(
        modifier = modifier
            .size(size)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                bounceTarget = 1.2f
                onTap()
            }
            .semantics {
                contentDescription = "Compañero geométrico de Ritmo, nivel $level, racha de $streak días"
            }
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f + sin(phase * 2f * PI.toFloat()) * h * 0.04f
        val baseR = minOf(w, h) * 0.36f * bounce
        val lobes = if (streak >= 14) 8 else if (streak >= 3) 6 else 5
        val wobbleAmp = baseR * (if (streak >= 1) 0.14f else 0.07f)

        val path = Path()
        val steps = 72
        for (i in 0..steps) {
            val theta = (i.toFloat() / steps.toFloat()) * (2f * PI.toFloat())
            val r = baseR + sin(theta * lobes + phase * 2f * PI.toFloat()) * wobbleAmp
            val x = cx + cos(theta) * r
            val y = cy + sin(theta) * r
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()

        drawPath(
            path = path,
            brush = Brush.linearGradient(
                listOf(blobColorTop, blobColorBottom),
                start = Offset(cx - baseR, cy - baseR),
                end = Offset(cx + baseR, cy + baseR)
            )
        )

        // Subtle crown for high levels
        if (level >= 3) {
            val crownPath = Path().apply {
                moveTo(cx - baseR * 0.38f, cy - baseR * 0.72f)
                lineTo(cx - baseR * 0.25f, cy - baseR * 1.05f)
                lineTo(cx, cy - baseR * 0.85f)
                lineTo(cx + baseR * 0.25f, cy - baseR * 1.05f)
                lineTo(cx + baseR * 0.38f, cy - baseR * 0.72f)
                close()
            }
            drawPath(crownPath, Color(0xFFFFD166))
        }

        // Friendly blinking eyes
        val blink = phase in 0.92f..0.97f
        val eyeY = cy - baseR * 0.1f
        val eyeDx = baseR * 0.26f
        if (blink) {
            drawLine(Color(0xFF0E1118), Offset(cx - eyeDx - 5f, eyeY), Offset(cx - eyeDx + 5f, eyeY), 3f, StrokeCap.Round)
            drawLine(Color(0xFF0E1118), Offset(cx + eyeDx - 5f, eyeY), Offset(cx + eyeDx + 5f, eyeY), 3f, StrokeCap.Round)
        } else {
            drawCircle(Color(0xFF0E1118), radius = baseR * 0.1f, center = Offset(cx - eyeDx, eyeY))
            drawCircle(Color(0xFF0E1118), radius = baseR * 0.1f, center = Offset(cx + eyeDx, eyeY))
            drawCircle(Color.White.copy(alpha = 0.85f), radius = baseR * 0.036f, center = Offset(cx - eyeDx - 1.5f, eyeY - 1.5f))
            drawCircle(Color.White.copy(alpha = 0.85f), radius = baseR * 0.036f, center = Offset(cx + eyeDx - 1.5f, eyeY - 1.5f))
        }

        // Gentle smile based on streak
        if (streak > 0) {
            val smile = Path().apply {
                moveTo(cx - baseR * 0.22f, cy + baseR * 0.18f)
                quadraticTo(cx, cy + baseR * 0.36f, cx + baseR * 0.22f, cy + baseR * 0.18f)
            }
            drawPath(smile, Color(0xFF0E1118), style = Stroke(width = 3.2f, cap = StrokeCap.Round))
        } else {
            drawLine(
                Color(0xFF0E1118),
                Offset(cx - baseR * 0.16f, cy + baseR * 0.22f),
                Offset(cx + baseR * 0.16f, cy + baseR * 0.22f),
                3f,
                StrokeCap.Round
            )
        }
    }
}
