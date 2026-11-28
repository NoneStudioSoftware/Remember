package com.nootfond.remember.feature.settings

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.nootfond.remember.BuildConfig
import com.nootfond.remember.data.WordRepository
import com.nootfond.remember.data.settings.AppShade
import com.nootfond.remember.data.settings.SettingsRepository
import com.nootfond.remember.data.settings.UserSettings
import com.nootfond.remember.ui.components.CompactTitlePage
import com.nootfond.remember.ui.components.section
import kotlinx.coroutines.launch
import ui.feice.mochi.basic.Text
import ui.feice.mochi.effect.content.MochiThemeRevealState
import ui.feice.mochi.effect.content.crossfadeOrChange
import ui.feice.mochi.effect.content.revealIfShadeChanges
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.MochiListSection

@Composable
fun SettingsScreen(
    settings: UserSettings,
    settingsRepository: SettingsRepository,
    wordRepository: WordRepository,
    notify: (String) -> Unit,
    reveal: MochiThemeRevealState?,
) {
    val scope = rememberCoroutineScope()
    val systemDark = isSystemInDarkTheme()
    val currentDark = MochiTheme.colorScheme.isDark

    CompactTitlePage(title = "设置") {
        section("settings.appearance") {
            AppearanceSection(
                settings = settings,
                // 换风格和开关玻璃都换整套材质，用原位模糊交叉，不瞬切。
                onAppearance = { wanted ->
                    reveal.crossfadeOrChange { scope.launch { settingsRepository.setAppearance(wanted) } }
                },
                onShade = { wanted ->
                    val targetDark = when (wanted) {
                        AppShade.System -> systemDark
                        AppShade.Light -> false
                        AppShade.Dark -> true
                    }
                    reveal.revealIfShadeChanges(fromDark = currentDark, toDark = targetDark) {
                        scope.launch { settingsRepository.setShade(wanted) }
                    }
                },
                onGlass = { wanted ->
                    reveal.crossfadeOrChange { scope.launch { settingsRepository.setGlass(wanted) } }
                },
                onColorSource = { scope.launch { settingsRepository.setColorSource(it) } },
                onKeyColor = { scope.launch { settingsRepository.setKeyColor(it.argbValue()) } },
            )
        }
        section("settings.progress") {
            ProgressSection(
                onResetLearned = {
                    scope.launch {
                        wordRepository.resetLearned()
                        notify("已重新开始")
                    }
                },
                onClearAll = {
                    scope.launch {
                        wordRepository.clearProgress()
                        notify("已清空所有进度")
                    }
                },
            )
        }
        section("settings.about") {
            MochiListSection(header = "关于") {
                MochiListRow("版本", trailing = { Text(BuildConfig.VERSION_NAME) })
            }
        }
    }
}

/** toArgb 返回带符号 Int，转成无符号 Long 存，读回来时不会串色。 */
private fun Color.argbValue(): Long = toArgb().toLong() and 0xFFFFFFFFL
