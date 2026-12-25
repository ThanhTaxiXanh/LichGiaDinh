# Bản cài thử trên điện thoại

1. Đăng nhập GitHub và mở [Actions](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions). Chọn lần **Android CI** thành công của đúng commit hoặc **Android Build → Run workflow** trên nhánh có workflow. Hai luồng dùng chung quy trình. Kiểm tra mục Summary để đọc package, phiên bản, số build, kích thước theo byte và SHA-256.
2. Ở Artifacts tải `LichViet-debug` và giải nén. `android-reports` chứa kết quả kiểm thử và lint. Không cài bản từ nguồn khác.
3. Trên Android 8 trở lên, chạm `LichViet-debug.apk`. Nếu được hỏi, chỉ bật quyền cài từ nguồn này cho trình quản lý tệp trong lúc cài rồi tắt lại. Mở Lịch Gia Đình khi đang tắt mạng.

Phiên bản nguồn 0.1.0 (1). Chữ ký debug của runner có thể khác giữa các lần chạy; không ghi đè được bản khác chữ ký. Không xóa dữ liệu để ép cập nhật. Mốc này không sử dụng khóa phát hành, không tạo AAB hoặc phát hành lên Google Play.
