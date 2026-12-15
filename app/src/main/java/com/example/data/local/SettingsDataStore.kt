package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AccentColor
import com.example.data.model.AppSettings
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.basketPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "basket_settings"
)

class SettingsDataStore(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val accentKey = stringPreferencesKey("accent_color")
    private val currencyKey = stringPreferencesKey("currency_symbol")
    private val lastStoreKey = stringPreferencesKey("last_store_id")
    private val githubKey = stringPreferencesKey("github_profile")

    val settingsFlow: Flow<AppSettings> = context.basketPrefsDataStore.data.map { prefs ->
        AppSettings(
            themeMode = ThemeMode.fromKey(prefs[themeKey]),
            accentColor = AccentColor.fromKey(prefs[accentKey]),
            currencySymbol = prefs[currencyKey]?.takeIf { it.isNotBlank() } ?: "₹",
            lastStoreId = prefs[lastStoreKey].orEmpty(),
            githubProfile = prefs[githubKey].orEmpty()
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.basketPrefsDataStore.edit { prefs ->
            prefs[themeKey] = mode.key
        }
    }

    suspend fun setAccentColor(accent: AccentColor) {
        context.basketPrefsDataStore.edit { prefs ->
            prefs[accentKey] = accent.key
        }
    }

    suspend fun setCurrencySymbol(symbol: String) {
        context.basketPrefsDataStore.edit { prefs ->
            prefs[currencyKey] = symbol.ifBlank { "₹" }
        }
    }

    suspend fun setLastStoreId(storeId: String) {
        context.basketPrefsDataStore.edit { prefs ->
            prefs[lastStoreKey] = storeId
        }
    }

    suspend fun setGithubProfile(profile: String) {
        context.basketPrefsDataStore.edit { prefs ->
            prefs[githubKey] = profile.trim()
        }
    }
}
