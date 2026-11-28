package com.nootfond.remember.feature.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nootfond.remember.data.ReviewQuestion
import com.nootfond.remember.data.settings.AppAppearance
import com.nootfond.remember.data.settings.AppShade
import com.nootfond.remember.feature.review.QuestionCard
import com.nootfond.remember.ui.components.GlassSwitchRow
import com.nootfond.remember.ui.components.StylePicker
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlinx.collections.immutable.persistentListOf
import ui.feice.mochi.basic.MochiBarIconButton
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonDefaults
import ui.feice.mochi.basic.MochiPageControl
import ui.feice.mochi.basic.MochiSegmentedControl
import ui.feice.mochi.basic.MochiSelectFrame
import ui.feice.mochi.basic.MochiSelectionCheck
import ui.feice.mochi.basic.Text
import ui.feice.mochi.effect.content.MochiBlurText
import ui.feice.mochi.effect.content.mochiBlur
import ui.feice.mochi.effect.content.MochiBlurText
import ui.feice.mochi.effect.content.mochiBlurReveal
import ui.feice.mochi.effect.overscroll.MochiScrollDefaults
import ui.feice.mochi.icons.MochiIonicon
import ui.feice.mochi.list.MochiListCard
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.navigation.MochiBackButton
import ui.feice.mochi.navigation.MochiTitleBarDefaults
import ui.feice.mochi.navigation.mochiScrollFadeMask
import ui.feice.mochi.theme.MochiDefaults
import ui.feice.mochi.theme.MochiTheme

private const val PageCount = 5
private const val StaggerMillis = 1200f
private val PageCorner = 32.dp

private val Shades = persistentListOf("跟随系统", "浅色", "深色")

private val SampleQuestion = ReviewQuestion(
    wordId = 0,
    word = "operate",
    meaning = "操作",
    options = listOf("显示", "操作", "包含"),
)

/**
 * 首次启动的引导：欢迎 → 怎么背 → 外观 → 词库 → 完成。
 *
 * 结构照示例应用：整页推入带模糊，页内元素依次浮起，顶栏可返回/跳过，底部指示器加一个按钮。
 */
@Composable
fun OnboardingScreen(
    appearance: AppAppearance,
    shade: AppShade,
    glass: Boolean,
    onAppearance: (AppAppearance) -> Unit,
    onShade: (AppShade) -> Unit,
    onGlass: (Boolean) -> Unit,
    onFinish: () -> Unit,
) {
    var step by remember { mutableIntStateOf(0) }
    val pager = remember { Animatable(0f) }
    val staggers = remember { List(PageCount) { Animatable(0f) } }

    LaunchedEffect(step) { pager.animateTo(step.toFloat(), spring(dampingRatio = 0.92f, stiffness = 210f)) }
    LaunchedEffect(step) {
        staggers[step].snapTo(0f)
        staggers[step].animateTo(1f, tween(StaggerMillis.toInt(), easing = LinearEasing))
    }
    BackHandler(enabled = step > 0) { step-- }

    Column(
        Modifier
            .fillMaxSize()
            .background(MochiDefaults.groupedBackground())
            .systemBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(MochiTitleBarDefaults.Height)
                .padding(horizontal = MochiButtonDefaults.BarHorizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.weight(1f)) {
                TopIcon(visible = step > 0) { MochiBackButton(onClick = { if (step > 0) step-- }) }
            }
            TopIcon(visible = step < PageCount - 1) {
                MochiBarIconButton(onClick = onFinish) {
                    MochiIonicon("close", size = 20.dp)
                }
            }
        }

        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val width = constraints.maxWidth.toFloat()
            val density = LocalDensity.current
            for (index in 0 until PageCount) {
                key(index) {
                    // 相邻页提前组合好，第一次翻过去时不用在起始帧现排版。
                    val present by remember { derivedStateOf { abs(index - pager.value) < 0.999f || abs(index - step) == 1 } }
                    if (present) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    // 新页从右边整页推进来；旧页往左挪一小段、放大一点、糊掉淡出。
                                    val d = index - pager.value
                                    if (d >= 0f) {
                                        translationX = d * width
                                    } else {
                                        translationX = d * width * 0.28f
                                        val s = 1f + d * 0.06f
                                        scaleX = s
                                        scaleY = s
                                        alpha = (1f + d).coerceIn(0f, 1f)
                                    }
                                }
                                .mochiBlur(continuous = true) {
                                    val d = index - pager.value
                                    if (d >= 0f) 12.dp * d else 10.dp * -d
                                }
                                .graphicsLayer {
                                    val d = index - pager.value
                                    val moving = abs(d) > 0.001f
                                    clip = moving
                                    if (moving) {
                                        shape = MochiRoundedRectangle(PageCorner * (abs(d) * 6f).coerceAtMost(1f))
                                    }
                                },
                        ) {
                            val t: () -> Float = { staggers[index].value }
                            when (index) {
                                0 -> WelcomePage(t)
                                1 -> LearnPage(t)
                                2 -> AppearancePage(t, appearance, shade, glass, onAppearance, onShade, onGlass)
                                3 -> BankPage(t)
                                else -> DonePage(t)
                            }
                        }
                    }
                }
            }
        }

        MochiPageControl(
            pageCount = PageCount,
            position = { pager.value },
            onPageSelect = { step = it },
        )
        Spacer(Modifier.height(12.dp))
        MochiButton(
            onClick = { if (step < PageCount - 1) step++ else onFinish() },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            minHeight = 54.dp,
        ) {
            MochiBlurText(
                if (step < PageCount - 1) "继续" else "开始背单词",
                style = MochiTheme.textStyles.bodyLarge,
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun TopIcon(visible: Boolean, content: @Composable () -> Unit) {
    val alpha = if (visible) 1f else 0f
    Box(
        Modifier
            .graphicsLayer {
                val s = 0.8f + 0.2f * alpha
                scaleX = s
                scaleY = s
            }
            .mochiBlurReveal({ alpha }, blur = 6.dp),
    ) {
        content()
    }
}

/** 页内元素按顺序依次升起：第 [i] 个比前一个晚 70ms，各自从下面糊着浮上来。 */
private fun Modifier.rise(t: () -> Float, i: Int): Modifier = mochiBlurReveal({
    val v = ((t() * StaggerMillis - i * 70f) / 480f).coerceIn(0f, 1f)
    1f - (1f - v) * (1f - v) * (1f - v)
}, blur = 10.dp, rise = 22.dp)

/** 卡片类元素弹出：同样按顺序，糊着浮上来，同时从 0.82 带回弹放大到 1。 */
private fun Modifier.pop(t: () -> Float, i: Int): Modifier = graphicsLayer {
    val ms = t() * StaggerMillis - i * 70f
    val k = if (ms <= 0f) 0f else 1f - exp(-ms / 120f) * cos(ms / 75f)
    val sc = 0.82f + 0.18f * k
    scaleX = sc
    scaleY = sc
}.mochiBlurReveal({
    val v = ((t() * StaggerMillis - i * 70f) / 360f).coerceIn(0f, 1f)
    1f - (1f - v) * (1f - v) * (1f - v)
}, blur = 10.dp, rise = 18.dp)

@Composable
private fun PageColumn(content: @Composable ColumnScope.() -> Unit) {
    val scroll = rememberScrollState()
    Column(
        Modifier
            .fillMaxSize()
            .mochiScrollFadeMask(scroll)
            .verticalScroll(scroll, flingBehavior = MochiScrollDefaults.flingBehavior())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content,
    )
}

/** 内容居中的页：内容不长也能上下拖出越界回弹。 */
@Composable
private fun CenteredPage(content: @Composable ColumnScope.() -> Unit) {
    val scroll = rememberScrollState()
    BoxWithConstraints(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(scroll, flingBehavior = MochiScrollDefaults.flingBehavior())
                .heightIn(min = maxHeight)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            content = content,
        )
    }
}

@Composable
private fun PageHeading(title: String, subtitle: String, t: () -> Float) {
    val textStyles = MochiTheme.textStyles
    Column(
        Modifier.fillMaxWidth().padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, style = textStyles.largeTitle.copy(textAlign = TextAlign.Center), modifier = Modifier.rise(t, 0))
        Spacer(Modifier.height(8.dp))
        MochiBlurText(
            subtitle,
            style = textStyles.bodyLarge.copy(textAlign = TextAlign.Center),
            color = MochiTheme.colorScheme.onSurfaceVariant,
            contentAlignment = Alignment.Center,
            modifier = Modifier.rise(t, 1),
        )
    }
}

@Composable
private fun WelcomePage(t: () -> Float) {
    CenteredPage {
        Box(Modifier.size(132.dp).pop(t, 0), contentAlignment = Alignment.Center) {
            MochiIonicon("book", size = 96.dp, tint = MochiTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(24.dp))
        Text("记住单词", style = MochiTheme.textStyles.largeTitle, modifier = Modifier.rise(t, 2))
        Spacer(Modifier.height(8.dp))
        Text(
            "一个英文单词，三个中文义项，选出对的那个。",
            style = MochiTheme.textStyles.bodyLarge.copy(textAlign = TextAlign.Center),
            color = MochiTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.rise(t, 3),
        )
    }
}

@Composable
private fun LearnPage(t: () -> Float) {
    PageColumn {
        PageHeading(
            title = "答对才算背到",
            subtitle = "选错的词会排到队尾，之后还会再出现。",
            t = t,
        )
        Box(Modifier.fillMaxWidth().pop(t, 2)) {
            QuestionCard(
                question = SampleQuestion,
                picked = SampleQuestion.answerIndex,
                shakeX = remember { Animatable(0f) },
                onPick = {},
            )
        }
    }
}

@Composable
private fun AppearancePage(
    t: () -> Float,
    appearance: AppAppearance,
    shade: AppShade,
    glass: Boolean,
    onAppearance: (AppAppearance) -> Unit,
    onShade: (AppShade) -> Unit,
    onGlass: (Boolean) -> Unit,
) {
    PageColumn {
        PageHeading(
            title = "挑一套外观",
            subtitle = "风格、明暗和玻璃都在这一页，之后还能在设置里改。",
            t = t,
        )
        Box(Modifier.fillMaxWidth().rise(t, 2)) {
            StylePicker(selected = appearance, onSelect = onAppearance)
        }
        Spacer(Modifier.height(20.dp))
        Box(Modifier.fillMaxWidth().rise(t, 3)) {
            MochiSegmentedControl(
                selectedIndex = shade.ordinal,
                onSelect = { onShade(AppShade.entries[it]) },
                items = Shades,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(12.dp))
        // 警示框由组件内部负责，这里只要把它摆进一张卡片。
        Box(Modifier.fillMaxWidth().rise(t, 4)) {
            MochiListCard {
                GlassSwitchRow(glass = glass, onGlass = onGlass)
            }
        }
    }
}

@Composable
private fun BankPage(t: () -> Float) {
    PageColumn {
        PageHeading(
            title = "选一套词库",
            subtitle = "先从这套开始，之后可以在设置里换。",
            t = t,
        )
        Box(Modifier.fillMaxWidth().pop(t, 2)) {
            MochiSelectFrame(selected = true, onClick = {}, cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("必备 600", style = MochiTheme.textStyles.titleLarge)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "600 个常用词，涵盖四六级核心义项。",
                        style = MochiTheme.textStyles.bodyMedium,
                        color = MochiTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    MochiSelectionCheck(true)
                }
            }
        }
    }
}

@Composable
private fun DonePage(t: () -> Float) {
    CenteredPage {
        Box(Modifier.size(120.dp).pop(t, 0), contentAlignment = Alignment.Center) {
            MochiIonicon("checkmark-circle", size = 88.dp, tint = MochiTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(24.dp))
        Text("准备好了", style = MochiTheme.textStyles.largeTitle, modifier = Modifier.rise(t, 2))
        Spacer(Modifier.height(8.dp))
        Text(
            "点下面的按钮开始，答错的词会再回来。",
            style = MochiTheme.textStyles.bodyLarge.copy(textAlign = TextAlign.Center),
            color = MochiTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.rise(t, 3),
        )
    }
}
