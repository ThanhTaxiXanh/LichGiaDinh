package vn.lichgiadinh.calendar.events

import androidx.room.Room
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class EventRoomTest {
    private val databaseName = "event-room-test.db"
    private val context get() = RuntimeEnvironment.getApplication()
    private var database: CalendarDatabase? = null
    private val clock = Clock.fixed(Instant.parse("2026-12-25T07:00:00Z"), ZoneOffset.UTC)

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
    fun eventSurvivesClosingAndReopeningDatabaseThenUpdatesAndDeletes() = runBlocking {
        val opened = open()
        val repository = EventRepository(opened.events(), clock)
        val id = repository.save(
            Event(
                title = "Giỗ ông",
                note = "Nhớ mua hoa",
                calendar = EventCalendar.LUNAR,
                year = 2025,
                month = 8,
                day = 15,
                repeat = EventRepeat.YEARLY,
                reminderDaysBefore = 2
            )
        )
        assertTrue(id > 0L)
        val inserted = repository.all().single()
        assertEquals(id, inserted.id)
        assertEquals(EventCalendar.LUNAR, inserted.calendar)
        assertEquals(EventRepeat.YEARLY, inserted.repeat)

        opened.close()
        val reopened = open()
        val secondRepository = EventRepository(reopened.events(), clock)
        val loaded = secondRepository.all().single()
        assertEquals("Giỗ ông", loaded.title)
        assertEquals("Nhớ mua hoa", loaded.note)
        assertEquals(15, loaded.day)
        assertEquals(8, loaded.month)
        assertEquals(2, loaded.reminderDaysBefore)

        secondRepository.save(loaded.copy(title = "Giỗ ông bà", note = "Đã sửa", reminderDaysBefore = 0))
        val updated = secondRepository.all().single()
        assertEquals("Giỗ ông bà", updated.title)
        assertEquals("Đã sửa", updated.note)
        assertEquals(0, updated.reminderDaysBefore)
        assertEquals(id, updated.id)
        assertEquals(listOf("Giỗ ông bà"), secondRepository.events.first().map { it.title })

        secondRepository.delete(id)
        assertTrue(secondRepository.all().isEmpty())
    }
}
