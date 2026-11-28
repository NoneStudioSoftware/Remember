package com.nootfond.remember.feature.review

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import ui.feice.mochi.theme.MochiTheme
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** 从炸开到全部落出屏幕的总时长；换下一个词也等这么久。 */
internal const val ConfettiMillis = 1450

private const val PieceCount = 96

private class ConfettiPiece(
    val velocityX: Float,
    val velocityY: Float,
    val length: Float,
    val width: Float,
    val spin: Float,
    val colorIndex: Int,
)

/**
 * 答对时从卡片背后炸开的礼花，铺满整屏。
 *
 * 每片只给一个初速度，位置由重力积分算出来，所以向上的那批会先冲到屏幕顶部再落下来。
 * 不主动淡出：落出屏幕就不画了。
 */
@Composable
internal fun BoxScope.ConfettiBurst(
    trigger: Int,
    reducedMotion: Boolean,
    topInsetPx: Float,
    bottomInsetPx: Float,
) {
    if (reducedMotion || trigger == 0) return
    val progress = remember { Animatable(0f) }
    val scheme = MochiTheme.colorScheme
    val palette = remember(scheme) {
        listOf(scheme.primary, scheme.secondary, scheme.tertiary, scheme.error, scheme.inversePrimary)
    }
    // 用触发次数当种子，同一次礼花重绘时纸片不会乱跳。
    val pieces = remember(trigger) {
        val random = Random(trigger)
        List(PieceCount) { index ->
            // 角度均匀铺满一圈，保证上方也有一批纸片冲上去。
            val angle = (index.toFloat() / PieceCount) * 360f + (random.nextFloat() - 0.5f) * 9f
            val rad = Math.toRadians(angle.toDouble())
            // 单位是屏幕高度每秒，与下方 Canvas 的重力同一量纲。
            val speed = 1.0f + random.nextFloat() * 0.7f
            ConfettiPiece(
                velocityX = cos(rad).toFloat() * speed,
                velocityY = sin(rad).toFloat() * speed,
                length = 12f + random.nextFloat() * 14f,
                width = 5f + random.nextFloat() * 5f,
                spin = -720f + random.nextFloat() * 1440f,
                colorIndex = index % palette.size,
            )
        }
    }

    LaunchedEffect(trigger) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(ConfettiMillis, easing = LinearEasing))
    }

    val pxScale = LocalDensity.current.density
    Canvas(
        Modifier
            .matchParentSize()
            // 纯装饰层，读屏不该念到它。
            .clearAndSetSemantics {},
    ) {
        // 放完就不再画：此时纸片都该落出屏幕了，避免留在原地。
        if (progress.value >= 1f) return@Canvas
        // 起点是卡片中心：标题栏以下、标签栏以上那一段的中间。
        val originX = size.width / 2f
        val originY = topInsetPx + (size.height - topInsetPx - bottomInsetPx) / 2f
        // 重力和初速度都按屏幕高度给，保证最慢的一片也在动画结束前落出屏幕。
        val gravity = size.height * 3.2f
        val totalSeconds = ConfettiMillis / 1000f

        pieces.forEach { piece ->
            val t = progress.value * totalSeconds
            val x = originX + piece.velocityX * size.height * t
            val y = originY + piece.velocityY * size.height * t + 0.5f * gravity * t * t
            if (y > size.height + 80f) return@forEach
            val w = piece.width * pxScale
            val h = piece.length * pxScale
            rotate(piece.spin * progress.value, pivot = Offset(x, y)) {
                drawRect(
                    color = palette[piece.colorIndex],
                    topLeft = Offset(x - w / 2f, y - h / 2f),
                    size = Size(w, h),
                )
            }
        }
    }
}
