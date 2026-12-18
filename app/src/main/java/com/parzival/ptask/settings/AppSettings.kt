package com.parzival.ptask.settings

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException

enum class AppTheme { SYSTEM, LIGHT, DARK }
enum class AppColor { DYNAMIC, PURPLE, BLUE, GREEN, ORANGE, PINK, MONOCHROME }
enum class DeadlineHighlightMode { NONE, DATE_ONLY, FULL_CARD }
data class AppSettings(
    val theme: AppTheme = AppTheme.SYSTEM,
    val color: AppColor = AppColor.DYNAMIC,
    val highlight: DeadlineHighlightMode = DeadlineHighlightMode.DATE_ONLY,
    val widgetHighlight: DeadlineHighlightMode = DeadlineHighlightMode.DATE_ONLY
)
val LocalAppDarkTheme = staticCompositionLocalOf { false }

private val Context.settingsDataStore by preferencesDataStore(name = "ptask_settings")

class SettingsRepository(context: Context) {
    private val store = context.applicationContext.settingsDataStore
    private object Keys {
        val theme = stringPreferencesKey("theme")
        val color = stringPreferencesKey("color")
        val highlight = stringPreferencesKey("highlight")
        val widgetHighlight = stringPreferencesKey("widgetHighlight")
    }

    private inline fun <reified T : Enum<T>> Preferences.value(key: Preferences.Key<String>, fallback: T): T =
        enumValues<T>().firstOrNull { it.name == this[key] } ?: fallback

    private fun decode(prefs: Preferences) = AppSettings(
        prefs.value(Keys.theme, AppTheme.SYSTEM),
        prefs.value(Keys.color, AppColor.DYNAMIC),
        prefs.value(Keys.highlight, DeadlineHighlightMode.DATE_ONLY),
        prefs.value(Keys.widgetHighlight, DeadlineHighlightMode.DATE_ONLY)
    )

    val settings = store.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }.map(::decode).distinctUntilChanged()

    suspend fun update(transform: (AppSettings) -> AppSettings) {
        store.edit { prefs ->
            val next = transform(decode(prefs))
            prefs[Keys.theme] = next.theme.name
            prefs[Keys.color] = next.color.name
            prefs[Keys.highlight] = next.highlight.name
            prefs[Keys.widgetHighlight] = next.widgetHighlight.name
        }
    }
}
