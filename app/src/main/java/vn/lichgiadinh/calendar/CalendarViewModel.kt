package vn.lichgiadinh.calendar

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal data class CalendarUiState(
    val page: CalendarPage? = null,
    val fallback: Boolean = false,
    val saveFailed: Boolean = false,
    val loadFailed: Boolean = false
)

class CalendarViewModel(
    private val repository: CalendarRepository,
    private val saved: SavedStateHandle
) : ViewModel() {
    private val current = MutableStateFlow(CalendarUiState())
    internal val state = current.asStateFlow()
    private var holidays = bundledHolidays
    private fun today() = LocalDate.now(repository.clock).inRange()
    private var observed = today()
    private var selection = observed
    private var render: Job? = null
    private var write: Job? = null

    init {
        viewModelScope.launch {
            holidays = try {
                repository.holidays()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                current.update { it.copy(fallback = true) }
                bundledHolidays
            }
            val restored = saved.get<Long>("day") ?: repository.restore(observed)
            selection = restored?.takeIf { it in firstDay.toEpochDay()..lastDay.toEpochDay() }
                ?.let(LocalDate::ofEpochDay) ?: observed
            refresh()
            show()
            while (isActive) {
                delay(30_000)
                refresh()
            }
        }
    }

    fun refresh() {
        val now = today()
        if (now == observed) return
        val followsToday = selection == observed
        observed = now
        select(if (followsToday) now else selection)
    }

    fun select(day: LocalDate) {
        selection = day.inRange()
        saved["day"] = selection.toEpochDay()
        val value = selection
        val opened = observed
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

    fun returnToday() = select(today())

    fun step(days: Long) = select(selection.plusDays(days))

    fun show() {
        render?.cancel()
        val date = selection
        val now = observed
        render = viewModelScope.launch {
            try {
                val page = withContext(Dispatchers.Default) { CalendarPage(now, date, holidays) }
                current.update { it.copy(page = page, loadFailed = false) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: RuntimeException) {
                current.update { it.copy(loadFailed = true) }
            }
        }
    }
}
