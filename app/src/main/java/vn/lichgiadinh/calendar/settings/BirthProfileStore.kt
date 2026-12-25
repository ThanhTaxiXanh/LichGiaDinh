package vn.lichgiadinh.calendar.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import vn.lichgiadinh.astrology.BirthInput

val Context.birthDataStore by preferencesDataStore("birth")

interface BirthProfileStore {
    val profile: Flow<BirthInput?>
    suspend fun current(): BirthInput?
    suspend fun saveSolar(date: LocalDate)
    suspend fun saveLunarYear(year: Int)
}

class DataStoreBirthProfile(
    private val store: DataStore<Preferences>
) : BirthProfileStore {
    private val kindKey = stringPreferencesKey("birth_kind")
    private val solarEpochDayKey = longPreferencesKey("birth_solar_epoch_day")
    private val lunarYearKey = intPreferencesKey("birth_lunar_year")

    override val profile: Flow<BirthInput?> = store.data.map { preferences ->
        when (preferences[kindKey]) {
            "solar" -> preferences[solarEpochDayKey]?.let { BirthInput.Solar(LocalDate.ofEpochDay(it)) }
            "lunar" -> preferences[lunarYearKey]?.let { BirthInput.LunarYear(it) }
            else -> null
        }
    }

    override suspend fun current(): BirthInput? = profile.first()

    override suspend fun saveSolar(date: LocalDate) {
        store.edit {
            it[kindKey] = "solar"
            it[solarEpochDayKey] = date.toEpochDay()
            it.remove(lunarYearKey)
        }
    }

    override suspend fun saveLunarYear(year: Int) {
        store.edit {
            it[kindKey] = "lunar"
            it[lunarYearKey] = year
            it.remove(solarEpochDayKey)
        }
    }
}
