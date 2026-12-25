package vn.lichgiadinh.calendar.settings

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
import vn.lichgiadinh.calendar.AppPalette
import vn.lichgiadinh.calendar.AppThemeMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppSettingsStoreTest {
    private val context get() = RuntimeEnvironment.getApplication()

    @Test
    fun appSettingsDefaultsAndChangesSurviveNewDataStoreInstance() = runBlocking {
        val file = File(context.filesDir, "test-settings-${System.nanoTime()}.preferences_pb")
        val firstScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val store = DataStoreAppSettings(
                PreferenceDataStoreFactory.create(scope = firstScope, produceFile = { file })
            )
            assertEquals(AppSettings(), store.current())
            store.setPalette(AppPalette.DO_SON)
            store.setThemeMode(AppThemeMode.DARK)
            store.setLunarMonthStyle(LunarMonthStyle.TRADITIONAL)
            store.setWeekStart(WeekStart.SUNDAY)
            store.setTimezone(CalendarTimezone.SYSTEM)
            store.setLanguage(AppLanguage.ENGLISH)
            store.setStartTab(StartTab.CALENDAR)
            store.setAutoUpdate(true)
            val saved = store.current()
            assertEquals(AppPalette.DO_SON, saved.palette)
            assertEquals(AppThemeMode.DARK, saved.themeMode)
            assertEquals(LunarMonthStyle.TRADITIONAL, saved.lunarMonthStyle)
            assertEquals(WeekStart.SUNDAY, saved.weekStart)
            assertEquals(CalendarTimezone.SYSTEM, saved.timezone)
            assertEquals(AppLanguage.ENGLISH, saved.language)
            assertEquals(StartTab.CALENDAR, saved.startTab)
            assertEquals(true, saved.autoUpdate)
        } finally {
            firstScope.coroutineContext[Job]?.cancelAndJoin()
        }

        val secondScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val restoredStore = DataStoreAppSettings(
                PreferenceDataStoreFactory.create(scope = secondScope, produceFile = { file })
            )
            val restored = restoredStore.current()
            assertEquals(AppPalette.DO_SON, restored.palette)
            assertEquals(AppThemeMode.DARK, restored.themeMode)
            assertEquals(LunarMonthStyle.TRADITIONAL, restored.lunarMonthStyle)
            assertEquals(WeekStart.SUNDAY, restored.weekStart)
            assertEquals(CalendarTimezone.SYSTEM, restored.timezone)
            assertEquals(AppLanguage.ENGLISH, restored.language)
            assertEquals(StartTab.CALENDAR, restored.startTab)
            assertEquals(true, restored.autoUpdate)
        } finally {
            secondScope.coroutineContext[Job]?.cancelAndJoin()
            file.delete()
        }
    }

    @Test
    fun allPalettesAreNamedAndHaveDistinctLightAndDarkColors() {
        val palettes = AppPalette.entries
        assertEquals(8, palettes.size)
        assertEquals(8, palettes.map { it.label }.toSet().size)
        assertEquals(8, palettes.map { it.lightPrimary }.toSet().size)
        assertEquals(8, palettes.map { it.darkPrimary }.toSet().size)
        assertEquals("Xanh ngọc", AppPalette.XANH_NGOC.label)
        assertEquals(CalendarTimezone.VIETNAM.id, AppSettings().zoneId().id)
    }
}
