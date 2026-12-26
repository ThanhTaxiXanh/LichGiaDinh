# Security audit — Lịch Gia Đình

- Ngày kiểm tra: 2026-12-25
- Commit nền: `47e946c` (nhánh `main`)
- Nhánh sửa: `ai/audit-remediation`
- Không ghi mật khẩu, private key hoặc nội dung bí mật trong báo cáo này.

## 1. Sự cố P0 — lộ khóa ký release

### Phạm vi lộ

| Thành phần | Vị trí | Ghi chú |
|------------|--------|---------|
| Private key PKCS12 | `signing/release.keystore.b64` (lịch sử Git, commit `cedc4c6`) | Base64 của keystore chứa private key RSA 2048, alias `lichgiadinh` |
| Mật khẩu store/key | `signing/signing.properties` (lịch sử Git, commit `cedc4c6`) | Ghi dạng rõ `storePassword=...`, `keyPassword=...`, cùng alias |
| Workflow sinh khóa | `.github/workflows/setup-release-signing.yml` | Tự sinh khóa, commit và push lên `main` với `contents: write`; nhánh `main` công khai |
| Workflow ký | `.github/workflows/release.yml` | Trước audit: ưu tiên 4 secrets nhưng fallback dùng khóa trong `signing/` khi thiếu secrets |
| Bản phát hành | GitHub Release `v0.11.0` trên commit `b7456e6` | `LichViet-release.apk` và `LichViet.aab` được ký bằng khóa này; SHA-256 ghi trong `RELEASE_PROCESS.md` |

Kết luận: vì repository công khai, private key và mật khẩu phải được coi là **đã bị lộ hoàn toàn**. Bất kỳ ai cũng có thể ký APK/AAB bằng khóa này và bản cài 0.11.0 sẽ chấp nhận cập nhật/bản cài mang chữ ký đó.

### Đã khắc phục trong mã (nhánh audit)

- Xóa `signing/release.keystore.b64` và `signing/signing.properties` khỏi cây làm việc; thêm mẫu `.gitignore` cho các tệp này.
- Xóa `.github/workflows/setup-release-signing.yml` để không tự sinh/commit khóa mới.
- `signing/README.md` ghi rõ không commit khóa; danh sách 4 secrets và liên kết tài liệu xoay khóa.
- `release.yml`:
  - Chỉ ký khi `build_release=true` **và** đủ cả 4 secrets `RELEASE_KEYSTORE_BASE64`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`.
  - Không còn fallback `signing/...`. Thiếu secret: chỉ tạo/xác minh APK debug, không tạo release APK/AAB, không đăng GitHub Release.
  - Keystore giải mã vào `$RUNNER_TEMP` và xóa bằng `trap ... EXIT`; không in secret, không bật `set -x`.
  - `apksigner verify --verbose --print-certs` được chạy; chỉ in digest chứng thư công khai vào Summary/artifact, không in mật khẩu/private key.
  - Quyền workflow: top-level `contents: read`, chỉ job `release` có `contents: write`; thêm `concurrency` và `timeout-minutes`.
  - Digest chứng thư release được lưu trong `apksigner-release.txt` (artifact `LichViet-release`) để đối chiếu các bản sau.
- Chưa có quyền ghi GitHub Secrets từ môi trường này; 4 secrets chưa được cấu hình. Vì vậy **chưa thể phát hành bản release mới** và không có release nào được tạo trong audit này.

### Lịch sử Git

- Không rewrite lịch sử, không force-push. Khóa cũ vẫn nằm trong commit `cedc4c6` và các commit sau đó.
- Đề xuất và đánh đổi của việc rewrite nằm trong `docs/release/SIGNING_ROTATION.md`; tóm tắt: dù xóa khỏi lịch sử, khóa vẫn phải coi là đã lộ (đã công khai, có thể đã bị sao chép); rewrite làm đổi SHA toàn bộ commit/tag, ảnh hưởng clone/fork/PR đang mở, cần backup và phối hợp; không giải quyết tính liên tục chữ ký của bản đã cài.

### Tính liên tục chữ ký với v0.11.0

- Android chỉ cho cài đè khi chữ ký APK mới khớp chữ ký app đang cài (hoặc có chứng thư xoay khóa APK Signature Scheme v3 trên Android 9+).
- Khóa cũ đã lộ; dùng khóa mới không có lineage sẽ **không cài đè được** lên v0.11.0, phải gỡ (mất dữ liệu cục bộ vì app chưa có xuất/nhập).
- Phương án chi tiết: xem `docs/release/SIGNING_ROTATION.md`. Trạng thái: **chưa kiểm chứng cập đè trên thiết bị/emulator**, chưa có khóa mới/secrets, nên P0 chưa hoàn tất.

## 2. Cơ chế cập nhật ứng dụng (P7)

Đã kiểm tra `UpdateEngine`, `UpdateRepository`, `OkHttpUpdateRemote`, `UpdateInstaller`, `UpdateViewModel`, `UpdateScheduler`, `UpdateCheckReceiver`, `update_paths.xml`, `AndroidManifest`.

Đã sửa/củng cố:

1. `AndroidApkVerifier` (mới): kiểm tra tệp tải về là APK hợp lệ; `packageName` đúng `vn.lichgiadinh.calendar`; `versionCode` trong APK khớp `update.json`; chữ ký APK chứa chữ ký app đang cài (API 28+ dùng cả `signingCertificateHistory` để hỗ trợ lineage; API 26–27 dùng `signatures`). Không đạt thì xóa tệp và báo lỗi; tệp cache cũng được kiểm tra lại trước khi cài.
2. `UpdateRepository.download` gọi verifier sau khi kiểm tra SHA-256 và kích thước; `UpdateVerificationException` hiển thị lỗi cụ thể trong UI.
3. `UpdateEngine.buildRelease` yêu cầu asset APK có đuôi `.apk` và URL APK cùng origin (scheme + host) với URL `update.json`; vẫn giới hạn 100 MB, SHA-256 64 hex, `versionCode > 0`.
4. `UpdateEngine` vẫn chỉ đọc `https://api.github.com/repos/ThanhTaxiXanh/LichGiaDinh/releases/latest`; không tải từ URL do manifest tự khai (manifest chỉ chọn tên asset trong cùng release).
5. Không gửi dữ liệu cá nhân; Android luôn hỏi xác nhận cài đặt; `FileProvider` giới hạn `filesDir/updates`.

Còn lại/giới hạn:

- Chưa có kiểm thử thực tế cài APK ký đúng/sai trên emulator/thiết bị; mới có test verifier giả (từ chối/xóa tệp) và test engine.
- SHA-256 nằm trong `update.json` cùng nguồn GitHub; nếu tài khoản GitHub bị chiếm, kẻ tấn công có thể thay cả APK và manifest — nhưng chữ ký APK vẫn chặn nếu không có khóa ký. Vì khóa cũ đã lộ, bản v0.11.0 vẫn tin khóa cũ; các bản sau ký khóa mới giảm rủi ro này.
- Chưa phát hành bản release mới; cần cấu hình secrets và quyết định xoay khóa trước khi release.

## 3. Quyền, thành phần export và PendingIntent

- Manifest chỉ xin 7 quyền: `INTERNET`, `ACCESS_COARSE_LOCATION`, `ACCESS_FINE_LOCATION`, `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`, `REQUEST_INSTALL_PACKAGES` — tất cả phục vụ tính năng hiện có. Không xin quyền storage/camera/contacts.
- `MainActivity` export để làm launcher; `BootReceiver` và `CalendarWidgetProvider` export để nhận broadcast hệ thống; `ReminderReceiver`, `UpdateCheckReceiver`, `FileProvider` không export.
- PendingIntent trong nhắc lịch, widget, thông báo, cập nhật đều dùng `FLAG_IMMUTABLE`.
- `allowBackup="false"`; không cleartext traffic; HTTPS cho Open-Meteo, GitHub API, asset tải về.
- `Security Audit` workflow kiểm tra allowlist quyền manifest, receiver nội bộ/FileProvider không export, không `usesCleartextTraffic=true`, không URL `http://` trong mã app.

## 4. Workflow và CI/CD

- `Android CI`/`Android Build`: `contents: read`, không dùng secret, timeout, artifact APK + báo cáo; thêm retry chỉ cho test download transient nhưng vẫn fail nếu test lỗi sau 3 lần.
- `Android Instrumented Tests`: `contents: read`, matrix API 33/34, artifact riêng theo API, timeout 60 phút.
- `Release Build`: quyền ghi chỉ ở job release, chỉ publish khi có đủ secrets, có concurrency, timeout 45 phút.
- `Security Audit` (mới): chạy khi PR/push main, định kỳ tuần và thủ công; `contents: read`; kiểm tra không có signing material, không mật khẩu hardcoded, không private key block, không `write-all`, không tham chiếu `signing/` cũ, allowlist manifest, không HTTP. Đã chạy đạt trên [run 51875204784](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51875204784) (commit `c251bac`).
- Chưa bật branch protection, auto-merge; không đăng Google Play.

## 5. Còn tồn tại (cần chủ dự án)

1. Tạo khóa ký mới an toàn, không đưa lên repo; cấu hình 4 GitHub Secrets trên giao diện GitHub (điện thoại).
2. Quyết định cách xử lý v0.11.0: xoay khóa có lineage (giữ dữ liệu trên Android 9+) hoặc chấp nhận gỡ/cài lại (mất dữ liệu cục bộ). Xem `SIGNING_ROTATION.md`.
3. Không phát hành release mới cho tới khi xác minh chữ ký bản mới và kiểm thử nâng cấp.
4. Kiểm thử thiết bị thật cho thông báo/báo thức/reboot/Doze trên Xiaomi Android 13.
5. Cân nhắc rewrite lịch sử Git để bớt phơi bày khóa cũ (không bắt buộc, cần backup; không làm khóa cũ bí mật trở lại).
