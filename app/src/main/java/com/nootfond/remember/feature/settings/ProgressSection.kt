package com.nootfond.remember.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.collections.immutable.persistentListOf
import ui.feice.mochi.basic.MochiDialog
import ui.feice.mochi.basic.MochiDialogAction
import ui.feice.mochi.basic.MochiDialogActionRole
import ui.feice.mochi.icons.MochiIonicon
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.MochiListSection

private enum class ProgressAction { ResetLearned, ClearAll }

@Composable
fun ProgressSection(
    onResetLearned: () -> Unit,
    onClearAll: () -> Unit,
) {
    var pending by remember { mutableStateOf<ProgressAction?>(null) }
    // 退出动画期间还要有内容可画，所以记住最后一次动作。
    var shown by remember { mutableStateOf(ProgressAction.ResetLearned) }
    LaunchedEffect(pending) { pending?.let { shown = it } }

    MochiListSection(
        header = "学习进度",
        footer = "重新开始只会把词标成没背过；清空还会连同作答次数一起抹掉。",
    ) {
        MochiListRow(
            title = "重新开始背",
            subtitle = "保留作答次数",
            onClick = { pending = ProgressAction.ResetLearned },
        )
        MochiListRow(
            title = "清空所有进度",
            subtitle = "词库不受影响",
            onClick = { pending = ProgressAction.ClearAll },
        )
    }

    val reset = shown == ProgressAction.ResetLearned
    MochiDialog(
        visible = pending != null,
        onDismissRequest = { pending = null },
        title = if (reset) "重新开始背？" else "清空所有进度？",
        message = if (reset) {
            "所有词都会回到没背过的状态，作答次数保留。"
        } else {
            "所有词都会回到没背过的状态，作答次数和答对次数一起清零。"
        },
        icon = { MochiIonicon("warning") },
        actions = persistentListOf(
            MochiDialogAction(label = "取消") { pending = null },
            MochiDialogAction(
                label = if (reset) "重新开始" else "清空",
                role = MochiDialogActionRole.Destructive,
            ) {
                if (reset) onResetLearned() else onClearAll()
                pending = null
            },
        ),
    )
}
