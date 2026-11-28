package com.nootfond.remember

import android.app.Application
import com.nootfond.remember.data.RememberDatabase
import com.nootfond.remember.data.WordRepository
import com.nootfond.remember.data.settings.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import ui.feice.mochi.icons.MochiIonicons

class RememberApplication : Application() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database by lazy { RememberDatabase.build(this) }
    val wordRepository by lazy { WordRepository(this, database.wordDao()) }
    val settingsRepository by lazy { SettingsRepository(this) }

    override fun onCreate() {
        super.onCreate()
        // 图标是一份约 600KB 的资产，第一次用到才解析；这里提前读进缓存，省掉首帧的等待。
        scope.launch { MochiIonicons.preload(this@RememberApplication) }
    }
}
