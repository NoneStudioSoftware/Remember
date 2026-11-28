package com.nootfond.remember.feature.review

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nootfond.remember.data.ReviewQuestion
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.effect.content.MochiBlurText
import ui.feice.mochi.list.MochiListCard
import ui.feice.mochi.list.MochiListDefaults
import ui.feice.mochi.theme.MochiTheme
import kotlin.math.PI
import kotlin.math.sin

/** 晃动的幅度与周期数：幅度决定第一下摆多远，周期数决定晃几下。 */
private val ShakeAmplitude = 11.dp
private const val ShakeCycles = 3.2f

@Composable
internal fun QuestionCard(
    question: ReviewQuestion,
    picked: Int?,
    shakeX: Animatable<Float, *>,
    onPick: (Int) -> Unit,
) {
    MochiListCard(
        modifier = Modifier.fillMaxWidth(),
        animateHeight = false,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                // 位移在绘制阶段读，晃动期间不触发重组。
                .graphicsLayer {
                    translationX = shakeOffset(shakeX.value, ShakeAmplitude.toPx())
                },
        ) {
            Column(
                Modifier.fillMaxWidth().padding(MochiListDefaults.RowPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier.fillMaxWidth().padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    MochiBlurText(
                        text = question.word,
                        style = MochiTheme.textStyles.displayLarge,
                        contentAlignment = Alignment.Center,
                        // 长单词先缩字号，缩到 45% 还放不下才省略，绝不换行。
                        maxLines = 1,
                        minFontScale = 0.45f,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Column(
                    Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    question.options.forEachIndexed { index, option ->
                        OptionButton(
                            text = option,
                            state = optionState(index, question, picked),
                            onClick = { onPick(index) },
                        )
                    }
                }
            }
        }
    }
}

/**
 * 阻尼正弦：从幅度最大开始左右摆动，每个周期幅度按 (1 - p)² 收窄，结束时正好停在 0。
 * [progress] 是 0..1 的动画进度，振幅衰减和频率都由它推出来，所以是非线性的。
 */
private fun shakeOffset(progress: Float, amplitude: Float): Float {
    if (progress <= 0f || progress >= 1f) return 0f
    val decay = (1f - progress) * (1f - progress)
    return sin(progress * ShakeCycles * 2f * PI.toFloat()) * amplitude * decay
}

private enum class OptionState { Idle, Correct, Wrong, Muted }

private fun optionState(index: Int, question: ReviewQuestion, picked: Int?): OptionState {
    if (picked == null) return OptionState.Idle
    return when {
        index == question.answerIndex -> OptionState.Correct
        index == picked -> OptionState.Wrong
        else -> OptionState.Muted
    }
}

@Composable
private fun OptionButton(
    text: String,
    state: OptionState,
    onClick: () -> Unit,
) {
    MochiButton(
        onClick = onClick,
        style = if (state == OptionState.Correct) MochiButtonStyle.Filled else MochiButtonStyle.Tonal,
        minHeight = 54.dp,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (state == OptionState.Muted) 0.45f else 1f),
    ) {
        MochiBlurText(text = text, style = MochiTheme.textStyles.body)
    }
}
