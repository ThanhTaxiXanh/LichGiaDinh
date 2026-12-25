# Lịch Gia Đình

Ứng dụng Android tiếng Việt, package `vn.lichgiadinh.calendar`. Phạm vi 0.11.0 gồm lịch âm dương, giờ hoàng đạo, tiết khí, đếm ngược các dịp trong lịch, thời tiết và AQI Open-Meteo kèm cache ngoại tuyến, quản lý sự kiện âm dương lặp lại lưu cục bộ, nhắc lịch cục bộ cho sự kiện, mùng 1, ngày rằm và giao thừa, Cài đặt giao diện (8 bảng màu, sáng/tối/hệ thống) và cấu hình lịch, mục Tuổi của bạn (Can Chi, con giáp, ngũ hành nạp âm, tam hợp, lục hợp, tương xung), mục Văn khấn với 8 bài khấn cổ truyền tự điền ngày âm, năm Can Chi, tên chủ lễ và địa chỉ lưu cục bộ, widget màn hình chính hiển thị ngày dương, ngày âm, Can Chi, ngày lễ và sự kiện sắp tới theo kích thước, cùng quy trình kiểm thử instrumented trên emulator, công cụ cập nhật ứng dụng thủ công trong app và chế độ tự động cập nhật từ GitHub Releases với khóa ký release cố định, không tài khoản. Ứng dụng chỉ gọi mạng khi bạn tìm địa điểm, dùng vị trí/làm mới thời tiết hoặc kiểm tra/tải cập nhật; không gửi dữ liệu cá nhân khi kiểm tra cập nhật. Bản miễn phí Open-Meteo hiện dành cho mục đích phi thương mại; xem điều kiện thương mại trong tài liệu kiến trúc. Phiên bản dự kiến không phải chứng nhận đã phát hành.

- [Đặc tả](docs/specifications/FEATURES.md) · [Giao diện](docs/specifications/UI_SPEC.md) · [Quy tắc văn khấn](docs/specifications/PRAYERS.md)
- [Kiến trúc](docs/architecture/ARCHITECTURE.md) · [Dữ liệu](docs/architecture/DATABASE.md)
- [Kiểm thử và nguồn ngày chuẩn](docs/testing/TEST_PLAN.md) · [Tải bản debug trên điện thoại](docs/release/RELEASE_PROCESS.md) · [Hướng dẫn kiểm thử máy thật](docs/testing/DEVICE_TEST_GUIDE.md) · [Changelog](docs/release/CHANGELOG.md)
- [Trạng thái và giới hạn kiểm chứng](docs/progress/PHASE_REPORT.md)

GitHub Actions dùng Linux, JDK 17, Android SDK 35 và Gradle Wrapper 8.11.1. Bản kiểm thử chỉ được cung cấp khi workflow tương ứng đã thành công trên đúng commit. Không cần máy tính.
