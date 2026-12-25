# Lưu trữ cục bộ

Room `calendar.db`, schema 3 (nâng từ schema 2 bằng `MIGRATION_2_3`, từ schema 1 qua `MIGRATION_1_2`, không xóa dữ liệu). Bảng `holidays` giữ nguyên: khóa chuỗi `id`, `lunar` (âm/dương), `month`, `day`, `title`. Dữ liệu cố định theo năm; không tính lịch nghỉ bù, không lặp lễ vào tháng nhuận. Nạp lần đầu bằng insert IGNORE theo khóa, đọc danh mục nhỏ trong một truy vấn. Khi không đọc được DB dùng danh mục đóng gói và cho biết trạng thái. Xuất schema qua KSP trong artifact báo cáo; thay đổi cấu trúc sau này cần migration, không xóa dữ liệu để sửa lỗi.

Preferences DataStore `calendar`: khóa `last_day` (Long, epochDay) lưu ngày chọn, `opened_on` lưu ngày Việt Nam khi chọn. Khôi phục cùng ngày; khi mở mới vào ngày khác về hôm nay. Không có dữ liệu hoặc lỗi đọc thì dùng hôm nay. SavedStateHandle ưu tiên trong phiên hiện tại. Không lưu thông tin nhận dạng, tắt sao lưu ứng dụng.

## Cache thời tiết — schema 2

- `weather_cache`: một dòng khóa `id = 1` chứa địa điểm (`placeName`, `latitude`, `longitude`), `fetchedAtMillis`, `timezone`, thời điểm và giá trị hiện tại (nhiệt độ, cảm giác, ẩm, gió, mã WMO, UV, ngày/đêm), cùng AQI, thời điểm AQI, PM2.5, PM10 (các trường AQI cho phép NULL).
- `weather_days`: khóa ghép (`cacheId`, `date`), mã WMO, cao/thấp, UV tối đa.
- `weather_hours`: khóa ghép (`cacheId`, `time`), nhiệt độ, mã WMO, xác suất mưa, UV.
- `WeatherDao.replace` chạy trong `@Transaction`: xóa ngày/giờ cũ, ghi đè ảnh chụp và chèn ngày/giờ mới. Đọc cache bỏ qua dòng ngày/giờ hỏng định dạng thay vì bịa dữ liệu. Nếu ghi cache thất bại sau khi tải mạng, UI vẫn hiển thị ảnh chụp mới và cảnh báo chưa lưu được. Lỗi mạng không xóa ảnh chụp cũ.

## Sự kiện — schema 3

- `events`: `id` khóa chính tự tăng, `title`, `note`, `lunar` (0 dương/1 âm), `year`, `month`, `day` lưu ngày gốc theo loại lịch, `leap` lưu cờ tháng nhuận gốc, `repeatRule` lưu `NONE/DAILY/WEEKLY/MONTHLY/YEARLY`. Không lưu ngày dương suy diễn cho sự kiện âm để tránh sai khi đổi năm; `EventEngine` tính lại từ ngày âm gốc. `EventDao.observeAll` phát `Flow` để các màn hình cập nhật đồng bộ; `insert` trả id mới, `update` giữ nguyên id, `delete` theo id. `MIGRATION_2_3` chỉ tạo bảng mới, không đổi bảng thời tiết hay ngày lễ. Chưa kiểm thử nâng cấp schema 2→3 trên máy thật; có kiểm thử Room đóng/mở lại ở schema 3 bằng Robolectric.
