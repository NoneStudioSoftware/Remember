package com.nootfond.remember

import android.app.Application
import com.nootfond.remember.data.RememberDatabase
import com.nootfond.remember.data.WordRepository
import com.nootfond.remember.data.settings.SettingsRepository
import com.nootfond.remember.data.settings.UserSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import ui.feice.mochi.icons.MochiIonicons

class RememberApplication : Application() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database by lazy { RememberDatabase.build(this) }
    val wordRepository by lazy { WordRepository(this, database.wordDao()) }
    val settingsRepository by lazy { SettingsRepository(this) }

    /**
     * 设置是本机唯一决定「进不进引导页」的状态，读完之前是 null。
     * MainActivity 靠它把系统启动屏多留一会儿，应用界面也等它有值再画。
     */
    val settings = MutableStateFlow<UserSettings?>(null)

    override fun onCreate() {
        super.onCreate()
        scope.launch {
            settingsRepository.settings.collect { settings.value = it }
        }
        // 图标是一份约 600KB 的资产，第一次用到才解析；这里提前读进缓存，省掉首帧的等待。
        scope.launch { MochiIonicons.preload(this@RememberApplication) }
    }
}
