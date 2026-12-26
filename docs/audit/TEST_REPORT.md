# Test report — Audit khắc phục Lịch Gia Đình

- Ngày kiểm tra: 2026-12-25/26 (giờ Việt Nam)
- Nhánh: `ai/audit-remediation`
- Commit được kiểm chứng cuối: `f9f5a75ad74446b237368436462e7d7311363a01` (PR #1; code app/test giống `c251bac`, chỉ thêm sửa concurrency cho Android CI)
- Commit nền: `47e946c` (`main`)

## 1. Kết quả GitHub Actions

| Workflow / job | Commit | Kết quả | Bằng chứng |
|----------------|--------|---------|------------|
| Security Audit (`audit`) | `f9f5a75` | Đạt (pass) | [Security Audit run 51876741107](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51876741107) ([job 160386335058](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51876741107/job/160386335058)) |
| Android CI (`verify / debug`) | `f9f5a75` | Đạt: compile Kotlin, unit tests, Android Lint, assembleDebug, apksigner verify, package/activity/version | [Android CI #34](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51876741071) ([job 160386339340](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51876741071/job/160386339340)) |
| Android CI (`instrumented / instrumented (33)`) | `f9f5a75` | Đạt: `InternalFlowTest` trên emulator Android API 33 (chế độ máy bay) | [job 160387383713](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51876741071/job/160387383713) |
| Android CI (`instrumented / instrumented (34)`) | `f9f5a75` | Đạt: `InternalFlowTest` trên emulator Android API 34 (chế độ máy bay) | [job 160387383678](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51876741071/job/160387383678) |
| Release Build (`release.yml`) | chưa chạy sau sửa đổi | Chưa chạy trong audit; nhánh release cần 4 GitHub Secrets chưa cấu hình | — |

Run Android CI #34 kết thúc thành công, tổng thời gian 7m18s, gồm đủ 3 job (`verify / debug`, `instrumented (33)`, `instrumented (34)`) và 6 artifact. Commit trước đó `c251bac` cũng đạt cùng bộ kiểm thử trên [Android CI #32](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51875204793).

### 1.1 Kiểm thử trên emulator

- Cả hai job matrix đều chạy `InternalFlowTest` (instrumented) trên emulator `google_apis` x86_64 với KVM, bật máy bay trước khi mở Activity.
- Luồng kiểm tra: chờ màn Hôm nay ngoại tuyến; mở Lịch, kiểm tra tiêu đề tháng hiện tại, bấm Tháng sau và kiểm tra tháng kế tiếp; mở Thời tiết kiểm tra trạng thái chưa có dữ liệu; mở Sự kiện, tạo sự kiện dương hôm nay, mở chi tiết, xóa và xác nhận biến mất; mở Cài đặt, lưu năm sinh âm 1990 và kiểm tra Can Chi Canh Ngọ; mở Chính sách riêng tư; mở Văn khấn, tìm “ong cong”, mở bài Ông Công Ông Táo, kiểm tra không còn `{{`, sao chép và thấy “Đã sao chép”; chụp ảnh màn hình.
- Kết quả: job API 33 và API 34 đều `success` (exit code 0 của `connectedDebugAndroidTest`), có báo cáo XML/HTML, logcat, ảnh chụp và APK đã kiểm thử.
- Lưu ý: đây là **emulator**, không phải thiết bị thật Xiaomi/Redmi/POCO Android 13. Không kiểm tra quyền thông báo/báo thức chính xác thật, reboot thật, Doze/MIUI, widget trên launcher, cập nhật trong app.

Artifact emulator (run `f9f5a75`):

| Artifact | API | Kích thước ZIP | SHA-256 ZIP | Liên kết |
|----------|-----|----------------|-------------|----------|
| LichGiaDinh-internal-tested-api33 | 33 | 11.375.276 byte | `cdad749329915101d1acf49e782e2f3f6fd82d9087c7bcc7242ea6af983976ab` | [tải](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51876741071/artifacts/17883909033) |
| android-instrumented-reports-api33 | 33 | 12.341.979 byte | `a67e65437ecd1b50608c128f012c67f0b0691d7e506f7cbdb56ff7ebbd89c603` | [tải](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51876741071/artifacts/17884023809) |
| LichGiaDinh-internal-tested-api34 | 34 | 11.375.269 byte | `911dbd0c87dc6a4f1c60e66ce0bd41d3ee875d102d81bb785f35dca907db6fa0` | [tải](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51876741071/artifacts/17883688488) |
| android-instrumented-reports-api34 | 34 | 12.556.639 byte | `dde04e5d74e43633e77441353cfcedccfc70222c36c262a7a4c7f0fcc996897f` | [tải](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51876741071/artifacts/17883798515) |

## 2. Kết quả kiểm thử đơn vị và Robolectric

Từ Summary của [Android CI #34 job verify](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51876741071/job/160386339340):

| Module / nhóm | Số ca | Đạt | Thất bại | Bỏ qua | Ghi chú |
|---------------|-------|-----|----------|--------|---------|
| `calendar-engine` | 9 | 9 | 0 | 0 | Gồm khứ hồi 1900–2100, tháng nhuận, Can Chi, giờ hoàng đạo, 24 tiết khí 2025, 47 dòng CSV Tết 2000–2030 |
| `astrology-engine` | 8 | 8 | 0 | 0 | Can Chi, nạp âm, tam hợp/lục hợp/tương xung, ranh giới Tết |
| `app` (JVM + Robolectric + Compose UI) | 126 | 126 | 0 | 0 | Tăng từ 122 lên 126: thêm 3 ca `CalendarMigrationTest`, 1 ca `UpdateRepositoryTest` từ chối chữ ký |
| **Tổng unit/Robolectric** | **143** | **143** | **0** | **0** | Không xóa/bỏ qua test nào |

Lưu ý: các ca Compose UI, Room và Room migration chạy bằng Robolectric trên JVM, không phải instrumentation trên emulator/thiết bị.

### 2.1 Lỗi được phát hiện trong quá trình chạy CI và cách sửa

1. **Lần chạy `ac8aa30`:** `VietnameseCalendarTest.independentVietnameseDates` thất bại ở dòng so khớp. Nguyên nhân: dòng thêm mới cho Tết 2030 ghi `2030-02-03` (ngày Trung Quốc) thay vì `2030-02-02` (Tết Việt Nam UTC+7, năm 2030 là năm lệch ngày). Đã sửa fixture thành `2030-02-02`, ghi chú trong `TEST_PLAN.md`; engine không cần sửa. Xác nhận bằng tính toán độc lập ngoài JUnit (JS) cho cả 47 dòng: 0 lệch; chạy lại CI trên `c251bac`/`f9f5a75`: 9/9 ca engine đạt.
2. **Lần chạy `8f5e7a8`:** Security Audit thất bại do script tự khớp chính nó (`write-all`/`signing/` nằm trong nội dung workflow audit). Đã sửa biểu thức grep (`permissions:[[:space:]]*write-all`, loại trừ chính file khi kiểm tra tham chiếu signing) và thêm kiểm tra scheme trong `UpdateEngine`; Security Audit đạt trên `c251bac` và `f9f5a75`.
3. **Lần chạy push nhánh `c251bac` (run 51875200851):** job `verify / debug` (160381420485) thất bại ở unit tests do Robolectric `MavenArtifactFetcher` gặp `IOException` khi đồng thời tải artifact với run PR trùng commit; đây là lỗi môi trường tải mạng, không phải test logic (run PR cùng commit `51875204793` đạt 143/143). Đã gom concurrency group của Android CI theo tên nhánh cho cả push và pull request để tránh chạy trùng; commit `f9f5a75` chỉ còn một run xanh (một run trùng bị hủy bởi concurrency).

## 3. APK debug

- Tên: `LichGiaDinh-debug.apk` (trong artifact ZIP `LichGiaDinh-debug`)
- Package: `vn.lichgiadinh.calendar`
- Version: `0.11.0` (`versionCode=11`) — không tăng version trong audit
- Kích thước APK: 11.863.054 byte
- SHA-256 APK (run `f9f5a75`): `6c82187ac252608394404945ecb3a1a1c36be10de53b18913a00d6798b1c5692`
- Launchable activity: `vn.lichgiadinh.calendar.MainActivity`
- Chữ ký: debug key của runner, đã qua `apksigner verify` (không phải release key)
- Artifact: [LichGiaDinh-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51876741071/artifacts/17882999126) (ZIP 11.375.277 byte, SHA-256 `66155854ac8b7a218c12bada90f0caa14b4eb93f3f32b7ea341a73bbf4d4bc3b`)
- Báo cáo kiểm thử/lint: [android-reports](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51876741071/artifacts/17883737178) (127.272 byte, SHA-256 `2301955c49a4b15b0209dc1e82ebfc832f9e9730c01f602b914e6f5ef54f2962`)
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
