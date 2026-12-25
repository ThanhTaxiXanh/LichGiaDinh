package vn.lichgiadinh.calendar.notifications

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.reminderDataStore by preferencesDataStore("reminders")

interface ReminderSettingsStore {
    val settings: Flow<ReminderSettings>
    suspend fun current(): ReminderSettings
    suspend fun saveScheduledTokens(tokens: Set<String>)
    suspend fun setTime(hour: Int, minute: Int)
    suspend fun setFirstDay(enabled: Boolean)
    suspend fun setFullMoon(enabled: Boolean)
    suspend fun setNewYearEve(enabled: Boolean)
}

class DataStoreReminderSettings(
    private val store: DataStore<Preferences>
) : ReminderSettingsStore {
    private val timeKey = intPreferencesKey("time_minutes")
    private val firstDayKey = booleanPreferencesKey("remind_first_day")
    private val fullMoonKey = booleanPreferencesKey("remind_full_moon")
    private val newYearEveKey = booleanPreferencesKey("remind_new_year_eve")
    private val scheduledKey = stringSetPreferencesKey("scheduled_tokens")

    override val settings: Flow<ReminderSettings> = store.data.map { preferences ->
        ReminderSettings(
            timeMinutes = preferences[timeKey] ?: (8 * 60),
            remindFirstDay = preferences[firstDayKey] ?: false,
            remindFullMoon = preferences[fullMoonKey] ?: false,
            remindNewYearEve = preferences[newYearEveKey] ?: false,
            scheduledTokens = preferences[scheduledKey] ?: emptySet()
        )
    }

    override suspend fun current(): ReminderSettings = settings.first()

    override suspend fun saveScheduledTokens(tokens: Set<String>) {
        store.edit { it[scheduledKey] = tokens }
    }

    override suspend fun setTime(hour: Int, minute: Int) {
        require(hour in 0..23) { "Giờ phải từ 0 đến 23" }
        require(minute in 0..59) { "Phút phải từ 0 đến 59" }
        store.edit { it[timeKey] = hour * 60 + minute }
    }

    override suspend fun setFirstDay(enabled: Boolean) {
        store.edit { it[firstDayKey] = enabled }
    }

    override suspend fun setFullMoon(enabled: Boolean) {
        store.edit { it[fullMoonKey] = enabled }
    }

    override suspend fun setNewYearEve(enabled: Boolean) {
        store.edit { it[newYearEveKey] = enabled }
    }
}
