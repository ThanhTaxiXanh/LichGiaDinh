package vn.lichgiadinh.calendar.updates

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
import vn.lichgiadinh.calendar.settings.AppSettingsStore

data class UpdateUiState(
    val currentVersionName: String = "",
    val currentVersionCode: Long = 0L,
    val autoUpdate: Boolean = false,
    val checking: Boolean = false,
    val downloading: Boolean = false,
    val release: UpdateRelease? = null,
    val downloaded: Boolean = false,
    val message: String? = null,
    val error: String? = null
) {
    val busy: Boolean get() = checking || downloading
}

class UpdateViewModel(
    private val repository: UpdateRepository,
    private val settingsStore: AppSettingsStore,
    private val installer: UpdateInstaller,
    private val scheduleChecker: (Boolean) -> Unit = {},
    private val notifyReady: (UpdateRelease) -> Boolean = { false }
) : ViewModel() {
    private val current = MutableStateFlow(UpdateUiState())
    val state = current.asStateFlow()
    private var lastAutoCheckDay: LocalDate? = null
    private var pendingInstall = false

    init {
        val (name, code) = repository.currentVersion()
        current.update { it.copy(currentVersionName = name, currentVersionCode = code) }
        viewModelScope.launch {
            settingsStore.settings
                .catch { error ->
                    if (error is CancellationException) throw error
                }
                .collect { settings ->
                    current.update { it.copy(autoUpdate = settings.autoUpdate) }
                    scheduleChecker(settings.autoUpdate)
                    if (settings.autoUpdate) autoCheckIfNeeded()
                }
        }
    }

    fun onAppForeground() {
        if (current.value.autoUpdate) autoCheckIfNeeded()
    }

    fun setAutoUpdate(enabled: Boolean) {
        viewModelScope.launch {
            try {
                settingsStore.setAutoUpdate(enabled)
                current.update { it.copy(error = null) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                current.update { it.copy(error = "Chưa lưu được cài đặt tự động cập nhật.") }
            }
        }
    }

    private fun autoCheckIfNeeded() {
        val state = current.value
        if (state.busy) return
        if (state.downloaded && state.release != null) {
            notifyReady(state.release)
            return
        }
        val today = LocalDate.now()
        if (lastAutoCheckDay == today) return
        lastAutoCheckDay = today
        check(auto = true)
    }

    fun check() = check(auto = false)

    private fun check(auto: Boolean) {
        val state = current.value
        if (state.busy) return
        viewModelScope.launch {
            current.update {
                it.copy(
                    checking = true,
                    message = null,
                    error = null,
                    release = if (auto) it.release else null,
                    downloaded = if (auto) it.downloaded else false
                )
            }
            when (val result = repository.check(state.currentVersionName, state.currentVersionCode)) {
                is UpdateCheckResult.UpToDate -> current.update {
                    pendingInstall = false
                    it.copy(
                        checking = false,
                        release = null,
                        downloaded = false,
                        message = "Bạn đang dùng bản mới nhất (${it.currentVersionName})."
                    )
                }
                is UpdateCheckResult.Failed -> current.update {
                    pendingInstall = false
                    it.copy(checking = false, error = result.message)
                }
                is UpdateCheckResult.Available -> {
                    val file = repository.downloadedFile(result.release)
                    current.update {
                        it.copy(
                            checking = false,
                            release = result.release,
                            downloaded = file != null,
                            message = if (file != null) "Bản cập nhật đã được tải sẵn sàng." else null
                        )
                    }
                    if (pendingInstall) {
                        if (file != null) {
                            pendingInstall = false
                            installDownloaded()
                        } else {
                            download(result.release, auto = true)
                        }
                    } else if (auto) {
                        if (file == null) {
                            download(result.release, auto = true)
                        } else {
                            notifyReady(result.release)
                        }
                    }
                }
            }
        }
    }

    fun downloadAndInstall() {
        val release = current.value.release ?: return
        if (current.value.downloaded) {
            installDownloaded()
            return
        }
        viewModelScope.launch { download(release, auto = false) }
    }

    private fun download(release: UpdateRelease, auto: Boolean) {
        if (current.value.downloading) return
        viewModelScope.launch {
            current.update { it.copy(downloading = true, message = null, error = null) }
            try {
                repository.download(release)
                current.update {
                    it.copy(
                        downloading = false,
                        downloaded = true,
                        message = "Đã tải bản ${release.versionName}."
                    )
                }
                if (pendingInstall) {
                    pendingInstall = false
                    installDownloaded()
                } else if (auto) {
                    notifyReady(release)
                } else {
                    installDownloaded()
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: UpdateVerificationException) {
                current.update {
                    it.copy(
                        downloading = false,
                        error = error.message ?: "Tệp cập nhật không khớp chữ ký ứng dụng."
                    )
                }
            } catch (_: Exception) {
                current.update {
                    it.copy(
                        downloading = false,
                        error = "Không tải được bản cập nhật. Kiểm tra mạng và thử lại."
                    )
                }
            }
        }
    }

    fun installDownloaded() {
        val release = current.value.release
        if (release == null) {
            pendingInstall = true
            if (!current.value.busy) check(auto = true)
            return
        }
        val file = repository.downloadedFile(release)
        if (file == null) {
            current.update {
                it.copy(
                    downloaded = false,
                    error = "Tệp cập nhật chưa sẵn sàng hoặc không hợp lệ. Hãy tải lại."
                )
            }
            return
        }
        if (!installer.canInstall()) {
            installer.openPermissionSettings()
            current.update {
                it.copy(
                    error = null,
                    message = "Cho phép Lịch Gia Đình cài đặt ứng dụng từ nguồn này, rồi bấm Cài đặt lại."
                )
            }
            return
        }
        val started = installer.install(file)
        current.update {
            it.copy(
                message = if (started) "Đang mở trình cài đặt bản ${release.versionName}…" else it.message,
                error = if (started) null else "Không mở được trình cài đặt. Thử lại."
            )
        }
    }
}
