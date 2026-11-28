package com.nootfond.remember.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.collections.immutable.persistentListOf
import ui.feice.mochi.basic.MochiDialog
import ui.feice.mochi.basic.MochiDialogAction
import ui.feice.mochi.basic.MochiSwitch
import ui.feice.mochi.icons.MochiIonicon
import ui.feice.mochi.list.MochiListRow

/**
 * 液态玻璃开关，带首次打开时的警示。
 *
 * 打开前弹一次确认，关掉立即生效；对话框始终留在组合里，退出动画才播得完。
 */
@Composable
fun GlassSwitchRow(
    glass: Boolean,
    onGlass: (Boolean) -> Unit,
    subtitle: String = "更耗电，也更占 GPU",
) {
    var pending by remember { mutableStateOf(false) }

    MochiListRow(
        title = "液态玻璃 (Beta)",
        subtitle = subtitle,
        trailing = {
            MochiSwitch(glass, onCheckedChange = { wanted -> if (wanted) pending = true else onGlass(false) })
        },
    )

    MochiDialog(
        visible = pending,
        onDismissRequest = { pending = false },
        title = "液态玻璃 (Beta)",
        message = "这个效果还在测试阶段，也更耗电。",
        icon = { MochiIonicon("warning") },
        actions = persistentListOf(
            MochiDialogAction(label = "取消") { pending = false },
            MochiDialogAction(label = "打开") {
                pending = false
                onGlass(true)
            },
        ),
    )
}
