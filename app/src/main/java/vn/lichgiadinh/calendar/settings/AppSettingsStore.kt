package vn.lichgiadinh.calendar.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import vn.lichgiadinh.calendar.AppPalette
import vn.lichgiadinh.calendar.AppThemeMode

val Context.appSettingsDataStore by preferencesDataStore("settings")

interface AppSettingsStore {
    val settings: Flow<AppSettings>
    suspend fun current(): AppSettings
    suspend fun setPalette(value: AppPalette)
    suspend fun setThemeMode(value: AppThemeMode)
    suspend fun setLunarMonthStyle(value: LunarMonthStyle)
    suspend fun setWeekStart(value: WeekStart)
    suspend fun setTimezone(value: CalendarTimezone)
    suspend fun setLanguage(value: AppLanguage)
    suspend fun setStartTab(value: StartTab)
    suspend fun setAutoUpdate(value: Boolean)
}

class DataStoreAppSettings(
    private val store: DataStore<Preferences>
) : AppSettingsStore {
    private val paletteKey = stringPreferencesKey("palette")
    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val lunarStyleKey = stringPreferencesKey("lunar_month_style")
    private val weekStartKey = stringPreferencesKey("week_start")
    private val timezoneKey = stringPreferencesKey("timezone")
    private val languageKey = stringPreferencesKey("language")
    private val startTabKey = stringPreferencesKey("start_tab")
    private val autoUpdateKey = booleanPreferencesKey("auto_update")

    override val settings: Flow<AppSettings> = store.data.map { preferences ->
        AppSettings(
            palette = enumOrDefault(preferences[paletteKey], AppPalette.XANH_NGOC),
            themeMode = enumOrDefault(preferences[themeModeKey], AppThemeMode.SYSTEM),
            lunarMonthStyle = enumOrDefault(preferences[lunarStyleKey], LunarMonthStyle.NUMBER),
            weekStart = enumOrDefault(preferences[weekStartKey], WeekStart.MONDAY),
            timezone = enumOrDefault(preferences[timezoneKey], CalendarTimezone.VIETNAM),
            language = enumOrDefault(preferences[languageKey], AppLanguage.VIETNAMESE),
            startTab = enumOrDefault(preferences[startTabKey], StartTab.TODAY),
            autoUpdate = preferences[autoUpdateKey] ?: false
        )
    }

    override suspend fun current(): AppSettings = settings.first()

    override suspend fun setPalette(value: AppPalette) = put(paletteKey, value.name)

    override suspend fun setThemeMode(value: AppThemeMode) = put(themeModeKey, value.name)

    override suspend fun setLunarMonthStyle(value: LunarMonthStyle) = put(lunarStyleKey, value.name)

    override suspend fun setWeekStart(value: WeekStart) = put(weekStartKey, value.name)

    override suspend fun setTimezone(value: CalendarTimezone) = put(timezoneKey, value.name)

    override suspend fun setLanguage(value: AppLanguage) = put(languageKey, value.name)

    override suspend fun setStartTab(value: StartTab) = put(startTabKey, value.name)

    override suspend fun setAutoUpdate(value: Boolean) {
        store.edit { it[autoUpdateKey] = value }
    }

    private suspend fun put(key: Preferences.Key<String>, value: String) {
        store.edit { it[key] = value }
    }
}

private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, default: T): T =
    if (name == null) default else runCatching { enumValueOf<T>(name) }.getOrDefault(default)
