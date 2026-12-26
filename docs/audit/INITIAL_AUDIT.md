# Initial audit — Lịch Gia Đình

- Ngày kiểm tra: 2026-12-25 (giờ Việt Nam)
- Repository: https://github.com/ThanhTaxiXanh/LichGiaDinh (công khai)
- Nhánh nền: `main`, commit `47e946c` (Document verified in-app updater and signed release [skip ci])
- Nhánh làm việc: `ai/audit-remediation`
- Phạm vi đã đọc: toàn bộ mã Kotlin trong `app`, `calendar-engine`, `astrology-engine`; toàn bộ test JVM/Robolectric, `InternalFlowTest`; manifest, resource, Gradle, Gradle Wrapper; 5 workflow (trước audit); tài liệu `docs/`; danh sách file `signing/`; lịch sử Git liên quan khóa ký (`cedc4c6`, `6aca3b3`, `69ec548`, `b7456e6`).

## Phát hiện theo mức độ

| # | Lỗi | Mức độ | Nguyên nhân | Trạng thái |
|---|-----|--------|-------------|-----------|
| 1 | Khóa ký release riêng tư và mật khẩu bị commit công khai | P0 | `setup-release-signing.yml` sinh PKCS12, ghi `signing/release.keystore.b64` + `signing/signing.properties` (mật khẩu dạng rõ) và push lên repo public; `release.yml` fallback dùng khóa này khi thiếu secrets; v0.11.0 được ký bằng khóa này | Đã xử lý phần mã: xóa tệp khỏi cây làm việc, bỏ workflow sinh khóa, `release.yml` chỉ dùng 4 secrets, không fallback, không đăng release khi thiếu secrets. **Chưa hoàn tất P0**: khóa vẫn còn trong lịch sử Git, chưa có secrets mới, chưa xoay khóa/kiểm chứng cập đè |
| 2 | Release workflow fallback khóa công khai và có thể tự phát hành bằng khóa lộ | P0 | `release.yml` chọn `source=managed` khi thiếu secrets; quyền `contents: write` ở cấp workflow | Đã sửa: chỉ nguồn `secrets`; thiếu secret chỉ tạo debug; quyền read mặc định, write ở job release; in digest chứng thư công khai để đối chiếu; trap xóa keystore tạm |
| 3 | Cơ chế cập nhật chỉ kiểm tra SHA-256, chưa kiểm tra chữ ký/package/versionCode của APK | P0/P7 | `UpdateRepository.download` chỉ so hash/kích thước; `update.json` lấy từ cùng GitHub Release | Đã thêm `AndroidApkVerifier` (package, versionCode, chữ ký khớp app đang cài hoặc lịch sử xoay khóa Android 9+), gọi sau SHA-256 và khi dùng lại tệp đã tải; kiểm tra APK và manifest cùng origin |
| 4 | `setup-release-signing.yml` có thể tự sinh và commit khóa mới lên `main` | P0 | Trigger `push`/`workflow_dispatch` với `contents: write` | Đã xóa workflow; ghi chú trong `signing/README.md` và tài liệu xoay khóa |
| 5 | Thiếu kiểm thử migration Room 1→4, 2→4, 3→4 | P2 | Chỉ có test mở DB schema 4 từ đầu | Đã thêm `CalendarMigrationTest` (Robolectric, tạo DB thô schema 1/2/3 rồi mở Room với đủ migration) |
| 6 | Bộ ngày Việt độc lập còn mỏng (chỉ 22 dòng, chủ yếu 2022–2026) | P2 | Thu thập ban đầu giới hạn | Đã mở rộng CSV lên 47 dòng gồm Tết 2000–2030; chưa có bộ kiểm chứng độc lập cho toàn bộ 1900–2100, ngày sóc gần nửa đêm và mọi tháng nhuận |
| 7 | Múi giờ nhắc lịch sau khi tiến trình khởi động lại | P1 | `CalendarApplication` truyền `{ clock.zone }`, clock khởi tạo cố định `Asia/Ho_Chi_Minh`; nếu người dùng chọn “Theo thiết bị” và tiến trình bị Android dừng/khởi động lại, lập lịch dùng sai múi giờ cho tới khi mở app | Đã sửa: `zoneProvider` là `suspend`, đọc `appSettingsStore.current().zoneId()` và cập nhật `ZoneAwareClock` trước khi lập lịch |
| 8 | Kiểm thử instrumented chỉ chạy API 34 | P2 | Workflow đơn API | Đã chuyển sang matrix API 33 và 34, artifact tách theo API |
| 9 | Chủ đề/trạng thái, nút, TalkBack, xoay màn hình, chữ lớn chưa có bằng chứng thiết bị thật | P2 | Chỉ có Robolectric/JVM và một luồng emulator API 34 | Còn mở; danh sách kiểm thử trong `DEVICE_TEST_REQUIRED.md` |
| 10 | Có thể thay đổi ngày âm/Can Chi tháng theo tiết khí chưa được kiểm chứng toàn dải | P1 (tiềm ẩn) | `CanChi.month` tính theo tháng âm (năm×12 + tháng), không theo 24 tiết khí; đa số trường hợp phổ biến khớp nhưng ranh giới lunar/Tiết có thể lệch | Chưa sửa vì cần bộ dữ liệu đối chiếu độc lập và thống nhất đặc tả; ghi nhận để chủ dự án quyết định |
| 11 | Có thể tải/cài bản cập nhật bằng khóa lộ (mối đe dọa từ khóa cũ) | P0 | Bất kỳ ai có khóa cũ đều ký được APK cùng chữ ký chấp nhận bởi v0.11.0 | Chưa thể thu hồi trên máy đã cài; cần quyết định xoay khóa và phát hành bản mới ký khóa mới (xem `SIGNING_ROTATION.md`) |
| 12 | Chưa có xác minh chữ ký APK thực tế trên emulator/thiết bị | P1 | `AndroidApkVerifier` mới thêm, chỉ test logic gián tiếp qua verifier giả và compile/unit test | Còn mở; cần test cài APK ký đúng/sai trên emulator/thiết bị |

## Những phần đã kiểm tra và không thấy lỗi nghiêm trọng

- `calendar-engine`: quy tắc tháng 11 chứa đông chí, tháng nhuận đầu tiên không trung khí, chuyển đổi hai chiều, giới hạn 1900–2100, không có phụ thuộc Android; test khứ hồi toàn dải và kiểm tra 24 tiết khí 2025. Bộ ngày độc lập vẫn chỉ là mẫu, không chứng minh toàn dải.
- `astrology-engine`: không gọi mạng/Context; Can Chi năm, con giáp Việt, nạp âm 60 năm, tam hợp/lục hợp/tương xung; ranh giới Tết đã có test.
- Sự kiện: lưu ngày gốc âm/dương, cờ nhuận, quy tắc điều chỉnh tháng thiếu/29-30/năm không nhuận; Room schema 4 có migration 1→2→3→4; test đóng/mở lại và đồng bộ Hôm nay/Lịch.
- Nhắc lịch: khóa PendingIntent ổn định, hủy theo tập token đã lưu, chống trùng, fallback không chính xác khi thiếu `canScheduleExactAlarms`, xử lý SecurityException, không xin quyền khi mở app.
- Thời tiết: HTTPS, timeout, retry giới hạn cho IOException/429/5xx, không thử lại 4xx, giữ cache khi lỗi, AQI lỗi không phá thời tiết, không gọi mạng khi mở app, vị trí xin theo ngữ cảnh nút.
- Văn khấn: 8 bài, tìm không dấu, placeholder đã sửa regex cho ICU Android, không gọi mạng.
- Widget: đọc chung DataStore/Room, không gọi mạng, PendingIntent immutable, báo thức nửa đêm và broadcast hệ thống, hủy khi gỡ widget.
- Bảo mật cấu hình: `allowBackup=false`, không cleartext traffic, không log dữ liệu cá nhân trong mã chính, FileProvider không export, receiver nội bộ không export, PendingIntent đều immutable, không hardcoded secret ngoài file signing đã xử lý.

## Ghi chú

- Không có bằng chứng kiểm thử trên Xiaomi/Redmi/POCO Android 13 thật; mọi tuyên bố “ổn định trên thiết bị” trong tài liệu cũ chỉ là phạm vi CI/emulator.
- Không có lần chạy GitHub Actions mới nào được thực hiện trước khi tạo báo cáo này; kết quả thực tế sau sửa đổi nằm trong `TEST_REPORT.md` và `REMEDIATION_REPORT.md`.
