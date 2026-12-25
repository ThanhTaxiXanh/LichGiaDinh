package vn.lichgiadinh.calendar.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.time.ZoneId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import vn.lichgiadinh.calendar.AppPalette
import vn.lichgiadinh.calendar.AppThemeMode
import vn.lichgiadinh.calendar.notifications.ReminderScheduler
import vn.lichgiadinh.calendar.notifications.ReminderSettingsStore

data class SettingsUiState(
    val loading: Boolean = true,
    val timeMinutes: Int = 8 * 60,
    val remindFirstDay: Boolean = false,
    val remindFullMoon: Boolean = false,
    val remindNewYearEve: Boolean = false,
    val appSettings: AppSettings = AppSettings(),
    val message: String? = null
)

class SettingsViewModel(
    private val reminderStore: ReminderSettingsStore,
    private val scheduler: ReminderScheduler,
    private val appSettingsStore: AppSettingsStore,
    private val clock: ZoneAwareClock? = null
) : ViewModel() {
    private val current = MutableStateFlow(SettingsUiState())
    val state = current.asStateFlow()
    private var remindersLoaded = false
    private var appLoaded = false

    init {
        viewModelScope.launch {
            reminderStore.settings
                .catch { error ->
                    if (error is CancellationException) throw error
                    remindersLoaded = true
                    current.update {
                        it.copy(
                            loading = !(remindersLoaded && appLoaded),
                            message = "Không đọc được cài đặt nhắc trên máy."
                        )
                    }
                }
                .collect { settings ->
                    remindersLoaded = true
                    current.update {
                        it.copy(
                            loading = !(remindersLoaded && appLoaded),
                            timeMinutes = settings.timeMinutes,
                            remindFirstDay = settings.remindFirstDay,
                            remindFullMoon = settings.remindFullMoon,
                            remindNewYearEve = settings.remindNewYearEve
                        )
                    }
                }
        }
        viewModelScope.launch {
            appSettingsStore.settings
                .catch { error ->
                    if (error is CancellationException) throw error
                    appLoaded = true
                    current.update {
                        it.copy(
                            loading = !(remindersLoaded && appLoaded),
                            message = "Không đọc được cài đặt giao diện và lịch trên máy."
                        )
                    }
                }
                .collect { settings ->
                    appLoaded = true
                    clock?.setZone(settings.zoneId())
                    current.update {
                        it.copy(
                            loading = !(remindersLoaded && appLoaded),
                            appSettings = settings
                        )
                    }
                }
        }
    }

    fun setTime(hour: Int, minute: Int) {
        if (hour !in 0..23 || minute !in 0..59) {
            current.update { it.copy(message = "Giờ phải từ 0 đến 23 và phút từ 0 đến 59.") }
            return
        }
        persist { reminderStore.setTime(hour, minute) }
    }

    fun setFirstDay(enabled: Boolean) = persist { reminderStore.setFirstDay(enabled) }

    fun setFullMoon(enabled: Boolean) = persist { reminderStore.setFullMoon(enabled) }

    fun setNewYearEve(enabled: Boolean) = persist { reminderStore.setNewYearEve(enabled) }

    fun setPalette(value: AppPalette) = persistApp { appSettingsStore.setPalette(value) }

    fun setThemeMode(value: AppThemeMode) = persistApp { appSettingsStore.setThemeMode(value) }

    fun setLunarMonthStyle(value: LunarMonthStyle) = persistApp {
        appSettingsStore.setLunarMonthStyle(value)
    }

    fun setWeekStart(value: WeekStart) = persistApp { appSettingsStore.setWeekStart(value) }

    fun setLanguage(value: AppLanguage) = persistApp { appSettingsStore.setLanguage(value) }

    fun setStartTab(value: StartTab) = persistApp { appSettingsStore.setStartTab(value) }

    fun setTimezone(value: CalendarTimezone) {
        viewModelScope.launch {
            try {
                appSettingsStore.setTimezone(value)
                val zone = if (value == CalendarTimezone.SYSTEM) ZoneId.systemDefault() else ZoneId.of(value.id)
                clock?.setZone(zone)
                scheduler.rescheduleAll()
                current.update { it.copy(message = null) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                current.update { it.copy(message = "Chưa lưu được múi giờ lịch. Thử lại.") }
            }
        }
    }

    private fun persist(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
                scheduler.rescheduleAll()
                current.update { it.copy(message = null) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                current.update { it.copy(message = "Chưa lưu được cài đặt nhắc. Thử lại.") }
            }
        }
    }

    private fun persistApp(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
                current.update { it.copy(message = null) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                current.update { it.copy(message = "Chưa lưu được cài đặt. Thử lại.") }
            }
        }
    }
}
