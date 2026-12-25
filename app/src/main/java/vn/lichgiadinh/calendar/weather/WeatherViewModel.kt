package vn.lichgiadinh.calendar.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WeatherUiState(
    val snapshot: WeatherSnapshot? = null,
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val searching: Boolean = false,
    val locating: Boolean = false,
    val message: String? = null,
    val searchError: String? = null,
    val locationHint: String? = null,
    val offline: Boolean = false,
    val cacheWarning: Boolean = false
) {
    val busy: Boolean get() = loading || refreshing || searching || locating
}

class WeatherViewModel(
    private val repository: WeatherRepository,
    private val locationProvider: LocationProvider
) : ViewModel() {
    private val current = MutableStateFlow(WeatherUiState())
    val state = current.asStateFlow()
    private var job: Job? = null

    init {
        viewModelScope.launch {
            try {
                val snapshot = repository.cached()
                current.update { it.copy(snapshot = snapshot, loading = false) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                current.update {
                    it.copy(
                        loading = false,
                        message = "Không đọc được dữ liệu thời tiết đã lưu trên máy."
                    )
                }
            }
        }
    }

    fun refresh() {
        val snapshot = current.value.snapshot ?: return
        if (current.value.busy) return
        job?.cancel()
        job = viewModelScope.launch { fetch(snapshot.place) }
    }

    fun search(query: String) {
        val term = query.trim()
        if (term.isEmpty()) {
            current.update { it.copy(searchError = "Nhập tên địa điểm cần tìm.") }
            return
        }
        if (current.value.busy) return
        job?.cancel()
        job = viewModelScope.launch {
            current.update {
                it.copy(
                    searching = true,
                    message = null,
                    searchError = null,
                    locationHint = null,
                    offline = false
                )
            }
            try {
                val place = repository.resolvePlace(term)
                current.update { it.copy(searching = false) }
                fetch(place)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: WeatherException.PlaceNotFound) {
                current.update {
                    it.copy(
                        searching = false,
                        searchError = "Không tìm thấy địa điểm. Hãy thử tên khác."
                    )
                }
            } catch (error: WeatherException.InvalidInput) {
                current.update {
                    it.copy(
                        searching = false,
                        searchError = error.message ?: "Tên địa điểm không hợp lệ."
                    )
                }
            } catch (_: WeatherException.Network) {
                current.update {
                    it.copy(
                        searching = false,
                        offline = it.snapshot != null,
                        message = networkMessage(it.snapshot != null)
                    )
                }
            } catch (error: WeatherException) {
                current.update {
                    it.copy(
                        searching = false,
                        message = "Không tìm được địa điểm: ${error.message ?: "máy chủ báo lỗi."}"
                    )
                }
            } catch (_: Exception) {
                current.update {
                    it.copy(searching = false, message = "Không tìm được địa điểm lúc này.")
                }
            }
        }
    }

    fun useCurrentLocation() {
        if (current.value.busy) return
        job?.cancel()
        job = viewModelScope.launch {
            current.update {
                it.copy(
                    locating = true,
                    message = null,
                    searchError = null,
                    locationHint = null,
                    offline = false
                )
            }
            try {
                when (val outcome = locationProvider.currentPlace()) {
                    is LocationOutcome.Failure -> current.update {
                        it.copy(
                            locating = false,
                            locationHint = when (outcome.error) {
                                LocationError.PERMISSION_MISSING ->
                                    "Cần quyền vị trí để dùng GPS. Bạn vẫn có thể nhập tên địa điểm ở trên."
                                LocationError.UNAVAILABLE ->
                                    "Không lấy được vị trí hiện tại. Hãy bật định vị hoặc nhập tên địa điểm."
                            }
                        )
                    }
                    is LocationOutcome.Success -> {
                        current.update { it.copy(locating = false) }
                        fetch(outcome.place)
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                current.update {
                    it.copy(
                        locating = false,
                        locationHint = "Không lấy được vị trí hiện tại. Hãy nhập tên địa điểm."
                    )
                }
            }
        }
    }

    fun locationDenied() {
        current.update {
            it.copy(locationHint = "Cần quyền vị trí để dùng GPS. Bạn vẫn có thể nhập tên địa điểm ở trên.")
        }
    }

    private suspend fun fetch(place: Place) {
        current.update {
            it.copy(
                refreshing = true,
                message = null,
                cacheWarning = false,
                offline = false
            )
        }
        try {
            val result = repository.fetch(place)
            current.update {
                it.copy(
                    snapshot = result.snapshot,
                    refreshing = false,
                    offline = false,
                    message = null,
                    cacheWarning = !result.cacheSaved
                )
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: WeatherException.Network) {
            current.update {
                it.copy(
                    refreshing = false,
                    offline = it.snapshot != null,
                    message = networkMessage(it.snapshot != null)
                )
            }
        } catch (error: WeatherException) {
            current.update {
                it.copy(
                    refreshing = false,
                    message = "Không tải được thời tiết: ${error.message ?: "máy chủ báo lỗi."}"
                )
            }
        } catch (_: Exception) {
            current.update {
                it.copy(refreshing = false, message = "Không tải được thời tiết lúc này.")
            }
        }
    }

    private fun networkMessage(hasCache: Boolean): String =
        if (hasCache) {
            "Không có kết nối mạng. Đang hiển thị dữ liệu đã lưu."
        } else {
            "Không có kết nối mạng. Kiểm tra mạng và thử lại."
        }
}
