# Ký release và xoay khóa — Lịch Gia Đình

Tài liệu này dành cho chủ dự án (không cần máy tính để đọc/cấu hình secret; việc tạo khóa mới nên làm trên môi trường an toàn riêng, không đưa private key lên repository).

## 1. Tình trạng sau audit

- Khóa ký release cũ (`signing/release.keystore.b64` + `signing/signing.properties`) được workflow `setup-release-signing.yml` sinh tự động và commit công khai trong lịch sử Git (commit `cedc4c6`). Mật khẩu nằm dạng rõ trong `signing.properties`.
- Bản `v0.11.0` trên GitHub Releases (`LichViet-release.apk`, `LichViet.aab`) được ký bằng khóa này.
- Repository công khai nên khóa và mật khẩu được coi là **đã bị lộ**. Không có cách thu hồi chữ ký trên các máy đã cài `0.11.0`.
- Trong audit: đã xóa hai tệp trên khỏi cây làm việc, xóa workflow sinh khóa, bỏ fallback trong `release.yml`. Không rewrite lịch sử Git (khóa vẫn còn trong lịch sử).
- Chưa cấu hình secrets mới, chưa tạo khóa mới, chưa phát hành release nào sau audit.

## 2. Quy trình ký mới (bắt buộc dùng GitHub Actions Secrets)

1. Tạo một keystore mới (PKCS12/JKS) ở nơi an toàn, ví dụ tên alias `lichgiadinh-release`, RSA 2048, hạn ≥ 25 năm. Không commit lên repo.
2. Mã hóa keystore sang base64 một dòng (`base64 -w0`).
3. Trên GitHub (giao diện điện thoại hoặc trình duyệt): mở repository → **Settings → Secrets and variables → Actions → New repository secret**, thêm đủ 4 secret:
   - `RELEASE_KEYSTORE_BASE64`: nội dung base64 của keystore.
   - `RELEASE_STORE_PASSWORD`: mật khẩu keystore.
   - `RELEASE_KEY_ALIAS`: alias khóa.
   - `RELEASE_KEY_PASSWORD`: mật khẩu khóa (có thể trùng store password nếu keystore PKCS12 dùng chung).
4. Không gửi mật khẩu/keystore qua chat hay issue; chỉ dán vào ô secret của GitHub.
5. Chạy **Actions → Release Build → Run workflow**, chọn nhánh `main` (hoặc nhánh đã merge), `build_release=true`.
   - Nếu thiếu bất kỳ secret nào: workflow chỉ tạo APK debug và ghi rõ secret còn thiếu; **không** tạo release APK/AAB và **không** đăng GitHub Release.
   - Nếu đủ: workflow ký `LichViet-release.apk`/`LichViet.aab`, chạy `apksigner verify --print-certs`, lưu `apksigner-release.txt` (chứa digest chứng thư công khai) và đăng GitHub Release `v<versionName>`.
6. Trước khi phát hành bản kế tiếp, cần tăng `versionCode` (hiện tại 11) trong `app/build.gradle.kts` và cập nhật `versionName`/User-Agent; không hạ versionCode.
7. Kiểm tra digest chứng thư trong `apksigner-release.txt` giống nhau giữa các bản release cùng khóa; lưu lại để đối chiếu.

### Tạo khóa khi không có máy tính

- Có thể dùng **GitHub Codespaces** (trình duyệt trên điện thoại) hoặc một máy tính tin cậy để chạy `keytool`/`base64`, rồi dán vào 4 secret. Không tạo khóa bằng workflow commit vào repo như trước.
- Nếu chưa có khóa mới, tiếp tục dùng APK debug để kiểm thử; **không** phát hành release mới bằng khóa cũ đã lộ.

## 3. Tính liên tục chữ ký với bản 0.11.0 (quan trọng)

Android chỉ cho cài đè bản mới lên app đang cài nếu chữ ký khớp. Có 3 lựa chọn:

### Phương án A — Khóa mới, không có lineage (đơn giản, an toàn hơn nhưng mất dữ liệu khi nâng cấp)

- Người dùng cài `LichViet-release.apk` mới phải gỡ bản 0.11.0 trước (hoặc Android báo chữ ký khác).
- Gỡ app xóa dữ liệu cục bộ (sự kiện, cài đặt, hồ sơ tuổi, văn khấn) vì chưa có xuất/nhập.
- Cập nhật trong app từ 0.11.0 bằng khóa mới sẽ mở trình cài đặt nhưng cài đặt sẽ thất bại cho tới khi gỡ bản cũ; người dùng cần được thông báo.
- Sau khi cài bản mới ký khóa mới, các bản sau dùng cùng khóa đó sẽ cập đè bình thường.

### Phương án B — Khóa mới + chứng thư xoay khóa APK Signature Scheme v3 (giữ dữ liệu trên Android 9+)

- Tạo `lineage` từ khóa cũ sang khóa mới bằng `apksigner rotate` (cần keystore cũ, vốn công khai trong lịch sử). Workflow hiện tại dùng `signingConfig` của Gradle nên chưa tự ký bằng lineage; cần một bước `apksigner sign --lineage ...` hoặc cấu hình tương ứng và kiểm chứng trước khi phát hành.
- Android 9+ (gồm Xiaomi Android 13) chấp nhận cài đè từ app ký khóa cũ sang APK ký khóa mới nếu APK có lineage chứa khóa cũ làm tổ tiên.
- Cần kiểm thử thực tế: cài 0.11.0 → cài bản mới có lineage → xác nhận giữ dữ liệu; thử cài bản mới không có lineage để thấy lỗi chữ ký.
- Hạn chế: khóa cũ đã lộ, kẻ có khóa cũ vẫn có thể tạo lineage của riêng họ hoặc ký bản mạo danh khóa cũ; xoay khóa giảm rủi ro dài hạn nhưng không xóa bỏ hoàn toàn rủi ro từ bản 0.11.0.

### Phương án C — Tiếp tục dùng khóa cũ (không khuyến nghị)

- Giữ được cập đè nhưng khóa và mật khẩu đã công khai; bất kỳ ai cũng ký được bản giả mạo.
- Chỉ nên dùng tạm nếu chưa thể tạo khóa mới, và ghi rõ trong release notes.

## 4. Rewrite lịch sử Git (tùy chọn, không bắt buộc)

- Có thể dùng `git filter-repo`/BFG để xóa `signing/` khỏi mọi commit rồi force-push; hoặc coi như mất lịch sử cũ.
- Ảnh hưởng: đổi SHA toàn bộ commit/tag (nếu rewrite tag), các clone/fork/PR đang mở cần reset; link Actions cũ trỏ SHA cũ vẫn xem được nhưng không còn khớp commit mới; cần backup nhánh/bản sao trước; không ảnh hưởng file APK/AAB đã đăng trên Releases.
- Không làm khóa cũ bí mật trở lại (đã công khai trước đó); chỉ giảm phơi bày tiếp theo.
- Nếu chủ dự án muốn làm: tạo backup/tag, thông báo trước, không force-push đè thay đổi mới; hoặc chỉ xóa các tệp ở commit mới như hiện tại là đủ an toàn hơn và ít rủi ro.

## 5. Kiểm tra trước khi phát hành release kế tiếp

- [ ] Đủ 4 secrets, không còn tệp khóa trong repo/artifact (trừ keystore tạm đã xóa).
- [ ] `release.yml` chạy `build_release=true` tạo APK/AAB, `apksigner verify` đạt, digest chứng thư ghi nhận.
- [ ] Quyết định Phương án A hoặc B; nếu B: có lineage và test cập đè giữ dữ liệu trên emulator/thiết bị thật.
- [ ] Tăng `versionCode`/`versionName`, cập nhật changelog; không sửa `applicationId`.
- [ ] Cài thử bản release trên máy Xiaomi Android 13, kiểm tra dữ liệu, nhắc lịch, widget, cập nhật trong app.
- [ ] Chỉ sau đó mới dùng nút `build_release=true` để đăng GitHub Release mới (workflow tự đăng khi đủ secrets).
