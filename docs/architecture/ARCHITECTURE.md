# Kiến trúc 0.1

`app` (min 26, target 35) phụ thuộc `calendar-engine` (Kotlin JVM, JDK 17). `java.time.LocalDate` biểu diễn ngày dân sự không gắn giờ; thuần JVM không có Context, Room hay Compose. Khi chuyển nền tảng, ánh xạ hợp đồng năm/tháng/ngày/cờ nhuận và dùng lại fixture CSV; không giả định mã JVM chạy được trên iOS.

`Application` sở hữu đồ thị phụ thuộc thủ công, một Room và DataStore duy nhất. Factory cấp repository qua constructor ViewModel phạm vi Activity. Một dòng trạng thái bất biến cho hai đích Navigation Compose. Khôi phục lựa chọn qua SavedStateHandle, không ghi trạng thái vuốt vào DB. Không để Composable truy vấn hoặc tính lịch. Mô hình tháng tính ở Default; Room và DataStore thực hiện I/O bất đồng bộ. Ngày Việt Nam lấy theo UTC+07:00, không phụ thuộc múi giờ máy.

## Tính lịch

Dùng quy tắc thiên văn lịch Việt hiện đại: ngày địa phương chứa sóc bắt đầu tháng, tháng chứa đông chí là tháng 11. Giữa hai tháng 11 nếu có 13 tháng, tháng đầu tiên không có trung khí lặp số tháng trước. So sánh cung 30° của Mặt Trời lúc bắt đầu hai ngày sóc liên tiếp, không so trực tiếp thời điểm hai hiện tượng. Chỉ số ngày Julius nguyên tại trưa dùng cho Can Chi ngày. Cờ nhuận là một phần khóa tháng, không suy đoán khi đổi ngược.

Cơ sở toán: Jean Meeus, *Astronomical Algorithms*, ấn bản 2, chương 25 và 49. Đây là xấp xỉ, đặc biệt nhạy khi hiện tượng gần nửa đêm. Khung sử dụng là lịch UTC+7 quy ước, không tái hiện các múi giờ lịch sử từng vùng. Không dùng dữ liệu lịch Trung Quốc làm chuẩn.
