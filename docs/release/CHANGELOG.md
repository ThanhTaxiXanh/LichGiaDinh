# Changelog Lịch Gia Đình

## Chưa phát hành — Audit và củng cố bảo mật (nhánh `ai/audit-remediation`)

- Loại khóa ký release công khai khỏi cây mã nguồn (`signing/release.keystore.b64`, `signing/signing.properties`) và bỏ workflow tự sinh khóa; `release.yml` chỉ ký bằng 4 GitHub Actions Secrets, không fallback khóa công khai, không đăng GitHub Release khi thiếu secrets.
- Thêm xác minh chữ ký, package và versionCode của APK cập nhật so với ứng dụng đang cài (`AndroidApkVerifier`) sau khi kiểm tra SHA-256; kiểm tra APK và manifest cùng origin.
- Thêm workflow `Security Audit` kiểm tra không còn khóa ký trong repo, mẫu mật khẩu hardcoded, quyền workflow và allowlist quyền Android.
- Thêm kiểm thử migration Room 1→4, 2→4, 3→4; mở rộng bộ ngày Tết độc lập 2000–2030; kiểm thử từ chối APK sai chữ ký.
- Sửa múi giờ nhắc lịch sau khi tiến trình khởi động lại: đọc lại múi giờ đã lưu trước khi lập lịch.
- Kiểm thử instrumented chạy trên emulator API 33 và 34 với artifact tách theo API.
- Chưa tăng `versionCode`/`versionName` (vẫn 0.11.0/11) vì chưa phát hành bản mới; khóa ký cũ bị lộ và phương án chuyển đổi ghi tại `docs/release/SIGNING_ROTATION.md`.

## 0.11.0 (11) — Cập nhật trong app và khóa ký release cố định

- Thêm mục Cập nhật ứng dụng trong Cài đặt: kiểm tra bản phát hành mới nhất trên GitHub Releases, tải và xác minh SHA-256 `LichViet-release.apk`, mở trình cài đặt Android để cập nhật thủ công.
- Thêm chế độ Tự động cập nhật: kiểm tra khi mở ứng dụng và mỗi ngày, tự tải bản mới và gửi thông báo để xác nhận cài đặt; lưu trong DataStore.
- Thêm workflow `setup-release-signing.yml` tạo khóa ký release cố định dùng chung cho các bản cập nhật (ưu tiên 4 secrets GitHub Actions nếu được cấu hình); `release.yml` ký release, tạo `update.json` và đăng GitHub Release mới nhất.
- Không gửi dữ liệu cá nhân khi kiểm tra cập nhật; Android luôn hỏi xác nhận trước khi cài.

## 0.10.0 (10) — Tải, cài và phát hành nội bộ

- Thêm kiểm thử instrumented trên emulator Android qua `android-instrumented-tests.yml`: mở ứng dụng ở chế độ máy bay, duyệt năm tab, chuyển tháng lịch, tạo/xóa sự kiện, lưu tuổi, đọc chính sách riêng tư, mở và sao chép văn khấn; lưu báo cáo kiểm thử, logcat và ảnh chụp khi có thể.
- Thêm `release.yml` kiểm tra hồi quy (biên dịch, kiểm thử đơn vị, lint), luôn tạo và xác minh APK debug kèm phiên bản, số build, kích thước, SHA-256, changelog, báo cáo và liên kết tải; chỉ tạo `LichViet-release.apk` và `LichViet.aab` đã ký khi được yêu cầu và có đủ secrets ký release.
- Thêm hướng dẫn tải, cài, nâng cấp và kiểm thử trên máy thật tại `docs/testing/DEVICE_TEST_GUIDE.md`.
- Không tự đăng Google Play; không tuyên bố ổn định khi thiếu bằng chứng trên thiết bị thật.

## 0.9.0 (9) — Widget màn hình chính

- Thêm widget Lịch Gia Đình hiển thị ngày dương, ngày âm, Can Chi, ngày lễ và sự kiện sắp tới theo kích thước nhỏ/vừa/lớn; dùng chung bảng màu, chế độ sáng/tối, múi giờ và dữ liệu ứng dụng.
- Chạm widget mở ứng dụng đúng ngày đang hiển thị; tự cập nhật theo nửa đêm, đổi ngày/giờ/múi giờ, khởi động lại, mở ứng dụng và khi sửa sự kiện hoặc cài đặt.

## 0.8.0 (8) — Văn khấn

- Thêm tám bài văn khấn cổ truyền có nguồn biên soạn rõ ràng, tìm kiếm không dấu, chi tiết, sao chép và chia sẻ.
- Tự điền ngày âm, ngày dương, năm Can Chi và câu xưng danh theo tên chủ lễ/địa chỉ lưu cục bộ; thiếu dữ liệu vẫn đọc được, không để lại ký hiệu mẫu.

## 0.7.0 (7) — Tuổi và ngũ hành

- Thêm mục Tuổi của bạn trong Cài đặt: nhập ngày sinh dương hoặc năm sinh âm, lưu cục bộ, hiển thị tuổi dương và tuổi mụ, Can Chi, con giáp, ngũ hành nạp âm, tam hợp, lục hợp, tương xung.
- Tách module thuần Kotlin `astrology-engine`, kiểm thử sinh sát Tết, không gửi dữ liệu sinh qua mạng.

## 0.6.0 (6) — Giao diện và cấu hình

- Tám bảng màu, chế độ Sáng/Tối/Theo hệ thống, đổi tên tháng âm, đầu tuần, múi giờ, ngôn ngữ English cho điều hướng/Cài đặt và tab mở đầu.
- Thêm thông tin ứng dụng, chính sách riêng tư và giấy phép thư viện.

## 0.5.0 (5) — Nhắc lịch

- Nhắc sự kiện đúng ngày hoặc trước 1–3 ngày/tùy chỉnh, giờ mặc định 08:00; bật tắt nhắc mùng 1, rằm, giao thừa; quyền thông báo/báo thức chính xác, khôi phục sau khởi động lại.

## 0.4.0 (4) — Sự kiện âm dương

- Quản lý sự kiện âm/dương lặp lại theo ngày, tuần, tháng, năm; chi tiết, sửa, xóa, ghi chú và đồng bộ Hôm nay/Lịch.

## 0.3.0 (3) — Thời tiết và AQI

- Thời tiết và chất lượng không khí Open-Meteo, cache Room ngoại tuyến, tìm địa điểm hoặc dùng vị trí theo ngữ cảnh, xử lý lỗi/timeout/thử lại.

## 0.2.0 (2) — Giờ hoàng đạo và tiết khí

- Bảng 12 giờ hoàng đạo/hắc đạo, giờ tốt kế tiếp, Can Chi ngày/tháng/năm, tiết khí, tuổi hợp/xung và đếm ngược dịp.

## 0.1.0 — Lịch âm dương ngoại tuyến

- Lịch Việt Nam UTC+7 hai chiều, tháng nhuận, màn Hôm nay và lịch tháng, ngày lễ; nền tảng Android Kotlin/Compose, Room, DataStore và GitHub Actions.
