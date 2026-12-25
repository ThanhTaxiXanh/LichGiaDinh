package vn.lichgiadinh.calendar.prayers

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import java.io.File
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PrayerStoreTest {
    private val context get() = RuntimeEnvironment.getApplication()

    @Test
    fun prayerProfilePersistsAcrossNewDataStoreInstance() = runBlocking {
        val file = File(context.filesDir, "test-prayer-${System.nanoTime()}.preferences_pb")
        val scope1 = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val store = DataStorePrayerStore(
                PreferenceDataStoreFactory.create(scope = scope1, produceFile = { file })
            )
            assertEquals(PrayerProfile(), store.current())
            store.save(PrayerProfile(hostName = "  Nguyễn Văn A  ", address = "  Xã B, huyện C  "))
            assertEquals(PrayerProfile("Nguyễn Văn A", "Xã B, huyện C"), store.current())
            store.save(PrayerProfile(hostName = "Trần B", address = ""))
            assertEquals(PrayerProfile("Trần B", ""), store.current())
        } finally {
            scope1.coroutineContext[Job]?.cancelAndJoin()
        }
        val scope2 = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val restored = DataStorePrayerStore(
                PreferenceDataStoreFactory.create(scope = scope2, produceFile = { file })
            )
            assertEquals(PrayerProfile("Trần B", ""), restored.current())
        } finally {
            scope2.coroutineContext[Job]?.cancelAndJoin()
            file.delete()
        }
    }
}
