package com.nootfond.remember.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nootfond.remember.data.settings.AppAppearance
import ui.feice.mochi.basic.MochiMiniature
import ui.feice.mochi.basic.MochiSelectFrame
import ui.feice.mochi.basic.MochiSelectionCheck
import ui.feice.mochi.basic.Text
import ui.feice.mochi.ios.iosColorScheme
import ui.feice.mochi.ios.iosControlPalette
import ui.feice.mochi.list.MochiListDefaults
import ui.feice.mochi.nothing.nothingColorScheme
import ui.feice.mochi.nothing.nothingControlPalette
import ui.feice.mochi.nothing.nothingTextStyles
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.LocalMochiControlPalette
import ui.feice.mochi.theme.MochiDefaults
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.defaultTextStyles

/** 三套外观各画一张缩略图，和示例应用一样用选择卡片，不用下拉。 */
@Composable
internal fun StylePicker(
    selected: AppAppearance,
    onSelect: (AppAppearance) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        AppAppearance.entries.forEach { style ->
            val isSelected = style == selected
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                MochiSelectFrame(
                    selected = isSelected,
                    onClick = { if (!isSelected) onSelect(style) },
                    cornerRadius = 22.dp,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1.35f),
                ) {
                    StylePreview(style)
                }
                Spacer(Modifier.height(10.dp))
                Text(style.label, style = MochiTheme.textStyles.bodyMedium)
                Spacer(Modifier.height(6.dp))
                MochiSelectionCheck(isSelected)
            }
        }
    }
}

/** 缩略图里放一段「标题 + 两张分组卡片」，换风格换的是配色和字阶，版式不动。 */
@Composable
private fun StylePreview(style: AppAppearance) {
    val dark = MochiTheme.colorScheme.isDark
    // 三张缩略图各自生成一整套配色和字阶，不缓存的话每次重组都要重算三遍。
    val colors = remember(style, dark) {
        when (style) {
            AppAppearance.Mochi -> null
            AppAppearance.Nothing -> nothingColorScheme(dark)
            AppAppearance.Ios -> iosColorScheme(dark)
        }
    }
    val textStyles = remember(style) {
        if (style == AppAppearance.Nothing) nothingTextStyles() else defaultTextStyles()
    }
    val controls = remember(style, dark) {
        when (style) {
            AppAppearance.Mochi -> null
            AppAppearance.Nothing -> nothingControlPalette(dark)
            AppAppearance.Ios -> iosControlPalette(dark)
        }
    }

    CompositionLocalProvider(LocalMochiControlPalette provides controls) {
        MochiTheme(
            colors = colors ?: MochiTheme.colorScheme,
            textStyles = textStyles,
            // 缩略图是嵌在页面里的假界面，不该去改系统栏图标。
            systemBarAppearance = false,
        ) {
            MochiMiniature(scale = 0.52f) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .background(MochiDefaults.groupedBackground())
                        .padding(horizontal = 18.dp, vertical = 34.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Text("设置", style = MochiTheme.textStyles.largeTitle)
                    repeat(2) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(96.dp)
                                .background(
                                    MochiDefaults.groupedContainer(),
                                    MochiRoundedRectangle(MochiListDefaults.SectionCorner),
                                ),
                        )
                    }
                }
            }
        }
    }
}

internal val AppAppearance.label: String
    get() = when (this) {
        AppAppearance.Mochi -> "Mochi"
        AppAppearance.Nothing -> "Nothing"
        AppAppearance.Ios -> "iOS"
    }
