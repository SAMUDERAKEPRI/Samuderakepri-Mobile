package com.samuderakepri.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.samuderakepri.data.model.Article
import com.samuderakepri.data.model.FirestoreLimits
import com.samuderakepri.data.model.UserPreferences
import com.samuderakepri.data.seed.SeedArticles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

private val Context.samuderaPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "samudera_kepri_prefs_v1"
)

class LocalCacheStorage(context: Context) {
    private val appContext = context.applicationContext
    private val cacheFile = File(appContext.filesDir, "samudera_articles_cache_v1.json")
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val preferencesFlow: Flow<UserPreferences> = appContext.samuderaPrefsDataStore.data.map { prefs ->
        UserPreferences(
            isDarkTheme = prefs[KEY_DARK_THEME] ?: false,
            fontSizeScale = FirestoreLimits.clampFontScale(prefs[KEY_FONT_SCALE] ?: 1.0f),
            autoCacheOffline = prefs[KEY_AUTO_CACHE] ?: true,
            notificationsEnabled = prefs[KEY_NOTIFICATIONS] ?: true,
            hasGelarFaktaAccess = prefs[KEY_GELAR_FAKTA] ?: false,
        )
    }

    suspend fun savePreferences(prefs: UserPreferences) {
        appContext.samuderaPrefsDataStore.edit { store ->
            store[KEY_DARK_THEME] = prefs.isDarkTheme
            store[KEY_FONT_SCALE] = FirestoreLimits.clampFontScale(prefs.fontSizeScale)
            store[KEY_AUTO_CACHE] = prefs.autoCacheOffline
            store[KEY_NOTIFICATIONS] = prefs.notificationsEnabled
            store[KEY_GELAR_FAKTA] = prefs.hasGelarFaktaAccess
        }
    }

    suspend fun loadCachedArticles(): List<Article> = withContext(Dispatchers.IO) {
        try {
            if (cacheFile.exists()) {
                val raw = cacheFile.readText()
                val parsed = json.decodeFromString<List<Article>>(raw)
                if (parsed.isNotEmpty()) {
                    return@withContext parsed
                }
            }
        } catch (_: Exception) {
            // fallback to seed articles
        }
        SeedArticles.getInitialSeedArticles()
    }

    suspend fun saveCachedArticles(articles: List<Article>) = withContext(Dispatchers.IO) {
        try {
            val tmpFile = File(appContext.filesDir, "samudera_articles_cache_v1.tmp")
            tmpFile.writeText(json.encodeToString(articles))
            tmpFile.renameTo(cacheFile)
        } catch (_: Exception) {
            // ignore storage errors
        }
    }

    private companion object {
        val KEY_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val KEY_FONT_SCALE = floatPreferencesKey("font_size_scale")
        val KEY_AUTO_CACHE = booleanPreferencesKey("auto_cache_offline")
        val KEY_NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val KEY_GELAR_FAKTA = booleanPreferencesKey("has_gelar_fakta_access")
    }
}
