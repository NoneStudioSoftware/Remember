package com.nootfond.remember.feature.overview

import androidx.compose.runtime.Composable
import com.nootfond.remember.data.entity.WordEntity
import com.nootfond.remember.data.entity.WordProgressEntity
import com.nootfond.remember.ui.components.CompactTitlePage
import com.nootfond.remember.ui.components.section
import ui.feice.mochi.effect.content.MochiCounterText
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.MochiListSection

@Composable
fun OverviewScreen(
    words: List<WordEntity>,
    progress: List<WordProgressEntity>,
) {
    val learned = progress.count { it.learned }
    val attempts = progress.sumOf { it.attemptCount }
    val correct = progress.sumOf { it.correctCount }

    CompactTitlePage(title = "概览") {
        section("overview.stats") {
            MochiListSection(header = "背单词") {
                MochiListRow("已背单词", trailing = { MochiCounterText(learned.toLong()) })
                MochiListRow("词库总数", trailing = { MochiCounterText(words.size.toLong()) })
                MochiListRow("作答次数", trailing = { MochiCounterText(attempts.toLong()) })
                MochiListRow("答对次数", trailing = { MochiCounterText(correct.toLong()) })
            }
        }
    }
}
