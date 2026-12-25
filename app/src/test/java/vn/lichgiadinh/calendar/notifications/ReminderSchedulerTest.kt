package vn.lichgiadinh.calendar.notifications

import androidx.room.Room
import java.time.Clock
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import vn.lichgiadinh.calendar.CalendarDatabase
import vn.lichgiadinh.calendar.MIGRATION_1_2
import vn.lichgiadinh.calendar.MIGRATION_2_3
import vn.lichgiadinh.calendar.MIGRATION_3_4
import vn.lichgiadinh.calendar.events.Event
import vn.lichgiadinh.calendar.events.EventCalendar
import vn.lichgiadinh.calendar.events.EventRepository

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ReminderSchedulerTest {
    private val databaseName = "reminder-scheduler-test.db"
    private val context get() = RuntimeEnvironment.getApplication()
    private var database: CalendarDatabase? = null
    private val clock = Clock.fixed(Instant.parse("2026-12-20T01:00:00Z"), ZoneOffset.UTC)

    @Before
    fun setUp() {
        context.deleteDatabase(databaseName)
    }

    @After
    fun tearDown() {
        database?.close()
        context.deleteDatabase(databaseName)
    }

    private fun open(): CalendarDatabase =
        Room.databaseBuilder(context, CalendarDatabase::class.java, databaseName)
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
            .allowMainThreadQueries()
            .build()
            .also { database = it }

    @Test
    fun rescheduleRestoresFromRoomReplacesAlarmsWithoutDuplicatesAndCancelsOnDelete() = runBlocking {
        val db = open()
        val repository = EventRepository(db.events(), clock)
        val id = repository.save(
            Event(
                title = "Họp cuối năm",
                calendar = EventCalendar.SOLAR,
                year = 2026,
                month = 12,
                day = 25,
                reminderDaysBefore = 1
            )
        )
        val store = FakeSettingsStore()
        val alarms = FakeAlarmBackend(exactAllowed = true)
        val scheduler = AndroidReminderScheduler(repository, store, alarms, clock)
        scheduler.rescheduleAll()
        assertEquals(setOf("event:$id"), alarms.active.keys)
        val first = alarms.active["event:$id"]!!
        assertEquals(
            LocalDateTime.of(2026, 12, 24, 8, 0),
            Instant.ofEpochMilli(first.triggerAtMillis).atZone(VIETNAM_ZONE).toLocalDateTime()
        )
        assertEquals(setOf("event:$id"), store.current().scheduledTokens)
        assertEquals(true, alarms.exactFlags.single())

        scheduler.rescheduleAll()
        assertEquals(1, alarms.active.size)
        assertTrue(alarms.cancelled.contains("event:$id"))
        assertEquals(2, alarms.exactFlags.size)

        // A new scheduler mirrors process restart or reboot: it reads both Room and saved tokens.
        val restoredScheduler = AndroidReminderScheduler(repository, store, alarms, clock)
        restoredScheduler.rescheduleAll()
        assertEquals(1, alarms.active.size)
        assertEquals(setOf("event:$id"), store.current().scheduledTokens)

        val saved = repository.all().single()
        repository.save(saved.copy(reminderDaysBefore = 0))
        restoredScheduler.rescheduleAll()
        assertEquals(1, alarms.active.size)
        assertEquals(
            LocalDateTime.of(2026, 12, 25, 8, 0),
            Instant.ofEpochMilli(alarms.active["event:$id"]!!.triggerAtMillis).atZone(VIETNAM_ZONE).toLocalDateTime()
        )

        repository.delete(id)
        restoredScheduler.rescheduleAll()
        assertTrue(alarms.active.isEmpty())
        assertTrue(store.current().scheduledTokens.isEmpty())
    }

    @Test
    fun schedulerUsesInexactAlarmWhenExactPermissionIsNotGranted() = runBlocking {
        val db = open()
        val repository = EventRepository(db.events(), clock)
        repository.save(
            Event(
                title = "Sinh nhật",
                calendar = EventCalendar.SOLAR,
                year = 2026,
                month = 12,
                day = 28,
                reminderDaysBefore = 0
            )
        )
        val store = FakeSettingsStore()
        val alarms = FakeAlarmBackend(exactAllowed = false)
        val scheduler = AndroidReminderScheduler(repository, store, alarms, clock)
        scheduler.rescheduleAll()
        assertEquals(1, alarms.active.size)
        assertEquals(false, alarms.exactFlags.single())
        assertTrue(alarms.active.keys.single().startsWith("event:"))
    }

    @Test
    fun settingTogglesAddAndRemoveOccasionAlarmsWithoutDuplicates() = runBlocking {
        val db = open()
        val repository = EventRepository(db.events(), clock)
        val store = FakeSettingsStore(
            ReminderSettings(
                timeMinutes = 8 * 60,
                remindFirstDay = true,
                remindFullMoon = true,
                remindNewYearEve = true
            )
        )
        val alarms = FakeAlarmBackend(exactAllowed = true)
        val scheduler = AndroidReminderScheduler(repository, store, alarms, clock)
        scheduler.rescheduleAll()
        assertEquals(
            setOf(
                ReminderPlanner.TOKEN_FIRST_DAY,
                ReminderPlanner.TOKEN_FULL_MOON,
                ReminderPlanner.TOKEN_NEW_YEAR_EVE
            ),
            alarms.active.keys
        )
        assertEquals(3, store.current().scheduledTokens.size)

        store.setFirstDay(false)
        scheduler.rescheduleAll()
        assertFalse(alarms.active.containsKey(ReminderPlanner.TOKEN_FIRST_DAY))
        assertTrue(alarms.cancelled.contains(ReminderPlanner.TOKEN_FIRST_DAY))
        assertEquals(2, alarms.active.size)
        assertEquals(2, store.current().scheduledTokens.size)
    }

    private class FakeSettingsStore(initial: ReminderSettings = ReminderSettings()) : ReminderSettingsStore {
        private val flow = MutableStateFlow(initial)
        override val settings: Flow<ReminderSettings> = flow
        override suspend fun current(): ReminderSettings = flow.value
        override suspend fun saveScheduledTokens(tokens: Set<String>) {
            flow.value = flow.value.copy(scheduledTokens = tokens)
        }
        override suspend fun setTime(hour: Int, minute: Int) {
            flow.value = flow.value.copy(timeMinutes = hour * 60 + minute)
        }
        override suspend fun setFirstDay(enabled: Boolean) {
            flow.value = flow.value.copy(remindFirstDay = enabled)
        }
        override suspend fun setFullMoon(enabled: Boolean) {
            flow.value = flow.value.copy(remindFullMoon = enabled)
        }
        override suspend fun setNewYearEve(enabled: Boolean) {
            flow.value = flow.value.copy(remindNewYearEve = enabled)
        }
    }

    private class FakeAlarmBackend(var exactAllowed: Boolean) : AlarmBackend {
        val active = mutableMapOf<String, PlannedReminder>()
        val cancelled = mutableListOf<String>()
        val exactFlags = mutableListOf<Boolean>()
        override fun canScheduleExact(): Boolean = exactAllowed
        override fun schedule(reminder: PlannedReminder, exact: Boolean) {
            active[reminder.token] = reminder
            exactFlags.add(exact)
        }
        override fun cancel(token: String) {
            cancelled.add(token)
            active.remove(token)
        }
    }
}
