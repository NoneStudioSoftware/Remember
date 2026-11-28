package com.nootfond.remember.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** 界面上可选的三套外观。库把它们做成独立模块，这里只留名字。 */
enum class AppAppearance { Mochi, Nothing, Ios }

/** 明暗：跟随系统 / 强制浅色 / 强制深色 */
enum class AppShade { System, Light, Dark }

/** 配色从哪里来：跟壁纸（Monet）还是用自己挑的种子色 */
enum class AppColorSource { Monet, Seed }

data class UserSettings(
    val appearance: AppAppearance = AppAppearance.Mochi,
    val shade: AppShade = AppShade.System,
    val colorSource: AppColorSource = AppColorSource.Monet,
    val glass: Boolean = false,
    val keyColorArgb: Long = DefaultKeyColor,
    val onboardingDone: Boolean = false,
) {
    companion object {
        /**
         * 默认种子色：舒适的米黄。
         *
         * Android 12 以下取不到壁纸主色（Monet 会退回这个种子色），
         * 所以这个值要单独好看，不能只当占位。
         */
        const val DefaultKeyColor: Long = 0xFFE0C9A6
    }
}

private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {
    private object Keys {
        val appearance = intPreferencesKey("appearance")
        val shade = intPreferencesKey("shade")
        val colorSource = intPreferencesKey("color_source")
        val glass = booleanPreferencesKey("glass")
        val keyColor = longPreferencesKey("key_color")
        val onboardingDone = booleanPreferencesKey("onboarding_done")
    }

    val settings: Flow<UserSettings> = context.settingsStore.data.map { prefs ->
        UserSettings(
            appearance = prefs[Keys.appearance]
                ?.let { AppAppearance.entries.getOrNull(it) }
                ?: AppAppearance.Mochi,
            shade = prefs[Keys.shade]
                ?.let { AppShade.entries.getOrNull(it) }
                ?: AppShade.System,
            colorSource = prefs[Keys.colorSource]
                ?.let { AppColorSource.entries.getOrNull(it) }
                ?: AppColorSource.Monet,
            glass = prefs[Keys.glass] ?: false,
            keyColorArgb = prefs[Keys.keyColor] ?: UserSettings.DefaultKeyColor,
            onboardingDone = prefs[Keys.onboardingDone] ?: false,
        )
    }

    suspend fun setAppearance(appearance: AppAppearance) {
        context.settingsStore.edit { it[Keys.appearance] = appearance.ordinal }
    }

    suspend fun setShade(shade: AppShade) {
        context.settingsStore.edit { it[Keys.shade] = shade.ordinal }
    }

    suspend fun setColorSource(source: AppColorSource) {
        context.settingsStore.edit { it[Keys.colorSource] = source.ordinal }
    }

    suspend fun setGlass(enabled: Boolean) {
        context.settingsStore.edit { it[Keys.glass] = enabled }
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.settingsStore.edit { it[Keys.onboardingDone] = done }
    }

    suspend fun setKeyColor(argb: Long) {
        context.settingsStore.edit {
            it[Keys.keyColor] = argb
            // 挑了颜色就是想用它，顺手把来源切过去，不然选完看不到变化。
            it[Keys.colorSource] = AppColorSource.Seed.ordinal
        }
    }
}
