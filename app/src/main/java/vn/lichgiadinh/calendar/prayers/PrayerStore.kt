package vn.lichgiadinh.calendar.prayers

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.prayerDataStore by preferencesDataStore("prayer")

interface PrayerStore {
    val profile: Flow<PrayerProfile>
    suspend fun current(): PrayerProfile
    suspend fun save(profile: PrayerProfile)
}

class DataStorePrayerStore(
    private val store: DataStore<Preferences>
) : PrayerStore {
    private val hostNameKey = stringPreferencesKey("host_name")
    private val addressKey = stringPreferencesKey("address")

    override val profile: Flow<PrayerProfile> = store.data.map { preferences ->
        PrayerProfile(
            hostName = preferences[hostNameKey].orEmpty(),
            address = preferences[addressKey].orEmpty()
        )
    }

    override suspend fun current(): PrayerProfile = profile.first()

    override suspend fun save(profile: PrayerProfile) {
        store.edit {
            it[hostNameKey] = profile.hostName.trim()
            it[addressKey] = profile.address.trim()
        }
    }
}
