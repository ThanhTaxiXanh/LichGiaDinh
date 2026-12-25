package vn.lichgiadinh.calendar.prayers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.time.Clock
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PrayerUiState(
    val loading: Boolean = true,
    val query: String = "",
    val date: LocalDate = LocalDate.now(),
    val profile: PrayerProfile = PrayerProfile(),
    val detailId: String? = null,
    val editingProfile: Boolean = false,
    val hostNameInput: String = "",
    val addressInput: String = "",
    val profileError: String? = null,
    val message: String? = null
)

class PrayerViewModel(
    private val store: PrayerStore,
    private val clock: Clock = Clock.systemDefaultZone()
) : ViewModel() {
    private val current = MutableStateFlow(PrayerUiState(date = today()))
    val state = current.asStateFlow()

    init {
        viewModelScope.launch {
            store.profile
                .catch { error ->
                    if (error is CancellationException) throw error
                    current.update {
                        it.copy(
                            loading = false,
                            message = "Không đọc được thông tin khấn trên máy."
                        )
                    }
                    emit(PrayerProfile())
                }
                .collect { profile ->
                    current.update { it.copy(loading = false, profile = profile) }
                }
        }
    }

    private fun today(): LocalDate =
        LocalDate.now(clock).coerceIn(PrayerEngine.firstDay, PrayerEngine.lastDay)

    fun open(date: LocalDate) {
        current.update {
            it.copy(
                date = PrayerEngine.personalDate(date),
                detailId = null,
                editingProfile = false,
                profileError = null,
                message = null
            )
        }
    }

    fun setDate(date: LocalDate) {
        current.update { it.copy(date = PrayerEngine.personalDate(date), detailId = null) }
    }

    fun stepDate(days: Long) {
        current.update {
            it.copy(
                date = PrayerEngine.personalDate(it.date.plusDays(days)),
                detailId = null
            )
        }
    }

    fun returnToday() {
        current.update { it.copy(date = today(), detailId = null) }
    }

    fun setQuery(query: String) {
        current.update { it.copy(query = query.take(80)) }
    }

    fun openDetail(id: String) {
        if (PrayerLibrary.byId(id) == null) return
        current.update { it.copy(detailId = id, editingProfile = false, profileError = null) }
    }

    fun closeDetail() {
        current.update { it.copy(detailId = null) }
    }

    fun openProfile() {
        current.update {
            it.copy(
                editingProfile = true,
                hostNameInput = it.profile.hostName,
                addressInput = it.profile.address,
                profileError = null
            )
        }
    }

    fun closeProfile() {
        current.update {
            it.copy(
                editingProfile = false,
                hostNameInput = it.profile.hostName,
                addressInput = it.profile.address,
                profileError = null
            )
        }
    }

    fun setHostName(value: String) {
        current.update { it.copy(hostNameInput = value.take(80), profileError = null) }
    }

    fun setAddress(value: String) {
        current.update { it.copy(addressInput = value.take(160), profileError = null) }
    }

    fun saveProfile() {
        val input = PrayerProfile(
            hostName = current.value.hostNameInput.trim(),
            address = current.value.addressInput.trim()
        )
        viewModelScope.launch {
            try {
                store.save(input)
                current.update {
                    it.copy(
                        editingProfile = false,
                        hostNameInput = input.hostName,
                        addressInput = input.address,
                        profileError = null,
                        message = null
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                current.update {
                    it.copy(profileError = "Chưa lưu được thông tin khấn. Thử lại.")
                }
            }
        }
    }
}
