# Remediation report — Audit khắc phục Lịch Gia Đình

- Ngày thực hiện: 2026-12-25/26 (giờ Việt Nam)
- Repository: https://github.com/ThanhTaxiXanh/LichGiaDinh
- Nhánh: `ai/audit-remediation`
- Commit nền: `47e946c`
- Commit sửa chính: `d73616e`, `8f5e7a8`, `ac8aa30`, `c251bac` (và commit tài liệu cuối)
- Pull Request: [#1](https://github.com/ThanhTaxiXanh/LichGiaDinh/pull/1)

## 1. Bảng lỗi và trạng thái

| Lỗi | Mức độ | Nguyên nhân | Trạng thái sau khắc phục |
|------|--------|-------------|---------------------------|
| Khóa ký + mật khẩu release bị commit công khai; workflow sinh khóa tự commit | P0 | `setup-release-signing.yml` sinh PKCS12, ghi `signing/release.keystore.b64` + `signing/signing.properties` (mật khẩu rõ) lên repo public; bản 0.11.0 ký bằng khóa này | **Đã xử lý trong cây mã**, chưa hoàn tất P0: xóa hai tệp khỏi HEAD, xóa workflow sinh khóa, bỏ fallback khóa công khai, chỉ dùng 4 GitHub Secrets. Khóa cũ vẫn trong lịch sử Git; chưa có secrets mới; chưa phát hành release mới |
| Release workflow có thể tự phát hành bằng khóa lộ | P0 | `release.yml` fallback `signing/`; quyền write toàn workflow | Đã sửa: thiếu secret chỉ tạo debug, không đăng release; quyền read mặc định, write ở job release; keystore tạm xóa bằng trap; không in secret; in digest chứng thư công khai |
| Cập nhật chỉ kiểm SHA-256/kích thước, chưa kiểm chữ ký/package/versionCode APK | P0/P7 | `UpdateRepository.download` chỉ hash; manifest/APK cùng GitHub release | Đã thêm `AndroidApkVerifier` kiểm package, versionCode, chữ ký (hỗ trợ lineage Android 9+), gọi sau SHA-256 và cả khi tái sử dụng tệp đã tải; kiểm tra APK/manifest cùng origin và đuôi `.apk`; test verifier giả từ chối/xóa tệp |
| Múi giờ nhắc lịch sai sau khi tiến trình khởi động lại khi chọn “Theo thiết bị” | P1 | `zoneProvider` dùng `clock.zone` khởi tạo cố định UTC+7, không đọc lại DataStore | Đã sửa: `zoneProvider` suspend đọc `appSettingsStore.current().zoneId()` và cập nhật clock trước khi lập lịch |
| Thiếu test migration Room 1→4, 2→4, 3→4 | P2 | Chỉ test mở schema 4 từ đầu | Đã thêm `CalendarMigrationTest` (3 ca Robolectric dùng DB thô schema 1/2/3, kiểm dữ liệu cũ và cột mới) |
| Bộ ngày Tết độc lập chỉ 22 dòng | P2 | Thu thập ban đầu | Đã mở rộng lên 47 dòng Tết 2000–2030; lần CI đầu phát hiện dòng 2030-02-03 sai với quy tắc UTC+7, đã sửa thành 2030-02-02 (Tết Việt khác Trung Quốc) |
| Emulator chỉ chạy API 34 | P2 | Workflow đơn API | Đã matrix API 33 và 34, artifact và báo cáo tách theo API |
| Thiếu workflow kiểm tra bí mật/quyền/manifest | P2 | Chưa có | Đã thêm `security-audit.yml` (chạy PR, push main, lịch tuần, thủ công), đã chạy xanh trên PR |
| Chưa có bằng chứng chữ ký APK thật, cập nhật đè lineage, thiết bị Xiaomi | P1/P2 | Ngoài phạm vi môi trường không có thiết bị/khóa mới | Còn mở; danh sách trong `DEVICE_TEST_REQUIRED.md` |

## 2. Thay đổi theo file/module

| File/module | Thay đổi | Lý do |
|-------------|----------|-------|
| `signing/release.keystore.b64`, `signing/signing.properties` | Xóa khỏi cây mã; thêm vào `.gitignore` | Không lưu private key/mật khẩu trong repo public |
| `.github/workflows/setup-release-signing.yml` | Xóa | Ngăn tự sinh và commit khóa mới |
| `signing/README.md` | Tạo mới | Ghi rõ chính sách secrets, cảnh báo khóa cũ |
| `.github/workflows/release.yml` | Viết lại phần kiểm tra/ký/phát hành | Chỉ ký bằng 4 secrets, không fallback, không đăng release khi thiếu secrets; trap xóa keystore; in digest chứng thư; quyền tối thiểu; concurrency |
| `.github/workflows/security-audit.yml` | Tạo mới | Kiểm tra signing material, mẫu mật khẩu/private key, quyền workflow, allowlist quyền manifest, export component, HTTP cleartext |
| `.github/workflows/android-ci.yml` | Thêm concurrency | Hủy run cũ trùng nhánh, tiết kiệm runner |
| `.github/workflows/android-instrumented-tests.yml` | Matrix API 33/34, artifact tách API | Mở rộng phủ emulator, không ghi đè artifact |
| `updates/ApkVerifier.kt` | Tạo mới | Xác minh package/versionCode/chữ ký APK trước khi cài |
| `updates/UpdateRepository.kt` | Nhận `ApkVerifier`; kiểm tra khi tải và khi dùng lại tệp; `UpdateVerificationException` | Chặn APK sai chữ ký/dịch vụ giả; xóa tệp lỗi |
| `updates/UpdateEngine.kt` | Kiểm tra đuôi `.apk` và cùng origin giữa APK/manifest | Không tải APK từ nguồn khác với manifest |
| `updates/UpdateViewModel.kt` | Hiển thị lỗi xác minh cụ thể | Người dùng biết tệp bị từ chối vì sao |
| `CalendarApplication.kt` | Truyền `AndroidApkVerifier`; nạp lại múi giờ đã lưu cho scheduler | Bảo mật cập nhật; đúng múi giờ nhắc sau restart |
| `notifications/ReminderScheduler.kt` | `zoneProvider` thành `suspend () -> ZoneId` | Cho phép đọc DataStore bất đồng bộ |
| `CalendarMigrationTest.kt` | Tạo mới 3 ca migration | Kiểm chứng Room 1→4, 2→4, 3→4 giữ dữ liệu |
| `UpdateEngineTest.kt`, `UpdateRepositoryTest.kt` | Thêm ca origin/asset/verifier | Chống hồi quy bảo mật cập nhật |
| `vietnam.csv`, `VietnameseCalendarTest.kt` | Mở rộng 22→47 dòng | Tăng bộ đối chiếu độc lập Tết 2000–2030 |
| Tài liệu `docs/audit/*`, `SIGNING_ROTATION.md`, README, RELEASE_PROCESS, DEVICE_TEST_GUIDE, TEST_PLAN, ARCHITECTURE, DATABASE, FEATURES, UI_SPEC, CHANGELOG | Cập nhật/tạo mới | Ghi rõ bằng chứng, trạng thái P0 chưa hoàn tất, hướng dẫn chủ dự án |

## 3. Kết quả kiểm chứng thực tế

Xem `docs/audit/TEST_REPORT.md` và các run GitHub Actions được liên kết trong đó. Tóm tắt trạng thái thực tế trên commit `f9f5a75` (PR #1; code app/test giống `c251bac`):

- Biên dịch Kotlin: đạt trên CI (compile foundation success).
- Unit test ba module: đạt **143/143** (calendar-engine 9, astrology-engine 8, app 126 gồm 3 ca migration + 1 ca verifier mới), 0 lỗi, 0 bỏ qua.
- Android Lint: đạt.
- APK debug: `LichGiaDinh-debug.apk` 0.11.0 (11), 11.863.054 byte, SHA-256 `6c82187ac252608394404945ecb3a1a1c36be10de53b18913a00d6798b1c5692`; artifact [LichGiaDinh-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51876741071/artifacts/17882999126).
- Emulator API 33 và API 34: cả hai job đạt `InternalFlowTest` trên [Android CI #34](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51876741071); artifact APK đã kiểm thử và báo cáo/logcat/ảnh tách theo API (xem `TEST_REPORT.md`).
- Security Audit: đạt trên [run 51876741107](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51876741107).
- Chưa chạy: `release.yml` nhánh release có secrets (do chưa có secrets), kiểm thử thiết bị Xiaomi Android 13 thật, kiểm thử cập đè bằng khóa mới/lineage, kiểm thử APK sai chữ ký thật trên emulator/thiết bị.

## 4. Việc chưa hoàn thành / cần chủ dự án

1. **P0 chưa hoàn tất trọn vẹn:** tạo khóa mới an toàn, cấu hình 4 secret trên giao diện GitHub điện thoại, tăng versionCode trước khi phát hành release mới.
2. **Tính liên tục chữ ký v0.11.0:** chọn Phương án A (gỡ/cài lại mất dữ liệu) hoặc B (lineage v3 giữ dữ liệu, cần kiểm chứng) — chi tiết trong `docs/release/SIGNING_ROTATION.md`.
3. **Kiểm thử thực tế:** cài APK debug trên Xiaomi/Redmi/POCO Android 13, kiểm tra thông báo/báo thức/reboot/Doze, widget, GPS/thời tiết, văn khấn, tuổi, cập nhật trong app (sau khi có release mới ký đúng).
4. **Kiểm thử chữ ký APK thật:** tạo APK sai chữ ký/sai package/sai versionCode và xác nhận app từ chối; test cập đè bằng lineage nếu chọn B.
5. **Lịch sử Git:** quyết định có rewrite để xóa khóa cũ khỏi lịch sử hay không (không bắt buộc; cần backup và thông báo trước).
6. Không có thay đổi `applicationId`, package name, Room schema, versionCode/versionName trong audit này; không tạo GitHub Release mới; không đăng Google Play.
