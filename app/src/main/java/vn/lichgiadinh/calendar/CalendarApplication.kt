package vn.lichgiadinh.calendar

import android.app.Application
import androidx.room.Room
import java.time.Clock
import java.time.ZoneOffset

class CalendarApplication : Application() {
    val repository: CalendarRepository by lazy {
        val db = Room.databaseBuilder(this, CalendarDatabase::class.java, "calendar.db").build()
        CalendarRepository(db.holidays(), calendarStore, Clock.system(ZoneOffset.ofHours(7)))
    }
}
