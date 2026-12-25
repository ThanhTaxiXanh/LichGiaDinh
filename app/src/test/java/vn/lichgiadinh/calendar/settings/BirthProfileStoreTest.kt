package vn.lichgiadinh.calendar.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import vn.lichgiadinh.astrology.BirthInput

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BirthProfileStoreTest {
    private val context get() = RuntimeEnvironment.getApplication()

    @Test
    fun solarAndLunarBirthProfilesPersistAcrossNewDataStoreInstance() = runBlocking {
        val solarFile = File(context.filesDir, "test-birth-solar-${System.nanoTime()}.preferences_pb")
        val solarScope1 = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val store = DataStoreBirthProfile(
                PreferenceDataStoreFactory.create(scope = solarScope1, produceFile = { solarFile })
            )
            assertEquals(null, store.current())
            store.saveSolar(LocalDate.of(2025, 1, 29))
            assertEquals(BirthInput.Solar(LocalDate.of(2025, 1, 29)), store.current())
        } finally {
            solarScope1.coroutineContext[Job]?.cancelAndJoin()
        }
        val solarScope2 = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val restored = DataStoreBirthProfile(
                PreferenceDataStoreFactory.create(scope = solarScope2, produceFile = { solarFile })
            )
            assertEquals(BirthInput.Solar(LocalDate.of(2025, 1, 29)), restored.current())
        } finally {
            solarScope2.coroutineContext[Job]?.cancelAndJoin()
            solarFile.delete()
        }

        val lunarFile = File(context.filesDir, "test-birth-lunar-${System.nanoTime()}.preferences_pb")
        val lunarScope1 = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val store = DataStoreBirthProfile(
                PreferenceDataStoreFactory.create(scope = lunarScope1, produceFile = { lunarFile })
            )
            store.saveLunarYear(1990)
            assertEquals(BirthInput.LunarYear(1990), store.current())
        } finally {
            lunarScope1.coroutineContext[Job]?.cancelAndJoin()
        }
        val lunarScope2 = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val restored = DataStoreBirthProfile(
                PreferenceDataStoreFactory.create(scope = lunarScope2, produceFile = { lunarFile })
            )
            assertEquals(BirthInput.LunarYear(1990), restored.current())
        } finally {
            lunarScope2.coroutineContext[Job]?.cancelAndJoin()
            lunarFile.delete()
        }
    }
}
