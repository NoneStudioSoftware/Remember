package com.nootfond.remember.feature.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.nootfond.remember.data.settings.AppAppearance
import com.nootfond.remember.data.settings.AppShade
import ui.feice.mochi.effect.content.mochiBlur

/**
 * 引导层：盖在主应用上面，结束时整层放大、模糊、淡出，露出下面已经准备好的应用。
 *
 * 主应用始终在下面组合，所以进出引导不会闪一下空白，也不会有换树造成的跳变。
 */
@Composable
fun OnboardingOverlay(
    done: Boolean,
    appearance: AppAppearance,
    shade: AppShade,
    glass: Boolean,
    onAppearance: (AppAppearance) -> Unit,
    onShade: (AppShade) -> Unit,
    onGlass: (Boolean) -> Unit,
    onFinish: () -> Unit,
) {
    var present by remember { mutableStateOf(!done) }
    val open = remember { Animatable(if (done) 0f else 1f) }

    LaunchedEffect(done) {
        if (!done) {
            present = true
            // 弹出带一点过冲再落定，像 iOS 弹出来的卡片
            open.animateTo(1f, spring(dampingRatio = 0.68f, stiffness = 230f))
        } else if (present) {
            open.animateTo(0f, spring(dampingRatio = 1f, stiffness = 240f))
            present = false
        }
    }

    if (!present) return

    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                val p = open.value
                val s = 0.92f + 0.08f * p
                scaleX = s
                scaleY = s
                alpha = p.coerceIn(0f, 1f)
            }
            .mochiBlur(continuous = true) { 20.dp * (1f - open.value) }
            // 引导盖着的时候，下面收不到触摸
            .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent() } },
    ) {
        OnboardingScreen(
            appearance = appearance,
            shade = shade,
            glass = glass,
            onAppearance = onAppearance,
            onShade = onShade,
            onGlass = onGlass,
            onFinish = onFinish,
        )
    }
}
