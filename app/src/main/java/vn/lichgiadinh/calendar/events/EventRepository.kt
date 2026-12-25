package vn.lichgiadinh.calendar.events

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import java.time.Clock
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val note: String,
    val lunar: Boolean,
    val year: Int,
    val month: Int,
    val day: Int,
    val leap: Boolean,
    val repeatRule: String,
    val reminderDaysBefore: Int? = null
)

@Dao
interface EventDao {
    @Query("SELECT * FROM events ORDER BY year, month, day, id")
    fun observeAll(): Flow<List<EventEntity>>

    @Query("SELECT * FROM events ORDER BY year, month, day, id")
    suspend fun all(): List<EventEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(event: EventEntity): Long

    @Update
    suspend fun update(event: EventEntity)

    @Query("DELETE FROM events WHERE id = :id")
    suspend fun delete(id: Long)
}

class EventRepository(
    private val dao: EventDao,
    private val clock: Clock
) {
    val events: Flow<List<Event>> = dao.observeAll().map { rows -> rows.map(EventEntity::toEvent) }

    suspend fun all(): List<Event> = dao.all().map(EventEntity::toEvent)

    suspend fun save(event: Event): Long {
        require(EventEngine.baseSolarDate(event) != null) { "Ngày sự kiện không hợp lệ" }
        val entity = event.toEntity()
        return if (event.id == 0L) {
            dao.insert(entity)
        } else {
            dao.update(entity)
            event.id
        }
    }

    suspend fun delete(id: Long) = dao.delete(id)

    fun today(): LocalDate = LocalDate.now(clock)
}

private fun EventEntity.toEvent(): Event = Event(
    id = id,
    title = title,
    note = note,
    calendar = if (lunar) EventCalendar.LUNAR else EventCalendar.SOLAR,
    year = year,
    month = month,
    day = day,
    leap = leap,
    repeat = runCatching { EventRepeat.valueOf(repeatRule) }.getOrDefault(EventRepeat.NONE),
    reminderDaysBefore = reminderDaysBefore
)

private fun Event.toEntity(): EventEntity = EventEntity(
    id = id,
    title = title,
    note = note,
    lunar = calendar == EventCalendar.LUNAR,
    year = year,
    month = month,
    day = day,
    leap = leap,
    repeatRule = repeat.name,
    reminderDaysBefore = reminderDaysBefore
)
