# Lưu trữ cục bộ

Room `calendar.db`, schema 1: bảng `holidays` với khóa chuỗi `id`, `lunar` (âm/dương), `month`, `day`, `title`. Dữ liệu cố định theo năm; không tính lịch nghỉ bù, không lặp lễ vào tháng nhuận. Nạp lần đầu bằng insert IGNORE theo khóa, đọc danh mục nhỏ trong một truy vấn. Khi không đọc được DB dùng danh mục đóng gói và cho biết trạng thái. Xuất schema qua KSP trong artifact báo cáo; thay đổi cấu trúc sau này cần migration, không xóa dữ liệu để sửa lỗi.

Preferences DataStore `calendar`: khóa `last_day` (Long, epochDay) lưu ngày chọn, `opened_on` lưu ngày Việt Nam khi chọn. Khôi phục cùng ngày; khi mở mới vào ngày khác về hôm nay. Không có dữ liệu hoặc lỗi đọc thì dùng hôm nay. SavedStateHandle ưu tiên trong phiên hiện tại. Không lưu thông tin nhận dạng, không truy cập máy chủ, tắt sao lưu ứng dụng.
