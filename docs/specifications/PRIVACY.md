# Chính sách riêng tư — Lịch Gia Đình

Lịch Gia Đình lưu ngày chọn, sự kiện cá nhân, cài đặt nhắc, cài đặt giao diện/lịch và thông tin cá nhân hóa (khi có) trực tiếp trên thiết bị. Ứng dụng không yêu cầu tài khoản, không có quảng cáo, không dùng SDK theo dõi và không có máy chủ của dự án.

Khi người dùng tìm địa điểm, dùng GPS hoặc làm mới thời tiết, tọa độ địa điểm được gửi tới Open-Meteo (Weather, Air Quality, Geocoding API); kết quả được lưu cục bộ. Ngày sinh, sự kiện và dữ liệu lịch không được gửi tới Open-Meteo. Vị trí chỉ được lấy khi người dùng bấm nút và cấp quyền.

Thông báo nhắc được lập cục bộ bằng AlarmManager. Ứng dụng không tự động sao lưu lên đám mây và tắt sao lưu hệ thống (`allowBackup=false`). Xóa dữ liệu ứng dụng hoặc gỡ ứng dụng sẽ xóa dữ liệu cục bộ.

Dữ liệu thời tiết theo CC BY 4.0 của Open-Meteo; chất lượng không khí theo Open-Meteo / CAMS ENSEMBLE. API miễn phí Open-Meteo dành cho mục đích phi thương mại; sử dụng thương mại cần gói trả phí.
