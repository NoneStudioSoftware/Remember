package com.nootfond.remember.feature.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import com.nootfond.remember.data.settings.AppAppearance
import com.nootfond.remember.data.settings.AppColorSource
import com.nootfond.remember.data.settings.AppShade
import com.nootfond.remember.data.settings.UserSettings
import com.nootfond.remember.ui.components.GlassSwitchRow
import com.nootfond.remember.ui.components.StylePicker
import ui.feice.mochi.basic.MochiSegmentedControl
import ui.feice.mochi.list.MochiListDefaults
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.MochiListSection
import ui.feice.mochi.picker.MochiSeedPalette

private val Shades = persistentListOf("跟随系统", "浅色", "深色")

@Composable
fun AppearanceSection(
    settings: UserSettings,
    onAppearance: (AppAppearance) -> Unit,
    onShade: (AppShade) -> Unit,
    onGlass: (Boolean) -> Unit,
    onColorSource: (AppColorSource) -> Unit,
    onKeyColor: (Color) -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
        StylePicker(selected = settings.appearance, onSelect = onAppearance)
        Spacer(Modifier.height(16.dp))
    }

    MochiListSection(header = "外观") {
        // 三段短选项占满一行，跟示例应用一样用分段控件，不用下拉。
        MochiListRow(
            title = "颜色",
            trailing = {
                MochiSegmentedControl(
                    selectedIndex = settings.shade.ordinal,
                    onSelect = { onShade(AppShade.entries[it]) },
                    items = Shades,
                )
            },
        )
        // iOS 和 Nothing 各有自己的固定配色，跟壁纸取色无关，所以这两套外观下不显示取色设置。
        if (settings.appearance == AppAppearance.Mochi) {
            MochiListRow(
                title = "配色来源",
                trailing = {
                    MochiSegmentedControl(
                        selectedIndex = settings.colorSource.ordinal,
                        onSelect = { onColorSource(AppColorSource.entries[it]) },
                        items = persistentListOf("跟随壁纸", "自选颜色"),
                    )
                },
            )
            // 用预设色板而不是取色面板：库 0.2.0 的取色面板在色谱页会因浮点越界崩溃。
            // 跟随壁纸时配色由系统给，这一块没有可调的东西，整块不显示。
            if (settings.colorSource == AppColorSource.Seed) {
                Box(Modifier.fillMaxWidth().padding(MochiListDefaults.RowPadding)) {
                    MochiSeedPalette(
                        selected = Color(settings.keyColorArgb),
                        onSelect = onKeyColor,
                        custom = false,
                    )
                }
            }
        }
        GlassSwitchRow(glass = settings.glass, onGlass = onGlass)
    }
}
