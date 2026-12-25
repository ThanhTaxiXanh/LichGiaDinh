package vn.lichgiadinh.calendar.updates

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import vn.lichgiadinh.calendar.settings.uiText

data class UpdateActions(
    val onCheck: () -> Unit = {},
    val onDownload: () -> Unit = {},
    val onInstall: () -> Unit = {},
    val onAutoUpdate: (Boolean) -> Unit = {}
)

@Composable
internal fun UpdateSection(state: UpdateUiState, actions: UpdateActions) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    if (state.currentVersionName.isNotBlank()) {
        Text(
            uiText(
                "Phiên bản hiện tại: ${state.currentVersionName} (build ${state.currentVersionCode})",
                "Current version: ${state.currentVersionName} (build ${state.currentVersionCode})"
            ),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
    }
    Row(
        Modifier.fillMaxWidth()
            .testTag("settings-auto-update")
            .toggleable(
                value = state.autoUpdate,
                role = Role.Switch,
                onValueChange = actions.onAutoUpdate
            )
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).padding(end = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                uiText("Tự động cập nhật", "Automatic updates"),
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                uiText(
                    "Kiểm tra khi mở ứng dụng và mỗi ngày; tự tải bản mới và thông báo để bạn xác nhận cài đặt.",
                    "Checks on app open and daily; downloads new versions and notifies you to confirm installation."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
        Switch(checked = state.autoUpdate, onCheckedChange = null)
    }
    Button(
        onClick = actions.onCheck,
        enabled = !state.busy,
        modifier = Modifier.fillMaxWidth().testTag("settings-update-check")
    ) { Text(uiText("Kiểm tra cập nhật", "Check for updates")) }
    if (state.checking) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(8.dp))
            Text(uiText("Đang kiểm tra cập nhật…", "Checking for updates…"), style = MaterialTheme.typography.bodyMedium)
        }
    }
    if (state.downloading) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(8.dp))
            Text(uiText("Đang tải bản cập nhật…", "Downloading update…"), style = MaterialTheme.typography.bodyMedium)
        }
    }
    state.release?.let { release ->
        Text(
            uiText(
                "Có bản mới: ${release.versionName} (build ${release.versionCode})",
                "New version available: ${release.versionName} (build ${release.versionCode})"
            ),
            style = MaterialTheme.typography.titleMedium,
            color = colors.primary
        )
        if (release.notes.isNotBlank()) {
            Text(
                release.notes.lineSequence().take(6).joinToString("\n"),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
        if (state.downloaded) {
            Text(
                uiText("Bản cập nhật đã được tải và kiểm tra.", "Update downloaded and verified."),
                style = MaterialTheme.typography.bodySmall,
                color = colors.primary
            )
            Button(
                onClick = actions.onInstall,
                enabled = !state.busy,
                modifier = Modifier.fillMaxWidth().testTag("settings-update-install")
            ) { Text(uiText("Cài đặt bản cập nhật", "Install update")) }
        } else {
            Button(
                onClick = actions.onDownload,
                enabled = !state.busy,
                modifier = Modifier.fillMaxWidth().testTag("settings-update-download")
            ) { Text(uiText("Tải và cập nhật", "Download and update")) }
        }
    }
    state.message?.let {
        Text(it, style = MaterialTheme.typography.bodyMedium, color = colors.primary)
    }
    state.error?.let {
        Text(it, style = MaterialTheme.typography.bodyMedium, color = colors.error)
    }
    Text(
        uiText(
            "Bản cập nhật được tải từ GitHub Releases của dự án (không gửi dữ liệu cá nhân). Android có thể hỏi quyền cài đặt từ nguồn này và luôn hỏi xác nhận trước khi cài bản mới.",
            "Updates are downloaded from the project's GitHub Releases (no personal data sent). Android may ask to allow installing from this source and always asks for confirmation before installing."
        ),
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant
    )
    }
}
