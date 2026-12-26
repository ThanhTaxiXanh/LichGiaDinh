# Lưu trữ cục bộ

Room `calendar.db`, schema 4 (nâng từ schema 3 bằng `MIGRATION_3_4`, từ schema 2/1 qua các migration trước, không xóa dữ liệu). Bảng `holidays` giữ nguyên: khóa chuỗi `id`, `lunar` (âm/dương), `month`, `day`, `title`. Dữ liệu cố định theo năm; không tính lịch nghỉ bù, không lặp lễ vào tháng nhuận. Nạp lần đầu bằng insert IGNORE theo khóa, đọc danh mục nhỏ trong một truy vấn. Khi không đọc được DB dùng danh mục đóng gói và cho biết trạng thái. Xuất schema qua KSP trong artifact báo cáo; thay đổi cấu trúc sau này cần migration, không xóa dữ liệu để sửa lỗi.

Preferences DataStore `calendar`: khóa `last_day` (Long, epochDay) lưu ngày chọn, `opened_on` lưu ngày Việt Nam khi chọn. Khôi phục cùng ngày; khi mở mới vào ngày khác về hôm nay. Không có dữ liệu hoặc lỗi đọc thì dùng hôm nay. SavedStateHandle ưu tiên trong phiên hiện tại. Không lưu thông tin nhận dạng, tắt sao lưu ứng dụng.

## Cache thời tiết — schema 2

- `weather_cache`: một dòng khóa `id = 1` chứa địa điểm (`placeName`, `latitude`, `longitude`), `fetchedAtMillis`, `timezone`, thời điểm và giá trị hiện tại (nhiệt độ, cảm giác, ẩm, gió, mã WMO, UV, ngày/đêm), cùng AQI, thời điểm AQI, PM2.5, PM10 (các trường AQI cho phép NULL).
- `weather_days`: khóa ghép (`cacheId`, `date`), mã WMO, cao/thấp, UV tối đa.
- `weather_hours`: khóa ghép (`cacheId`, `time`), nhiệt độ, mã WMO, xác suất mưa, UV.
- `WeatherDao.replace` chạy trong `@Transaction`: xóa ngày/giờ cũ, ghi đè ảnh chụp và chèn ngày/giờ mới. Đọc cache bỏ qua dòng ngày/giờ hỏng định dạng thay vì bịa dữ liệu. Nếu ghi cache thất bại sau khi tải mạng, UI vẫn hiển thị ảnh chụp mới và cảnh báo chưa lưu được. Lỗi mạng không xóa ảnh chụp cũ.

## Sự kiện — schema 3

- `events`: `id` khóa chính tự tăng, `title`, `note`, `lunar` (0 dương/1 âm), `year`, `month`, `day` lưu ngày gốc theo loại lịch, `leap` lưu cờ tháng nhuận gốc, `repeatRule` lưu `NONE/DAILY/WEEKLY/MONTHLY/YEARLY`, `reminderDaysBefore` nullable lưu số ngày nhắc trước (NULL không nhắc, 0 đúng ngày, 1–30 trước N ngày). Không lưu ngày dương suy diễn cho sự kiện âm để tránh sai khi đổi năm; `EventEngine` tính lại từ ngày âm gốc. `EventDao.observeAll` phát `Flow` để các màn hình cập nhật đồng bộ; `insert` trả id mới, `update` giữ nguyên id, `delete` theo id. `MIGRATION_2_3` tạo bảng sự kiện; `MIGRATION_3_4` thêm cột `reminderDaysBefore` bằng `ALTER TABLE`, giữ dữ liệu sự kiện cũ với giá trị NULL. Có kiểm thử Robolectric `CalendarMigrationTest` tạo database thô ở schema 1/2/3 rồi mở Room với đủ migration lên schema 4, kiểm tra dữ liệu lễ/weather_cache/events còn nguyên và cột mới dùng được; chưa kiểm thử nâng cấp schema 2/3→4 trên máy thật.

## Cài đặt nhắc — DataStore `reminders`

DataStore riêng `reminders` lưu `time_minutes` (Int, mặc định 480 = 08:00), `remind_first_day`, `remind_full_moon`, `remind_new_year_eve` (Boolean, mặc định false) và `scheduled_tokens` (tập chuỗi khóa nhắc đã lập). Tập khóa này cho phép bộ lập lịch hủy đúng PendingIntent cũ trước khi lập lại, kể cả sau khi tiến trình bị dừng hoặc thiết bị khởi động lại. Không lưu nội dung thông báo hay dữ liệu cá nhân ngoài máy.

## Cài đặt giao diện và lịch — DataStore `settings`

DataStore riêng `settings` lưu các khóa chuỗi: `palette` (mặc định `XANH_NGOC`), `theme_mode` (`SYSTEM`), `lunar_month_style` (`NUMBER`), `week_start` (`MONDAY`), `timezone` (`VIETNAM` = Asia/Ho_Chi_Minh UTC+7), `language` (`VIETNAMESE`), `start_tab` (`TODAY`). Giá trị thiếu hoặc tên enum hỏng được đọc an toàn về mặc định, không làm hỏng ứng dụng. Room schema vẫn là 4; không cần migration mới cho các cấu hình này. Dữ liệu khôi phục sau khi tiến trình bị dừng nhờ đọc lại DataStore; có kiểm thử ghi rồi mở DataStore mới trên cùng tệp bằng Robolectric.

## Hồ sơ tuổi — DataStore `birth`

DataStore riêng `birth` lưu `birth_kind` (`solar` hoặc `lunar`), `birth_solar_epoch_day` (Long) hoặc `birth_lunar_year` (Int). Lưu ngày dương xóa khóa năm âm và ngược lại. Không lưu dữ liệu suy diễn như Can Chi/nạp âm; các giá trị này tính lại từ module `astrology-engine` theo ngày hiện tại và múi giờ đã chọn. Không có dữ liệu ngày sinh gửi ra mạng hay sao lưu đám mây.

## Thông tin khấn — DataStore `prayer`

DataStore riêng `prayer` lưu hai khóa chuỗi `host_name` (tên chủ lễ/người khấn) và `address` (địa chỉ địa phương), cắt khoảng trắng khi ghi; thiếu khóa thì rỗng. Nội dung tám bài khấn được đóng gói có cấu trúc trong mã nguồn (`PrayerLibrary`), không lưu DB; câu xưng danh được ghép lại mỗi lần hiển thị từ hồ sơ và ngày chọn nên không lưu bản đã điền. Không gửi dữ liệu khấn ra mạng, không sao lưu đám mây; Room vẫn schema 4.

## Widget màn hình chính — 0.9

Widget không có bảng hay tập tin lưu trữ riêng: mỗi lần cập nhật, provider đọc lại DataStore `settings` (bảng màu, chế độ, múi giờ, kiểu tháng âm), danh mục ngày lễ và `events` từ Room rồi dựng lại `RemoteViews`. Vì vậy sửa sự kiện hoặc đổi cài đặt có hiệu lực ngay sau khi widget được làm mới, không cần migration hay đồng bộ dữ liệu; Room vẫn schema 4. Trạng thái kích thước do launcher quản lý qua `AppWidgetManager` options, không lưu trong ứng dụng.

## Cập nhật ứng dụng — 0.11

DataStore `settings` thêm khóa Boolean `auto_update` (mặc định false) cho chế độ tự động cập nhật. Bản cập nhật tải về nằm ở `filesDir/updates/LichViet-release.apk`, kiểm tra SHA-256/kích thước trước khi dùng và bị xóa khi cài bản mới; không lưu lịch sử kiểm tra hay thông tin tài khoản. Không có thay đổi Room (vẫn schema 4).
