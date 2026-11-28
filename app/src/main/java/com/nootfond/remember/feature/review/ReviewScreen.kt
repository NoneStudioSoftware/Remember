package com.nootfond.remember.feature.review

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.nootfond.remember.data.LibraryContent
import com.nootfond.remember.data.WordRepository
import com.nootfond.remember.data.buildQuestion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ui.feice.mochi.basic.MochiEmptyState
import ui.feice.mochi.effect.content.MochiBlurCrossfade
import ui.feice.mochi.navigation.MochiTabScaffoldDefaults
import ui.feice.mochi.navigation.MochiTitleBar
import ui.feice.mochi.theme.MochiDefaults
import kotlin.random.Random

private const val FeedbackMillis = 1000L

/** 晃动总时长；幅度和周期数在 [QuestionCard] 里，跟着阻尼曲线走。 */
private const val ShakeMillis = 420

/**
 * 答题卡的最大宽度。手机上是窄屏，够不到这个值就占满；
 * 平板和横屏会被这一层收住，不会把选项拉成一整条。
 */
private val CardMaxWidth = 480.dp

@Composable
fun ReviewScreen(
    repository: WordRepository,
    content: LibraryContent?,
) {
    val words = content?.words.orEmpty()
    val learnedIds = remember(content) {
        content?.progress.orEmpty().filter { it.learned }.map { it.wordId }.toSet()
    }

    val random = remember { Random.Default }
    var session by rememberSaveable(stateSaver = ReviewSession.Saver) {
        mutableStateOf(ReviewSession(started = false, queue = emptyList(), question = null, picked = null))
    }
    var confettiKey by rememberSaveable { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val shake = remember { Animatable(0f) }
    val reducedMotion = rememberReducedMotion()

    fun advance(remaining: List<Long>) {
        var rest = remaining
        while (rest.isNotEmpty()) {
            val target = words.firstOrNull { it.id == rest.first() }
            if (target != null) {
                session = session.copy(
                    queue = rest,
                    question = buildQuestion(target, words, random),
                    picked = null,
                )
                return
            }
            // 词库里已经没有这个词了，跳过它继续找。
            rest = rest.drop(1)
        }
        session = session.copy(queue = emptyList(), question = null, picked = null)
    }

    LaunchedEffect(content) {
        if (session.started || content == null || words.isEmpty()) return@LaunchedEffect
        val pending = words.filter { it.id !in learnedIds }.map { it.id }.shuffled(random)
        session = session.copy(started = true, queue = pending)
        advance(pending)
    }

    // 判定后停留一下再换词；答错的词排到队尾，之后还会再出现。
    LaunchedEffect(session.picked, session.question?.wordId) {
        val answered = session.question ?: return@LaunchedEffect
        val picked = session.picked ?: return@LaunchedEffect
        val correct = picked == answered.answerIndex
        if (correct) confettiKey++ else shakeAnswer(shake, reducedMotion)
        delay(if (correct) ConfettiMillis.toLong() else FeedbackMillis)
        advance(session.queue.drop(1) + if (correct) emptyList() else listOf(answered.wordId))
    }

    val current = session.question
    val learned = words.count { it.id in learnedIds }
    val bottomInset = MochiTabScaffoldDefaults.contentBottomPadding()
    val density = LocalDensity.current
    var titleBarHeightPx by remember { mutableIntStateOf(0) }

    // 三层：标题栏在最下，礼花盖过标题栏，卡片再盖在礼花上。
    // 这样纸片能炸到屏幕四边，但只从卡片背后露出来，不会压住单词和选项。
    // 底色必须画在内容层上：玻璃标签栏取样的是这一层，透明区域会被判成深色。
    Box(Modifier.fillMaxSize().background(MochiDefaults.groupedBackground())) {
        Box(Modifier.onSizeChanged { titleBarHeightPx = it.height }) {
            MochiTitleBar(
                title = "背单词",
                subtitle = "已背 $learned / ${words.size}",
                // 这一页不滚动，内容不会到栏下面去，所以不要滚动边缘的渐隐和下沿细线。
                backgroundProgress = { 0f },
            )
        }

        ConfettiBurst(
            trigger = confettiKey,
            reducedMotion = reducedMotion,
            topInsetPx = titleBarHeightPx.toFloat(),
            bottomInsetPx = with(density) { bottomInset.toPx() },
        )

        Box(
            Modifier
                .fillMaxSize()
                .padding(top = with(density) { titleBarHeightPx.toDp() })
                .padding(horizontal = 20.dp)
                .padding(bottom = bottomInset),
            contentAlignment = Alignment.Center,
        ) {
            if (current == null) {
                if (session.started && words.isNotEmpty()) {
                    MochiEmptyState(
                        title = "这一组都背过了",
                        message = "词库里还没背过的词已经没有了。",
                    )
                }
                return@Box
            }

            // 整张卡片在一次模糊替换里换掉：旧的变糊退场，新的从糊里清晰起来。
            MochiBlurCrossfade(
                targetState = current,
                modifier = Modifier.widthIn(max = CardMaxWidth),
                contentAlignment = Alignment.Center,
            ) { shown ->
                QuestionCard(
                    question = shown,
                    picked = if (shown.wordId == current.wordId) session.picked else null,
                    shakeX = shake,
                    onPick = { index ->
                        if (session.picked != null) return@QuestionCard
                        session = session.copy(picked = index)
                        scope.launch {
                            repository.recordAnswer(shown.wordId, index == shown.answerIndex)
                        }
                    },
                )
            }
        }
    }
}

/** 答错时整体左右晃一下；系统关掉动画时不动。 */
private suspend fun shakeAnswer(shake: Animatable<Float, *>, reducedMotion: Boolean) {
    if (reducedMotion) return
    shake.snapTo(0f)
    shake.animateTo(1f, tween(ShakeMillis, easing = LinearEasing))
}

@Composable
private fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}
