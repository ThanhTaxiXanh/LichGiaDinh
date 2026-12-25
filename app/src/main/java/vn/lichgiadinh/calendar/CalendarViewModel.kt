package vn.lichgiadinh.calendar

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import vn.lichgiadinh.calendar.events.Event
import vn.lichgiadinh.calendar.events.EventRepository
import vn.lichgiadinh.calendar.settings.AppSettings
import vn.lichgiadinh.calendar.settings.AppSettingsStore
import vn.lichgiadinh.calendar.settings.ZoneAwareClock

internal data class CalendarUiState(
    val page: CalendarPage? = null,
    val fallback: Boolean = false,
    val saveFailed: Boolean = false,
    val loadFailed: Boolean = false,
    val eventsFailed: Boolean = false
)

class CalendarViewModel(
    private val repository: CalendarRepository,
    private val saved: SavedStateHandle,
    private val eventRepository: EventRepository,
    private val appSettingsStore: AppSettingsStore
) : ViewModel() {
    private val current = MutableStateFlow(CalendarUiState())
    internal val state = current.asStateFlow()
    private var holidays = bundledHolidays
    private var events: List<Event> = emptyList()
    private var appSettings = AppSettings()
    private fun minute() = LocalDateTime.now(repository.clock).truncatedTo(ChronoUnit.MINUTES)
    private var observed = minute()
    private var selection = observed.toLocalDate().inRange()
    private var pendingOpen: LocalDate? = null
    private var ready = false
    private var render: Job? = null
    private var write: Job? = null

    init {
        viewModelScope.launch {
            eventRepository.events
                .catch { error ->
                    if (error is CancellationException) throw error
                    current.update { it.copy(eventsFailed = true) }
                    show()
                }
                .collect { list ->
                    events = list
                    current.update { it.copy(eventsFailed = false) }
                    show()
                }
        }
        viewModelScope.launch {
            appSettingsStore.settings
                .catch { error ->
                    if (error is CancellationException) throw error
                }
                .collect { settings ->
                    appSettings = settings
                    (repository.clock as? ZoneAwareClock)?.setZone(settings.zoneId())
                    refresh()
                    show()
                }
        }
        viewModelScope.launch {
            holidays = try {
                repository.holidays()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                current.update { it.copy(fallback = true) }
                bundledHolidays
            }
            val today = observed.toLocalDate().inRange()
            val restored = saved.get<Long>("day") ?: repository.restore(today)
            val widgetDay = pendingOpen
            pendingOpen = null
            selection = widgetDay ?: restored?.takeIf { it in firstDay.toEpochDay()..lastDay.toEpochDay() }
                ?.let(LocalDate::ofEpochDay) ?: today
            ready = true
            show()
            while (isActive) {
                refresh()
                delay(60_000L - Math.floorMod(repository.clock.millis(), 60_000L))
            }
        }
    }

    fun refresh() {
        val now = minute()
        if (now == observed) return
        val previous = observed.toLocalDate().inRange()
        val today = now.toLocalDate().inRange()
        observed = now
        if (previous != today) {
            select(selectionAfterMidnight(selection, previous, today))
        } else if (selection == today) {
            show()
        }
    }

    fun select(day: LocalDate) {
        selection = day.inRange()
        saved["day"] = selection.toEpochDay()
        val value = selection
        val opened = observed.toLocalDate().inRange()
        write?.cancel()
        write = viewModelScope.launch {
            try {
                repository.save(value, opened)
                current.update { it.copy(saveFailed = false) }
            } catch (_: IOException) {
                current.update { it.copy(saveFailed = true) }
            }
        }
        show()
    }

    fun returnToday() = select(minute().toLocalDate())

    fun openExternal(day: LocalDate) {
        val target = day.inRange()
        if (ready) {
            select(target)
        } else {
            pendingOpen = target
        }
    }

    fun step(days: Long) = select(selection.plusDays(days))

    fun show() {
        render?.cancel()
        val date = selection
        val now = observed
        render = viewModelScope.launch {
            try {
                val page = withContext(Dispatchers.Default) {
                    CalendarPage(
                        today = now.toLocalDate().inRange(),
                        selected = date,
                        holidays = holidays,
                        clockTime = now.toLocalTime(),
                        events = events,
                        weekStart = appSettings.weekStart,
                        lunarMonthStyle = appSettings.lunarMonthStyle
                    )
                }
                current.update { it.copy(page = page, loadFailed = false) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: RuntimeException) {
                current.update { it.copy(loadFailed = true) }
            }
        }
    }
}
