package com.nootfond.remember

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import ui.feice.mochi.utils.mochiEnableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        mochiEnableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // 设置读出来之前一直挂着启动屏。否则第一帧会按默认值（onboardingDone = false）组合，
        // 老用户会先看到引导页闪一下再被收起。
        val settings = (application as RememberApplication).settings
        splash.setKeepOnScreenCondition { settings.value == null }

        setContent { RememberApp() }
    }
}
