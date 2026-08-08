package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AndyPrimary
import com.example.ui.theme.StatusOnTrack
import kotlin.random.Random

private data class ConfettiParticle(
    val x: Float,
    val y: Float,
    val size: Float,
    val color: Color,
    val vx: Float,
    val vy: Float
)

@Composable
fun ConfettiExplosion(
    isVisible: Boolean,
    onFinished: () -> Unit = {}
) {
    if (!isVisible) return

    val animProgress = remember { Animatable(0f) }

    LaunchedEffect(isVisible) {
        animProgress.snapTo(0f)
        animProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000, easing = LinearOutSlowInEasing)
        )
        onFinished()
    }

    val particles = remember {
        List(40) {
            ConfettiParticle(
                x = 0.5f,
                y = 0.5f,
                size = Random.nextFloat() * 12f + 6f,
                color = listOf(AndyPrimary, StatusOnTrack, Color.White, Color(0xFFFFD700)).random(),
                vx = (Random.nextFloat() - 0.5f) * 1.5f,
                vy = (Random.nextFloat() - 0.8f) * 1.5f
            )
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val t = animProgress.value
        val canvasWidth = size.width
        val canvasHeight = size.height

        particles.forEach { p ->
            val curX = (p.x + p.vx * t) * canvasWidth
            val curY = (p.y + p.vy * t + 0.3f * t * t) * canvasHeight
            val alpha = (1f - t).coerceIn(0f, 1f)

            drawCircle(
                color = p.color.copy(alpha = alpha),
                radius = p.size,
                center = Offset(curX, curY)
            )
        }
    }
}
