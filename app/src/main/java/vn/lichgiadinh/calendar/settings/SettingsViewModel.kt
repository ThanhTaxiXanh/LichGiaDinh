package vn.lichgiadinh.calendar.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import vn.lichgiadinh.calendar.notifications.ReminderScheduler
import vn.lichgiadinh.calendar.notifications.ReminderSettingsStore

data class SettingsUiState(
    val loading: Boolean = true,
    val timeMinutes: Int = 8 * 60,
    val remindFirstDay: Boolean = false,
    val remindFullMoon: Boolean = false,
    val remindNewYearEve: Boolean = false,
    val message: String? = null
)

class SettingsViewModel(
    private val store: ReminderSettingsStore,
    private val scheduler: ReminderScheduler
) : ViewModel() {
    private val current = MutableStateFlow(SettingsUiState())
    val state = current.asStateFlow()

    init {
        viewModelScope.launch {
            store.settings
                .catch { error ->
                    if (error is CancellationException) throw error
                    current.update {
                        it.copy(
                            loading = false,
                            message = "Không đọc được cài đặt nhắc trên máy."
                        )
                    }
                }
                .collect { settings ->
                    current.update {
                        it.copy(
                            loading = false,
                            timeMinutes = settings.timeMinutes,
                            remindFirstDay = settings.remindFirstDay,
                            remindFullMoon = settings.remindFullMoon,
                            remindNewYearEve = settings.remindNewYearEve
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
        persist { store.setTime(hour, minute) }
    }

    fun setFirstDay(enabled: Boolean) = persist { store.setFirstDay(enabled) }

    fun setFullMoon(enabled: Boolean) = persist { store.setFullMoon(enabled) }

    fun setNewYearEve(enabled: Boolean) = persist { store.setNewYearEve(enabled) }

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
}
