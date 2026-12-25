# Chính sách riêng tư — Lịch Gia Đình

Lịch Gia Đình lưu ngày chọn, sự kiện cá nhân, cài đặt nhắc, cài đặt giao diện/lịch, thông tin tuổi (ngày sinh dương hoặc năm sinh âm) và thông tin khấn (tên chủ lễ, địa chỉ) trực tiếp trên thiết bị. Ứng dụng không yêu cầu tài khoản, không có quảng cáo, không dùng SDK theo dõi và không có máy chủ của dự án.

Khi người dùng tìm địa điểm, dùng GPS hoặc làm mới thời tiết, tọa độ địa điểm được gửi tới Open-Meteo (Weather, Air Quality, Geocoding API); kết quả được lưu cục bộ. Ngày sinh, thông tin khấn, sự kiện và dữ liệu lịch không được gửi tới Open-Meteo. Vị trí chỉ được lấy khi người dùng bấm nút và cấp quyền. Sao chép và chia sẻ bài khấn chỉ đưa văn bản vào bộ nhớ tạm hoặc ứng dụng do người dùng chọn. Widget màn hình chính đọc cùng dữ liệu cục bộ (cài đặt, ngày lễ, sự kiện) để hiển thị và không gọi mạng. Khi người dùng bấm Kiểm tra cập nhật hoặc bật Tự động cập nhật, ứng dụng gửi yêu cầu HTTPS tới GitHub Releases của dự án để đọc `update.json` và tải `LichViet-release.apk`; không gửi dữ liệu cá nhân, không tài khoản, và tệp cập nhật chỉ được cài khi người dùng xác nhận trong trình cài đặt Android.

Thông báo nhắc được lập cục bộ bằng AlarmManager. Ứng dụng không tự động sao lưu lên đám mây và tắt sao lưu hệ thống (`allowBackup=false`). Xóa dữ liệu ứng dụng hoặc gỡ ứng dụng sẽ xóa dữ liệu cục bộ.

Dữ liệu thời tiết theo CC BY 4.0 của Open-Meteo; chất lượng không khí theo Open-Meteo / CAMS ENSEMBLE. API miễn phí Open-Meteo dành cho mục đích phi thương mại; sử dụng thương mại cần gói trả phí.
