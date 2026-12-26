# Test report — Audit khắc phục Lịch Gia Đình

- Ngày kiểm tra: 2026-12-25/26 (giờ Việt Nam)
- Nhánh: `ai/audit-remediation`
- Commit được kiểm chứng: `c251bac61c22c1ddeb4c080b30c8cdf4ab851a0b` (PR #1)
- Commit nền: `47e946c` (`main`)

## 1. Kết quả GitHub Actions

| Workflow / job | Commit | Kết quả | Bằng chứng |
|----------------|--------|---------|------------|
| Security Audit (`audit`) | `c251bac` | Đạt (pass) | [Security Audit run 51875204784](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51875204784) ([job 160381433094](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51875204784/job/160381433094)); lần chạy trước trên `ac8aa30` pass ở [run 51874812708](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51874812708) |
| Android CI (`verify / debug`) | `c251bac` | Đạt: compile Kotlin, unit tests, Android Lint, assembleDebug, apksigner verify, package/activity/version | [Android CI #32](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51875204793) ([job 160381433518](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51875204793/job/160381433518)) |
| Android CI (`instrumented / instrumented (33)`) | `c251bac` | Đạt: `InternalFlowTest` trên emulator Android API 33 (chế độ máy bay) | [job 160382349011](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51875204793/job/160382349011) |
| Android CI (`instrumented / instrumented (34)`) | `c251bac` | Đạt: `InternalFlowTest` trên emulator Android API 34 (chế độ máy bay) | [job 160382348982](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51875204793/job/160382348982) |
| Release Build (`release.yml`) | chưa chạy sau sửa đổi | Chưa chạy trong audit; nhánh release cần 4 GitHub Secrets chưa cấu hình | — |

Run Android CI #32 kết thúc thành công, tổng thời gian 7m26s, gồm đủ 3 job (`verify / debug`, `instrumented (33)`, `instrumented (34)`) và 6 artifact.

### 1.1 Kiểm thử trên emulator

- Cả hai job matrix đều chạy `InternalFlowTest` (instrumented) trên emulator `google_apis` x86_64 với KVM, bật máy bay trước khi mở Activity.
- Luồng kiểm tra: chờ màn Hôm nay ngoại tuyến; mở Lịch, kiểm tra tiêu đề tháng hiện tại, bấm Tháng sau và kiểm tra tháng kế tiếp; mở Thời tiết kiểm tra trạng thái chưa có dữ liệu; mở Sự kiện, tạo sự kiện dương hôm nay, mở chi tiết, xóa và xác nhận biến mất; mở Cài đặt, lưu năm sinh âm 1990 và kiểm tra Can Chi Canh Ngọ; mở Chính sách riêng tư; mở Văn khấn, tìm “ong cong”, mở bài Ông Công Ông Táo, kiểm tra không còn `{{`, sao chép và thấy “Đã sao chép”; chụp ảnh màn hình.
- Kết quả: job API 33 và API 34 đều `success` (exit code 0 của `connectedDebugAndroidTest`), có báo cáo XML/HTML, logcat, ảnh chụp và APK đã kiểm thử.
- Lưu ý: đây là **emulator**, không phải thiết bị thật Xiaomi/Redmi/POCO Android 13. Không kiểm tra quyền thông báo/báo thức chính xác thật, reboot thật, Doze/MIUI, widget trên launcher, cập nhật trong app.

Artifact emulator:

| Artifact | API | Kích thước ZIP | SHA-256 ZIP | Liên kết |
|----------|-----|----------------|-------------|----------|
| LichGiaDinh-internal-tested-api33 | 33 | 11.375.271 byte | `4544263955fe0ef3bfb8a0a57dc7326d42df03935ba92ddb31d02748b20c78a2` | [tải](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51875204793/artifacts/17883298312) |
| android-instrumented-reports-api33 | 33 | 12.429.625 byte | `ae3e5efa18755b4ebb01451363b35c379def44356ced86714a34705c9c1696bb` | [tải](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51875204793/artifacts/17883762046) |
| LichGiaDinh-internal-tested-api34 | 34 | 11.375.276 byte | `3fb7ca22811693df3d688e12942fd0d10757ce266169ee2367015f04c77e4201` | [tải](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51875204793/artifacts/17884005221) |
| android-instrumented-reports-api34 | 34 | 12.638.956 byte | `6085310ae81cc72bedd719957bb3d764ad0846f928cac99ba4002fe34eeaee8e` | [tải](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51875204793/artifacts/17883651955) |

## 2. Kết quả kiểm thử đơn vị và Robolectric

Từ Summary của [Android CI #32 job verify](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51875204793/job/160381433518):

| Module / nhóm | Số ca | Đạt | Thất bại | Bỏ qua | Ghi chú |
|---------------|-------|-----|----------|--------|---------|
| `calendar-engine` | 9 | 9 | 0 | 0 | Gồm khứ hồi 1900–2100, tháng nhuận, Can Chi, giờ hoàng đạo, 24 tiết khí 2025, 47 dòng CSV Tết 2000–2030 |
| `astrology-engine` | 8 | 8 | 0 | 0 | Can Chi, nạp âm, tam hợp/lục hợp/tương xung, ranh giới Tết |
| `app` (JVM + Robolectric + Compose UI) | 126 | 126 | 0 | 0 | Tăng từ 122 lên 126: thêm 3 ca `CalendarMigrationTest`, 1 ca `UpdateRepositoryTest` từ chối chữ ký |
| **Tổng unit/Robolectric** | **143** | **143** | **0** | **0** | Không xóa/bỏ qua test nào |

Lưu ý: các ca Compose UI, Room và Room migration chạy bằng Robolectric trên JVM, không phải instrumentation trên emulator/thiết bị.

### 2.1 Lỗi được phát hiện trong quá trình chạy CI và cách sửa

1. **Lần chạy `ac8aa30`:** `VietnameseCalendarTest.independentVietnameseDates` thất bại ở dòng so khớp. Nguyên nhân: dòng thêm mới cho Tết 2030 ghi `2030-02-03` (ngày Trung Quốc) thay vì `2030-02-02` (Tết Việt Nam UTC+7, năm 2030 là năm lệch ngày). Đã sửa fixture thành `2030-02-02`, ghi chú trong `TEST_PLAN.md`; engine không cần sửa. Xác nhận bằng tính toán độc lập ngoài JUnit (JS) cho cả 47 dòng: 0 lệch; chạy lại CI trên `c251bac`: 9/9 ca engine đạt.
2. **Lần chạy `8f5e7a8`:** Security Audit thất bại do script tự khớp chính nó (`write-all`/`signing/` nằm trong nội dung workflow audit). Đã sửa biểu thức grep (`permissions:[[:space:]]*write-all`, loại trừ chính file khi kiểm tra tham chiếu signing) và thêm kiểm tra scheme trong `UpdateEngine`; Security Audit đạt trên `c251bac`.
3. **Lần chạy push nhánh `c251bac` (run 51875200851):** job `verify / debug` (160381420485) thất bại ở unit tests do Robolectric `MavenArtifactFetcher` gặp `IOException` khi đồng thời tải artifact với run PR trùng commit; đây là lỗi môi trường tải mạng, không phải test logic (run PR cùng commit `51875204793` đạt 143/143, và các test liên quan đều đạt). Đã giảm tình trạng chạy trùng bằng cách gom concurrency group của Android CI theo tên nhánh cho cả push và pull request.

## 3. APK debug

- Tên: `LichGiaDinh-debug.apk` (trong artifact ZIP `LichGiaDinh-debug`)
- Package: `vn.lichgiadinh.calendar`
- Version: `0.11.0` (`versionCode=11`) — không tăng version trong audit
- Kích thước APK: 11.863.054 byte
- SHA-256 APK: `7f7ccf3a9f9c110242e3b0823dc012920bb4ce50a8e2d3a23d8787ce4e60176d`
- Launchable activity: `vn.lichgiadinh.calendar.MainActivity`
- Chữ ký: debug key của runner, đã qua `apksigner verify` (không phải release key)
- Artifact: [LichGiaDinh-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51875204793/artifacts/17883547501) (ZIP 11.375.276 byte, SHA-256 `c84b685fab34de751d157c11fa6a89fe06bc941045b3fda9985113612a9e8171`)
- Báo cáo kiểm thử/lint: [android-reports](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51875204793/artifacts/17883383058) (127.297 byte, SHA-256 `5ba3b1dc8be5c586b3b655e1cb349871cf6ac3b5a1b704fb0821a908ca4e3b7d`)
- Không phải bản release chính thức; chưa ký bằng release key mới; chưa cài thử trên thiết bị thật trong audit này.

## 4. Kiểm thử chưa chạy / chưa có bằng chứng

| Nhóm | Trạng thái | Lý do / việc cần làm |
|------|-----------|-----------------------|
| Instrumented emulator API 33/34 | Đạt trên CI (2/2 job), xem mục 1.1 | Không thay thế thiết bị thật |
| Release build có ký secrets | Chưa chạy | 4 GitHub Secrets chưa cấu hình; không có khóa mới trong audit |
| Xác minh chữ ký APK thật (đúng/sai) trên emulator/thiết bị | Chưa chạy | Mới có unit test verifier giả và compile/CI; cần test APK ký sai/sai package/versionCode |
| Cập nhật đè bằng khóa xoay vòng lineage | Chưa chạy | Cần khóa mới + lineage + test cài 0.11.0 → bản mới |
| Thiết bị Xiaomi/Redmi/POCO Android 13 thật | Chưa chạy | Danh sách ở `DEVICE_TEST_REQUIRED.md` |
| Nâng cấp Room 1/2/3→4 trên máy thật | Chưa chạy | Đã có test Robolectric; cần cài đè thật nếu có bản cũ |

## 5. Kết luận trung thực

- Đã xác minh trên CI: biên dịch, 143/143 unit/Robolectric tests, Android Lint, APK debug hợp lệ, `InternalFlowTest` đạt trên emulator Android API 33 và 34, Security Audit xanh.
- Chưa xác minh trên thiết bị thật và chưa xác minh release/signing/update thực tế bằng khóa mới; chưa thể tuyên bố ứng dụng ổn định trên Xiaomi Android 13 hay P0 đã hoàn tất.
