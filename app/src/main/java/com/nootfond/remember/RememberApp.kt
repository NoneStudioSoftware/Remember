package com.nootfond.remember

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.nootfond.remember.feature.onboarding.OnboardingOverlay
import com.nootfond.remember.feature.overview.OverviewScreen
import com.nootfond.remember.feature.review.ReviewScreen
import com.nootfond.remember.feature.settings.SettingsScreen
import com.nootfond.remember.theme.RememberTheme
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.launch
import ui.feice.mochi.basic.MochiTabItem
import ui.feice.mochi.basic.MochiToastHost
import ui.feice.mochi.basic.rememberMochiToastState
import ui.feice.mochi.effect.content.MochiThemeRevealHost
import ui.feice.mochi.effect.content.rememberMochiThemeRevealState
import ui.feice.mochi.effect.overscroll.ProvideMochiOverscroll
import ui.feice.mochi.icons.MochiIconStyle
import ui.feice.mochi.icons.MochiIonicon
import ui.feice.mochi.navigation.MochiNavHost
import ui.feice.mochi.navigation.MochiSidebarItem
import ui.feice.mochi.navigation.MochiSidebarDefaults
import ui.feice.mochi.navigation.MochiSidebarSectionHeader
import ui.feice.mochi.navigation.MochiTabScaffold
import ui.feice.mochi.navigation.rememberMochiNavigator
import ui.feice.mochi.navigation.rememberMochiTabScaffoldState
import ui.feice.mochi.theme.MochiDefaults

private const val RootRoute = "root"

private const val OverviewTab = 0
private const val ReviewTab = 1
private const val SettingsTab = 2

/** 到这个宽度就把底部标签换成浮动侧栏（平板、横屏手机）。 */
private const val WideScreenWidth = 600

/** 常驻侧栏的宽度。 */
private val SidebarWidth = 232.dp

private class Destination(val label: String, val icon: String)

private val Destinations = listOf(
    Destination("概览", "stats-chart"),
    Destination("背单词", "book"),
    Destination("设置", "settings"),
)

@Composable
fun RememberApp() {
    val application = LocalContext.current.applicationContext as RememberApplication
    val repository = application.wordRepository
    val settingsRepository = application.settingsRepository

    val content by repository.content.collectAsState(initial = null)
    val settingsState by application.settings.collectAsState()

    LaunchedEffect(repository) { repository.ensureBuiltInBank() }

    // 设置还没读出来时启动屏还盖着，这一帧正常看不到；留个兜底，避免真到这一步时画出半截界面。
    val settings = settingsState ?: return

    RememberTheme(settings = settings) {
        Box(Modifier.fillMaxSize()) {
            val nav = rememberMochiNavigator(RootRoute)
        val tabState = rememberMochiTabScaffoldState(initialIndex = ReviewTab)
        val toast = rememberMochiToastState()
        val reveal = rememberMochiThemeRevealState()

        val wide = LocalConfiguration.current.screenWidthDp >= WideScreenWidth

        val tabs = remember {
            Destinations.map { destination ->
                MochiTabItem(
                    label = destination.label,
                    selectedIcon = { tint ->
                        MochiIonicon(destination.icon, style = MochiIconStyle.Filled, tint = tint)
                    },
                ) { tint -> MochiIonicon(destination.icon, tint = tint) }
            }.toPersistentList()
        }

        val page: @Composable (Int) -> Unit = { index ->
            val loaded = content
            when (index) {
                OverviewTab -> OverviewScreen(
                    words = loaded?.words.orEmpty(),
                    progress = loaded?.progress.orEmpty(),
                )
                SettingsTab -> SettingsScreen(
                    settings = settings,
                    settingsRepository = settingsRepository,
                    wordRepository = repository,
                    notify = toast::show,
                    reveal = reveal,
                )
                else -> ReviewScreen(
                    repository = repository,
                    content = loaded,
                )
            }
        }

        ProvideMochiOverscroll {
            // 背景铺在导航主机外面，才能盖住状态栏和小白条那片区域；
            // 系统栏是透明的，露出来的就是这层主题背景色，而不是窗口底色。
            MochiThemeRevealHost(reveal) {
                Box(Modifier.fillMaxSize().background(MochiDefaults.groupedBackground())) {
                    MochiNavHost(nav, Modifier.fillMaxSize()) {
                        if (wide) {
                            Row(Modifier.fillMaxSize()) {
                                PersistentSidebar(
                                    selectedIndex = tabState.selectedIndex,
                                    onSelect = tabState::select,
                                )
                                Box(Modifier.weight(1f).fillMaxHeight()) {
                                    page(tabState.selectedIndex)
                                }
                            }
                        } else {
                            MochiTabScaffold(
                                items = tabs,
                                state = tabState,
                            ) { index -> page(index) }
                        }
                    }
                }
            }
            // 提示层和导航主机并列，跨页共用一个状态，不随页面重建。
            MochiToastHost(toast)
        }

        // 引导盖在整个应用上面：结束时整层淡出，露出下面已经组合好的应用，不换树。
        val scope = rememberCoroutineScope()
        OnboardingOverlay(
            done = settings.onboardingDone,
            appearance = settings.appearance,
            shade = settings.shade,
            glass = settings.glass,
            onAppearance = { scope.launch { settingsRepository.setAppearance(it) } },
            onShade = { scope.launch { settingsRepository.setShade(it) } },
            onGlass = { scope.launch { settingsRepository.setGlass(it) } },
            onFinish = { scope.launch { settingsRepository.setOnboardingDone(true) } },
        )
        }
    }
}

/** 宽屏常驻导航：固定在左侧，不套抽屉那套手势，点一下直接换页。 */
@Composable
private fun PersistentSidebar(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val colors = MochiSidebarDefaults.colors()
    Column(
        Modifier
            .fillMaxHeight()
            .width(SidebarWidth)
            .background(colors.panel)
            .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Vertical)),
    ) {
        MochiSidebarSectionHeader("Remember")
        Destinations.forEachIndexed { index, destination ->
            MochiSidebarItem(
                title = destination.label,
                onClick = { onSelect(index) },
                selected = selectedIndex == index,
                leading = { MochiIonicon(destination.icon) },
                colors = colors,
            )
        }
    }
}
