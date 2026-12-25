# Kiến trúc 0.1

`app` (min 26, target 35) phụ thuộc `calendar-engine` (Kotlin JVM, JDK 17). `java.time.LocalDate` biểu diễn ngày dân sự không gắn giờ; thuần JVM không có Context, Room hay Compose. Khi chuyển nền tảng, ánh xạ hợp đồng năm/tháng/ngày/cờ nhuận và dùng lại fixture CSV; không giả định mã JVM chạy được trên iOS.

`Application` sở hữu đồ thị phụ thuộc thủ công, một Room và DataStore duy nhất. Factory cấp repository qua constructor ViewModel phạm vi Activity. Một dòng trạng thái bất biến cho hai đích Navigation Compose. Khôi phục lựa chọn qua SavedStateHandle, không ghi trạng thái vuốt vào DB. Không để Composable truy vấn hoặc tính lịch. Mô hình tháng tính ở Default; Room và DataStore thực hiện I/O bất đồng bộ. Ngày Việt Nam lấy theo UTC+07:00, không phụ thuộc múi giờ máy.

## Tính lịch

Dùng quy tắc thiên văn lịch Việt hiện đại: ngày địa phương chứa sóc bắt đầu tháng, tháng chứa đông chí là tháng 11. Giữa hai tháng 11 nếu có 13 tháng, tháng đầu tiên không có trung khí lặp số tháng trước. So sánh cung 30° của Mặt Trời lúc bắt đầu hai ngày sóc liên tiếp, không so trực tiếp thời điểm hai hiện tượng. Chỉ số ngày Julius nguyên tại trưa dùng cho Can Chi ngày. Cờ nhuận là một phần khóa tháng, không suy đoán khi đổi ngược.

Cơ sở toán: Jean Meeus, *Astronomical Algorithms*, ấn bản 2, chương 25 và 49. Đây là xấp xỉ, đặc biệt nhạy khi hiện tượng gần nửa đêm. Khung sử dụng là lịch UTC+7 quy ước, không tái hiện các múi giờ lịch sử từng vùng. Không dùng dữ liệu lịch Trung Quốc làm chuẩn.


## Giờ và tiết khí — 0.2

`AuspiciousHours` dùng 12 chi và chỉ số ngày chung với Can Chi. Bảng sáu cặp ngày đối chiếu [Đồ Cúng Tâm Linh](https://docungtamlinh.com.vn/gio-hoang-dao/) và [Ngày Đẹp](https://ngaydep.vn/gio-hoang-dao-la-gi-cach-tinh/). Theo hệ này, Tý là [23:00 hôm trước, 01:00); khoảng tiếp theo tính cả giờ bắt đầu, không tính giờ kết thúc. Từ 23:00 xem bảng của ngày kế, không đổi ngày dân sự. Giờ tốt tiếp theo phải bắt đầu sau thời điểm đang xem và được tính lại theo bảng mới nếu qua ngày. Không hiệu chỉnh giờ mặt trời địa phương.

Tuổi hợp lấy hai chi còn lại của nhóm tam hợp (cách 4 và 8 chi); tuổi xung lấy chi đối diện theo lục xung (cách 6 chi), theo [bảng Bát Tự VN](https://www.bat-tu.vn/blog/luc-hop-luc-xung-12-dia-chi). Chỉ xét chi ngày dân sự, không luận giải cá nhân hay đưa ra dự báo khoa học.

`SolarTerms` chia kinh độ biểu kiến của Mặt Trời thành 24 cung 15°, từ Xuân phân ở 0°. Với ngày chuyển tiết, tìm nhị phân phút đầu thuộc cung mới trong giờ Việt Nam. Dùng cùng công thức Meeus với lịch âm, giữ bước 30° tại 00:00 cho trung khí. Giờ giao tiết là xấp xỉ; độ phân giải một phút không đồng nghĩa sai số một phút.
