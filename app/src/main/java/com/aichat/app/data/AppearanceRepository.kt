package com.aichat.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Field-level reader/writer for visual appearance preferences sharing the single
 * app [Context.dataStore] instance created in `SettingsRepository.kt`.
 *
 * Intentionally isolated from [SettingsRepository.settings] so changing theme,
 * display mode, or launcher icon never alters [AppSettings] or invalidates
 * in-flight requests / endpoint bindings.
 */
class AppearanceRepository(
    private val dataStore: DataStore<Preferences>,
) {
    constructor(context: Context) : this(context.applicationContext.dataStore)

    private val writeMutex = Mutex()

    object Keys {
        val themeId = stringPreferencesKey("ui_theme_id")
        val displayMode = stringPreferencesKey("ui_display_mode")
        val launcherIconId = stringPreferencesKey("launcher_icon_id")
        // Read-only legacy fallback matching SettingsRepository.Keys.darkTheme
        val legacyDarkTheme = booleanPreferencesKey("dark_theme")
    }

    val appearanceState: Flow<AppearanceLoadState> = dataStore.data
        .map<Preferences, AppearanceLoadState> { prefs ->
            AppearanceLoadState.Loaded(prefs.toAppearancePreferences())
        }
        .catch { error ->
            emit(AppearanceLoadState.Failed(error.message ?: error.javaClass.simpleName))
        }
        .distinctUntilChanged()

    val appearance: Flow<AppearancePreferences> = dataStore.data
        .map { it.toAppearancePreferences() }
        .distinctUntilChanged()

    val storedLauncherIconId: Flow<String?> = dataStore.data
        .map { prefs -> prefs[Keys.launcherIconId]?.trim()?.lowercase()?.takeIf(String::isNotEmpty) }
        .distinctUntilChanged()

    suspend fun readAppearanceOrNull(): AppearancePreferences? =
        runCatching { dataStore.data.first().toAppearancePreferences() }.getOrNull()

    suspend fun readStoredLauncherIconId(): String? =
        dataStore.data.first()[Keys.launcherIconId]?.trim()?.lowercase()?.takeIf(String::isNotEmpty)

    suspend fun setThemeId(themeId: AppThemeId) {
        writeMutex.withLock {
            dataStore.edit { prefs ->
                prefs[Keys.themeId] = themeId.id
            }
        }
    }

    suspend fun setDisplayMode(mode: DisplayMode) {
        writeMutex.withLock {
            dataStore.edit { prefs ->
                // Never overwrite legacy dark_theme here; ui_display_mode takes precedence on read.
                prefs[Keys.displayMode] = mode.id
            }
        }
    }

    suspend fun setLauncherIconId(iconId: String) {
        val normalized = iconId.trim().lowercase()
        require(normalized.isNotEmpty()) { "Launcher icon ID must not be blank" }
        writeMutex.withLock {
            dataStore.edit { prefs ->
                prefs[Keys.launcherIconId] = normalized
            }
        }
    }

    private fun Preferences.toAppearancePreferences(): AppearancePreferences =
        resolveAppearancePreferences(
            rawThemeId = this[Keys.themeId],
            rawDisplayMode = this[Keys.displayMode],
            legacyDarkTheme = this[Keys.legacyDarkTheme],
        )
}
