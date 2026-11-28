package com.nootfond.remember.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.nootfond.remember.data.settings.AppAppearance
import com.nootfond.remember.data.settings.AppColorSource
import com.nootfond.remember.data.settings.AppShade
import com.nootfond.remember.data.settings.UserSettings
import ui.feice.mochi.ios.iosColorScheme
import ui.feice.mochi.ios.iosControlPalette
import ui.feice.mochi.ios.iosMaterials
import ui.feice.mochi.nothing.nothingColorScheme
import ui.feice.mochi.nothing.nothingControlPalette
import ui.feice.mochi.nothing.nothingTextStyles
import ui.feice.mochi.theme.ColorSchemeMode
import ui.feice.mochi.theme.LocalMochiControlPalette
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.ThemeController
import ui.feice.mochi.theme.animateMochiColorScheme
import ui.feice.mochi.theme.defaultTextStyles

/**
 * 外观只在根部接一次，而且只有一次 [MochiTheme] 调用：换风格、换明暗、换取色来源、
 * 开关玻璃都是在这个调用点换值，不换成另一棵界面树，页面里也不出现外观分支。
 */
@Composable
fun RememberTheme(
    settings: UserSettings,
    content: @Composable () -> Unit,
) {
    val dark = when (settings.shade) {
        AppShade.System -> isSystemInDarkTheme()
        AppShade.Light -> false
        AppShade.Dark -> true
    }
    val keyColor = Color(settings.keyColorArgb)
    // 取色来源只决定用壁纸主色还是自有种子色，明暗仍由上面的开关决定。
    val mode = when (settings.colorSource) {
        AppColorSource.Monet -> if (dark) ColorSchemeMode.MonetDark else ColorSchemeMode.MonetLight
        AppColorSource.Seed -> if (dark) ColorSchemeMode.Dark else ColorSchemeMode.Light
    }
    // 控制器按当前模式与种子色构造，省掉「先拿旧配色画一帧、再靠副作用改」的闪烁。
    val controller = remember(mode, keyColor) { ThemeController(mode, keyColor) }

    val mochiColors = animateMochiColorScheme(controller.colorScheme(dark))
    val colors = when (settings.appearance) {
        AppAppearance.Mochi -> mochiColors
        AppAppearance.Nothing -> nothingColorScheme(dark)
        AppAppearance.Ios -> iosColorScheme(dark)
    }
    val textStyles = remember(settings.appearance) {
        when (settings.appearance) {
            AppAppearance.Mochi -> defaultTextStyles()
            AppAppearance.Nothing -> nothingTextStyles()
            AppAppearance.Ios -> defaultTextStyles()
        }
    }
    // Mochi 外观用组件默认的控件配色（null），另外两套各有自己的。
    val controls = remember(settings.appearance, dark) {
        when (settings.appearance) {
            AppAppearance.Mochi -> null
            AppAppearance.Nothing -> nothingControlPalette(dark)
            AppAppearance.Ios -> iosControlPalette(dark)
        }
    }
    // 这套材质是整棵树的输入，不缓存的话每次重组都会重建一整套玻璃配方。
    val materials = remember(settings.glass) {
        iosMaterials(
            glass = settings.glass,
            blur = settings.glass,
        )
    }

    CompositionLocalProvider(LocalMochiControlPalette provides controls) {
        MochiTheme(
            colors = colors,
            textStyles = textStyles,
            materials = materials,
            content = content,
        )
    }
}
