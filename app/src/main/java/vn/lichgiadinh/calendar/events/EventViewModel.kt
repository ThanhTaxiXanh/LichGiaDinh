package vn.lichgiadinh.calendar.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import vn.lichgiadinh.calendar.notifications.ReminderScheduler
import vn.lichgiadinh.calendar.settings.AppSettingsStore
import vn.lichgiadinh.calendar.settings.ZoneAwareClock
import vn.lichgiadinh.engine.LunarDate
import vn.lichgiadinh.engine.VietnameseCalendar

enum class EventTab { UPCOMING, PAST }

data class EventItem(
    val event: Event,
    val occurrence: EventOccurrence
)

data class EventDetailState(
    val event: Event,
    val baseSolar: LocalDate?,
    val lunar: LunarDate?,
    val next: EventOccurrence?,
    val past: Boolean
)

data class EventEditorState(
    val id: Long = 0L,
    val title: String = "",
    val note: String = "",
    val calendar: EventCalendar = EventCalendar.SOLAR,
    val year: String = "",
    val month: String = "",
    val day: String = "",
    val leap: Boolean = false,
    val leapAvailable: Boolean = false,
    val repeat: EventRepeat = EventRepeat.NONE,
    val reminderChoice: ReminderChoice = ReminderChoice.NONE,
    val customReminderDays: String = "7",
    val titleError: String? = null,
    val dateError: String? = null,
    val reminderError: String? = null,
    val preview: String? = null
) {
    fun toInput(): EventFormInput = EventFormInput(
        id = id,
        title = title,
        note = note,
        calendar = calendar,
        year = year,
        month = month,
        day = day,
        leap = leap,
        repeat = repeat,
        reminderChoice = reminderChoice,
        customReminderDays = customReminderDays
    )
}

data class EventsUiState(
    val loading: Boolean = true,
    val tab: EventTab = EventTab.UPCOMING,
    val upcoming: List<EventItem> = emptyList(),
    val past: List<EventItem> = emptyList(),
    val editor: EventEditorState? = null,
    val detail: EventDetailState? = null,
    val saving: Boolean = false,
    val message: String? = null
)

class EventViewModel(
    private val repository: EventRepository,
    private val reminders: ReminderScheduler = ReminderScheduler.NoOp,
    private val appSettingsStore: AppSettingsStore? = null,
    private val onWidgetRefresh: () -> Unit = {}
) : ViewModel() {
    private val current = MutableStateFlow(EventsUiState())
    val state = current.asStateFlow()
    private var allEvents: List<Event> = emptyList()

    init {
        if (appSettingsStore != null) {
            viewModelScope.launch {
                appSettingsStore.settings
                    .catch { error ->
                        if (error is CancellationException) throw error
                    }
                    .collect { settings ->
                        (repository.clock as? ZoneAwareClock)?.setZone(settings.zoneId())
                        refresh()
                    }
            }
        }
        viewModelScope.launch {
            repository.events
                .catch { error ->
                    if (error is CancellationException) throw error
                    current.update {
                        it.copy(
                            loading = false,
                            message = "Không đọc được sự kiện đã lưu trên máy."
                        )
                    }
                    emit(emptyList())
                }
                .collect { list ->
                    allEvents = list
                    current.update { rebuild(it, list, repository.today()) }
                }
        }
    }

    fun refresh() {
        current.update { rebuild(it, allEvents, repository.today()) }
    }

    fun selectTab(tab: EventTab) {
        current.update { it.copy(tab = tab) }
    }

    fun openNew() {
        current.update {
            it.copy(
                editor = dateEditor(repository.today(), EventCalendar.SOLAR),
                detail = null,
                message = null
            )
        }
    }

    fun openEdit(event: Event) {
        current.update {
            it.copy(
                editor = editorFor(event),
                detail = null,
                message = null
            )
        }
    }

    fun closeEditor() {
        current.update { it.copy(editor = null, saving = false, message = null) }
    }

    fun setTitle(value: String) {
        updateEditor { it.copy(title = value, titleError = null) }
    }

    fun setNote(value: String) {
        updateEditor { it.copy(note = value) }
    }

    fun setRepeat(value: EventRepeat) {
        updateEditor { it.copy(repeat = value) }
    }

    fun setReminderChoice(value: ReminderChoice) {
        updateEditor { it.copy(reminderChoice = value, reminderError = null) }
    }

    fun setCustomReminderDays(value: String) {
        updateEditor { it.copy(customReminderDays = value, reminderError = null) }
    }

    fun setDay(value: String) {
        updateEditor { deriveEditor(it.copy(day = value)) }
    }

    fun setMonth(value: String) {
        updateEditor { deriveEditor(it.copy(month = value)) }
    }

    fun setYear(value: String) {
        updateEditor { deriveEditor(it.copy(year = value)) }
    }

    fun setLeap(value: Boolean) {
        updateEditor { editor ->
            if (!editor.leapAvailable) editor else deriveEditor(editor.copy(leap = value))
        }
    }

    fun setCalendar(value: EventCalendar) {
        current.update { state ->
            val editor = state.editor ?: return@update state
            if (editor.calendar == value) return@update state
            state.copy(editor = convertEditor(editor, value, repository.today()), message = null)
        }
    }

    fun useToday() {
        current.update { state ->
            val editor = state.editor ?: return@update state
            val todayEditor = dateEditor(repository.today(), editor.calendar)
            state.copy(
                editor = todayEditor.copy(
                    id = editor.id,
                    title = editor.title,
                    note = editor.note,
                    repeat = editor.repeat,
                    reminderChoice = editor.reminderChoice,
                    customReminderDays = editor.customReminderDays
                ),
                message = null
            )
        }
    }

    fun save() {
        val editor = current.value.editor ?: return
        if (current.value.saving) return
        val result = EventEngine.validateForm(editor.toInput())
        val event = result.event
        if (event == null) {
            current.update { state ->
                state.copy(
                    editor = state.editor?.copy(
                        titleError = result.titleError,
                        dateError = result.dateError,
                        reminderError = result.reminderError
                    )
                )
            }
            return
        }
        viewModelScope.launch {
            current.update { it.copy(saving = true, message = null) }
            try {
                repository.save(event)
                val remindersOk = refreshReminders()
                runCatching { onWidgetRefresh() }
                val today = repository.today()
                val base = EventEngine.baseSolarDate(event)
                val targetTab = if (
                    event.repeat == EventRepeat.NONE && base != null && base < today
                ) EventTab.PAST else EventTab.UPCOMING
                current.update {
                    it.copy(
                        editor = null,
                        saving = false,
                        tab = targetTab,
                        message = if (remindersOk) null else "Đã lưu sự kiện nhưng chưa lập được nhắc. Kiểm tra quyền báo thức."
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                current.update {
                    it.copy(saving = false, message = "Không lưu được sự kiện. Thử lại.")
                }
            }
        }
    }

    fun openDetail(eventId: Long) {
        val state = current.value
        val event = (state.upcoming.asSequence() + state.past.asSequence())
            .firstOrNull { it.event.id == eventId }?.event ?: return
        current.update {
            it.copy(detail = detailFor(event, repository.today()), message = null)
        }
    }

    fun closeDetail() {
        current.update { it.copy(detail = null) }
    }

    fun delete(eventId: Long) {
        viewModelScope.launch {
            try {
                repository.delete(eventId)
                val remindersOk = refreshReminders()
                runCatching { onWidgetRefresh() }
                current.update {
                    it.copy(
                        detail = null,
                        message = if (remindersOk) null else "Đã xóa sự kiện nhưng chưa cập nhật được nhắc."
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                current.update { it.copy(message = "Không xóa được sự kiện. Thử lại.") }
            }
        }
    }

    private suspend fun refreshReminders(): Boolean = try {
        reminders.rescheduleAll()
        true
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        false
    }

    private fun updateEditor(transform: (EventEditorState) -> EventEditorState) {
        current.update { state ->
            val editor = state.editor ?: return@update state
            state.copy(editor = transform(editor), message = null)
        }
    }

    private fun dateEditor(today: LocalDate, calendar: EventCalendar): EventEditorState {
        val base = if (calendar == EventCalendar.SOLAR) {
            EventEditorState(
                calendar = EventCalendar.SOLAR,
                year = today.year.toString(),
                month = today.monthValue.toString(),
                day = today.dayOfMonth.toString()
            )
        } else {
            val lunar = VietnameseCalendar.solarToLunar(today)
            EventEditorState(
                calendar = EventCalendar.LUNAR,
                year = lunar.year.toString(),
                month = lunar.month.toString(),
                day = lunar.day.toString(),
                leap = lunar.leap
            )
        }
        return deriveEditor(base)
    }

    private fun editorFor(event: Event): EventEditorState {
        val choice = when (event.reminderDaysBefore) {
            null -> ReminderChoice.NONE
            0 -> ReminderChoice.ON_DAY
            1 -> ReminderChoice.ONE_DAY
            2 -> ReminderChoice.TWO_DAYS
            3 -> ReminderChoice.THREE_DAYS
            else -> ReminderChoice.CUSTOM
        }
        val customDays = event.reminderDaysBefore?.takeIf { it > 3 }?.toString() ?: "7"
        return deriveEditor(
            EventEditorState(
                id = event.id,
                title = event.title,
                note = event.note,
                calendar = event.calendar,
                year = event.year.toString(),
                month = event.month.toString(),
                day = event.day.toString(),
                leap = event.leap,
                repeat = event.repeat,
                reminderChoice = choice,
                customReminderDays = customDays
            )
        )
    }

    private fun convertEditor(
        editor: EventEditorState,
        target: EventCalendar,
        today: LocalDate
    ): EventEditorState {
        val result = EventEngine.validateForm(
            editor.toInput().copy(title = editor.title.trim().ifBlank { "Sự kiện" })
        )
        val baseSolar = result.event?.let(EventEngine::baseSolarDate)
        if (baseSolar != null) {
            return if (target == EventCalendar.SOLAR) {
                deriveEditor(
                    editor.copy(
                        calendar = EventCalendar.SOLAR,
                        year = baseSolar.year.toString(),
                        month = baseSolar.monthValue.toString(),
                        day = baseSolar.dayOfMonth.toString(),
                        leap = false
                    )
                )
            } else {
                val lunar = VietnameseCalendar.solarToLunar(baseSolar)
                deriveEditor(
                    editor.copy(
                        calendar = EventCalendar.LUNAR,
                        year = lunar.year.toString(),
                        month = lunar.month.toString(),
                        day = lunar.day.toString(),
                        leap = lunar.leap
                    )
                )
            }
        }
        val fallback = dateEditor(today, target)
        return fallback.copy(
            id = editor.id,
            title = editor.title,
            note = editor.note,
            repeat = editor.repeat,
            reminderChoice = editor.reminderChoice,
            customReminderDays = editor.customReminderDays
        )
    }

    private fun deriveEditor(editor: EventEditorState): EventEditorState {
        val available = leapAvailable(editor.calendar, editor.year, editor.month)
        val cleaned = editor.copy(
            leap = editor.leap && available,
            leapAvailable = available,
            titleError = null,
            dateError = null,
            reminderError = null
        )
        return cleaned.copy(preview = previewFor(cleaned))
    }

    private fun leapAvailable(calendar: EventCalendar, year: String, month: String): Boolean {
        if (calendar != EventCalendar.LUNAR) return false
        val y = year.trim().toIntOrNull() ?: return false
        val m = month.trim().toIntOrNull() ?: return false
        return runCatching { VietnameseCalendar.leapMonth(y) == m }.getOrDefault(false)
    }

    private fun previewFor(editor: EventEditorState): String? {
        val result = EventEngine.validateForm(editor.toInput().copy(title = "Sự kiện"))
        val event = result.event ?: return null
        val base = EventEngine.baseSolarDate(event) ?: return null
        return "Ngày dương: ${formatEventDate(base)}"
    }

    private fun rebuild(
        state: EventsUiState,
        events: List<Event>,
        today: LocalDate
    ): EventsUiState {
        val upcoming = events.mapNotNull { event ->
            EventEngine.nextOccurrence(event, today)?.let { EventItem(event, it) }
        }.sortedWith(compareBy<EventItem>({ it.occurrence.date }, { it.event.id }))
        val past = events.mapNotNull { event ->
            if (event.repeat != EventRepeat.NONE) return@mapNotNull null
            val base = EventEngine.baseSolarDate(event) ?: return@mapNotNull null
            if (base < today) EventItem(event, EventOccurrence(event, base)) else null
        }.sortedWith(
            compareByDescending<EventItem> { it.occurrence.date }.thenByDescending { it.event.id }
        )
        val detail = state.detail?.let { open ->
            events.firstOrNull { it.id == open.event.id }?.let { detailFor(it, today) }
        }
        return state.copy(
            loading = false,
            upcoming = upcoming,
            past = past,
            detail = detail
        )
    }

    private fun detailFor(event: Event, today: LocalDate): EventDetailState {
        val base = EventEngine.baseSolarDate(event)
        val lunar = base?.let { runCatching { VietnameseCalendar.solarToLunar(it) }.getOrNull() }
        val past = event.repeat == EventRepeat.NONE && base != null && base < today
        return EventDetailState(
            event = event,
            baseSolar = base,
            lunar = lunar,
            next = EventEngine.nextOccurrence(event, today),
            past = past
        )
    }
}
