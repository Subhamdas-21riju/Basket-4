package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AccentColor
import com.example.data.model.AppSettings
import com.example.data.model.DefaultDateMode
import com.example.data.model.HomeSpendingTimeframe
import com.example.data.model.PriceIncreaseRange
import com.example.data.model.PriorityMenuTile
import com.example.data.model.ThemeMode
import com.example.data.model.defaultScaleUnits
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray

private val Context.basketPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "basket_settings"
)

class SettingsDataStore(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val accentKey = stringPreferencesKey("accent_color")
    private val currencyKey = stringPreferencesKey("currency_symbol")
    private val lastStoreKey = stringPreferencesKey("last_store_id")
    private val githubKey = stringPreferencesKey("github_profile")
    private val scaleUnitsKey = stringPreferencesKey("scale_units_json")
    private val storeCategoriesKey = stringPreferencesKey("custom_store_categories_json")
    private val priceIncreaseRangeKey = stringPreferencesKey("price_increase_range")
    private val homeTimeframeKey = stringPreferencesKey("home_spending_timeframe")
    private val defaultDateModeKey = stringPreferencesKey("default_date_mode")
    private val lastPurchaseDateKey = stringPreferencesKey("last_purchase_date")
    private val priorityTileKey = stringPreferencesKey("priority_tile")

    val settingsFlow: Flow<AppSettings> = context.basketPrefsDataStore.data.map { prefs ->
        AppSettings(
            themeMode = ThemeMode.fromKey(prefs[themeKey]),
            accentColor = AccentColor.fromKey(prefs[accentKey]),
            currencySymbol = prefs[currencyKey]?.takeIf { it.isNotBlank() } ?: "₹",
            lastStoreId = prefs[lastStoreKey].orEmpty(),
            githubProfile = prefs[githubKey]?.takeIf { it.isNotBlank() } ?: "https://github.com/Subhamdas-21riju",
            scaleUnits = decodeStringList(prefs[scaleUnitsKey]) ?: defaultScaleUnits(),
            customStoreCategories = decodeStringList(prefs[storeCategoriesKey]) ?: emptyList(),
            priceIncreaseRange = PriceIncreaseRange.fromKey(prefs[priceIncreaseRangeKey]),
            homeSpendingTimeframe = HomeSpendingTimeframe.fromKey(prefs[homeTimeframeKey]),
            defaultDateMode = DefaultDateMode.fromKey(prefs[defaultDateModeKey]),
            lastPurchaseDate = prefs[lastPurchaseDateKey].orEmpty(),
            priorityTile = PriorityMenuTile.fromKey(prefs[priorityTileKey])
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.basketPrefsDataStore.edit { prefs -> prefs[themeKey] = mode.key }
    }

    suspend fun setAccentColor(accent: AccentColor) {
        context.basketPrefsDataStore.edit { prefs -> prefs[accentKey] = accent.key }
    }

    suspend fun setCurrencySymbol(symbol: String) {
        context.basketPrefsDataStore.edit { prefs -> prefs[currencyKey] = symbol.ifBlank { "₹" } }
    }

    suspend fun setLastStoreId(storeId: String) {
        context.basketPrefsDataStore.edit { prefs -> prefs[lastStoreKey] = storeId }
    }

    suspend fun setGithubProfile(profile: String) {
        context.basketPrefsDataStore.edit { prefs -> prefs[githubKey] = profile.trim() }
    }

    suspend fun setScaleUnits(units: List<String>) {
        val cleaned = units.map { it.trim() }.filter { it.isNotBlank() }.distinctBy { it.lowercase() }
        context.basketPrefsDataStore.edit { prefs ->
            prefs[scaleUnitsKey] = encodeStringList(cleaned)
        }
    }

    suspend fun setCustomStoreCategories(categories: List<String>) {
        val cleaned = categories.map { it.trim() }.filter { it.isNotBlank() }.distinctBy { it.lowercase() }
        context.basketPrefsDataStore.edit { prefs ->
            prefs[storeCategoriesKey] = encodeStringList(cleaned)
        }
    }

    suspend fun setPriceIncreaseRange(range: PriceIncreaseRange) {
        context.basketPrefsDataStore.edit { prefs -> prefs[priceIncreaseRangeKey] = range.key }
    }

    suspend fun setHomeSpendingTimeframe(timeframe: HomeSpendingTimeframe) {
        context.basketPrefsDataStore.edit { prefs -> prefs[homeTimeframeKey] = timeframe.key }
    }

    suspend fun setDefaultDateMode(mode: DefaultDateMode) {
        context.basketPrefsDataStore.edit { prefs -> prefs[defaultDateModeKey] = mode.key }
    }

    suspend fun setLastPurchaseDate(isoDate: String) {
        context.basketPrefsDataStore.edit { prefs -> prefs[lastPurchaseDateKey] = isoDate.trim() }
    }

    suspend fun setPriorityTile(tile: PriorityMenuTile) {
        context.basketPrefsDataStore.edit { prefs -> prefs[priorityTileKey] = tile.key }
    }

    private fun encodeStringList(items: List<String>): String {
        val arr = JSONArray()
        items.forEach { arr.put(it) }
        return arr.toString()
    }

    private fun decodeStringList(raw: String?): List<String>? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i).trim()
                    if (v.isNotBlank()) add(v)
                }
            }
        }.getOrNull()
    }
}
