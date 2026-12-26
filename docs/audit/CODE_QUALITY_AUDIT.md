# Code quality audit — Lịch Gia Đình

- Ngày kiểm tra: 2026-12-25
- Commit nền: `47e946c`
- Phạm vi: kiến trúc, phân tách module, ViewModel/Compose, repository, coroutines/Flow, lỗi/trạng thái, dependency, tài liệu.

## Kiến trúc và phân tách

- Điểm tốt:
  - `calendar-engine` và `astrology-engine` là Kotlin JVM thuần, không phụ thuộc Android/Context, dùng `java.time.LocalDate`; có thể tái sử dụng cho iOS theo hợp đồng năm/tháng/ngày/cờ nhuận.
  - `app` có phân lớp tương đối rõ: `Application` là nơi duy nhất dựng Room/DataStore/repository; ViewModel nhận repository qua constructor; Composable nhận state/callback, không tự truy vấn DB.
  - Room và DataStore dùng coroutine/Flow; tính toán lịch tháng đẩy sang `Dispatchers.Default`; thao tác lưu cập nhật state và có cờ lỗi.
  - Các màn có trạng thái loading/empty/error; lỗi đọc DB có fallback danh mục ngày lễ đóng gói và thông báo; lỗi lưu ngày có cờ riêng.
  - `SavedStateHandle` lưu ngày chọn trong phiên; DataStore khôi phục qua tiến trình.
  - Không có thư viện mạng ngoài OkHttp; Open-Meteo và GitHub đều HTTPS; dùng timeout/retry có kiểm soát.

- Điểm cần lưu ý (chưa sửa hoặc đã ghi nhận):
  1. `CalendarViewModel` và `EventViewModel`/`SettingsViewModel` đều gọi `(repository.clock as? ZoneAwareClock)?.setZone(...)` khi settings phát; có một số chỗ ghi clock chồng nhau nhưng idempotent. Đã sửa thêm `ReminderScheduler` đọc lại múi giờ đã lưu khi lập lịch để bù trường hợp tiến trình khởi động lại trước khi ViewModel chạy.
  2. `CalendarApplication.updateRepository` hardcode User-Agent `LichGiaDinh/0.11.0 (Android)` và `OpenMeteoRemote` cũng hardcode; khi nâng version cần cập nhật cả hai (dễ quên). Có thể đọc từ `BuildConfig`/package về sau.
  3. `SettingsUi.versionName` fallback hardcode `"0.11.0"`; chỉ dùng khi không đọc được package info, không ảnh hưởng chức năng nhưng nên đổi thành `"?"` khi nâng version.
  4. `CalendarViewModel.select()` lưu DataStore liên tục khi người dùng vuốt/chuyển ngày, mỗi lần hủy job ghi trước; chấp nhận được nhưng có thể gây ghi nhiều; không rò rỉ vì `viewModelScope`.
  5. `PrayerViewModel` không tự cập nhật `date` khi qua nửa đêm (giữ ngày đã mở); `CalendarViewModel` có loop mỗi phút và tự qua ngày. Không phải lỗi nghiêm trọng trong luồng dự kiến.
  6. `WidgetProvider` tạo `CoroutineScope(Dispatchers.IO)` mới mỗi lần nhận broadcast, không hủy; công việc ngắn và kết thúc, nhưng nhiều broadcast dồn có thể tạo nhiều coroutine; cân nhắc scope dùng chung về sau.
  7. `BootReceiver` và `CalendarWidgetProvider` export để nhận broadcast hệ thống; nhận thêm broadcast tùy ý (ví dụ action nội bộ) không gây hại nhưng có thể siết kiểm tra action nếu cần.
  8. `CanChi.month` tính theo tháng âm (`date.year * 12 + date.month + 3`) chứ không theo 24 tiết khí; cần bộ dữ liệu độc lập để xác nhận quy tắc trường phái trước khi thay đổi. Các module đều dùng chung `CanChi`, không có công thức rời rạc giữa các màn.
  9. Bộ dữ liệu `vietnam.csv` đã mở rộng lên 47 dòng Tết 2000–2030 nhưng chưa có bộ độc lập cho toàn bộ 1900–2100, ngày sóc sát nửa đêm, mọi tháng nhuận; không nên tuyên bố chính xác toàn dải.
  10. `CalendarMigrationTest` mới kiểm tra migration bằng DB thô trên Robolectric; chưa thay thế nâng cấp thực tế trên máy.

## Dependency

- Cấu hình hiện tại: AGP 8.9.2, Kotlin 2.1.20, Gradle Wrapper 8.11.1, JDK 17, compileSdk/targetSdk 35, minSdk 26, Compose BOM 2025.04.01, Room 2.7.1, DataStore 1.1.4, OkHttp 4.12.0, kotlinx-serialization-json 1.7.3, Robolectric 4.14.1.
- Không có dependency lạ, không có thư viện dư thừa rõ ràng; `material-icons-core` được dùng; OkHttp cần cho weather/update; Robolectric dùng cho UI/Room/migration test.
- Không tự động nâng cấp thư viện trong audit (không có căn cứ/công cụ đối chiếu CVE đáng tin cậy từ môi trường này); nên chạy dependency review/audit định kỳ trên GitHub. `Security Audit` hiện chỉ kiểm tra bí mật/quyền/manifest, chưa thêm dependency-review vì rủi ro cấu hình repo; có thể bật sau.
- Không có bằng chứng xung đột phiên bản vì CI unit test/lint/assemble trước đó xanh; sẽ xác nhận lại sau thay đổi trong `TEST_REPORT.md`.

## Tài liệu

- Đã cập nhật: README, RELEASE_PROCESS, DEVICE_TEST_GUIDE, TEST_PLAN, ARCHITECTURE, DATABASE, FEATURES, CHANGELOG, thêm `SIGNING_ROTATION` và bộ `docs/audit/`.
- Còn lại: `UI_SPEC.md`, `PRIVACY.md`, `LICENSES.md`, `ASTROLOGY.md`, `PRAYERS.md` đã rà lại; các tài liệu này không còn khẳng định khóa ký nằm trong repository (signing chỉ được mô tả trong audit/signing rotation và lịch sử release). `PHASE_REPORT.md` cập nhật kết quả audit thực tế sau khi CI hoàn tất.
