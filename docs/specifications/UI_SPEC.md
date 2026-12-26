# Giao diện lịch

Cơ sở: đặc tả chữ, không khẳng định đã đối chiếu hình ảnh từ video. Dùng Compose Material 3 tùy biến cho người Việt tra nhanh ngoài trời hoặc trong nhà. Nền sáng pha xanh, chữ xanh đen, thẻ bo 16 dp và bóng nhẹ. Chữ hệ thống theo sp, phần thông tin cuộn được, tránh vùng camera và thanh hệ thống. Nút có tên đọc được, ô ngày đọc cả hai lịch và các dấu hiệu không chỉ bằng màu.

## Direction contract

- THESIS: đọc hai lịch cùng lúc, không yêu cầu nhập ngày hoặc chuyển chế độ.
- OWN-WORLD: nền ngọc đậm, chữ trắng và xanh bạc hà cho trang ngày; lưới sáng, ô chọn tô ngọc, hôm nay viền, Chủ nhật đỏ, dấu chấm lễ và dấu trăng cho mùng 1/rằm.
- STORY: lật ngày bằng vuốt ngang hoặc mũi tên, ngày âm đổi cùng ngày dương. Chạm ô tháng đọc chi tiết bên dưới, trở lại vẫn giữ ngày.
- FIRST VIEWPORT: tên ứng dụng và hành động về hôm nay; thứ, số ngày lớn giữa hai mũi tên, tháng năm và dòng âm lịch tách bằng đường kẻ. Can Chi, độ dài tháng và dịp trong ngày ở dưới. Chuyển giữa hai màn hình bằng điều hướng gốc Android.
- FORM: bố cục theo yêu cầu, không tạo phương án thay thế. seed: none (unavailable).
- FINISH: kiểm tra màn hình thật hoặc giả lập, chữ lớn, xoay và vùng an toàn trước khi xác nhận hiển thị.


## Tra giờ trong Hôm nay

Sau thẻ ngày, hiện giờ Việt Nam và giờ hoàng đạo kế tiếp trước lưới giờ. Lưới co từ bốn xuống một cột theo chiều rộng và cỡ chữ; ghi đầy đủ trạng thái thay vì chỉ dựa vào màu. Tô nền ngọc đậm cho ô hiện tại, nền nhạt cho giờ hoàng đạo. Thẻ Can Chi bổ sung tiết khí và tuổi hợp/xung. Các dịp sắp tới là dòng điều hướng kèm ngày và đếm ngược, mở hộp thoại chi tiết có Đóng và Xem ngày.


## Thời tiết — 0.3

Điều hướng có ba mục Hôm nay, Lịch, Thời tiết; biểu tượng thời tiết là nét vẽ mặt trời sau mây, không dựa vào màu đơn thuần. Trên Hôm nay, thẻ Thời tiết nằm ngay dưới thẻ ngày: hiển thị địa điểm, biểu tượng, nhiệt độ, trạng thái, cao/thấp, AQI, thời điểm cập nhật, nhãn ngoại tuyến khi đang xem cache do lỗi mạng và nút Mở thời tiết. Khi chưa có cache, thẻ nêu rõ chưa có dữ liệu và cách bắt đầu, không hiện số liệu mẫu.

Tab Thời tiết gồm tiêu đề và nút làm mới; thẻ nhập địa điểm với ô Tìm địa điểm, nút Tìm, nút Dùng vị trí của tôi và ghi chú quyền vị trí theo ngữ cảnh. Trạng thái đang đọc cache, đang tìm, đang định vị, đang tải và làm mới đều có chỉ báo. Lỗi mạng hoặc API hiện thông báo; nếu đã có dữ liệu thì giữ dữ liệu đó và có nút Thử lại; nếu chưa có thì hiện thẻ trống. Thẻ hiện tại trình bày địa điểm, nhiệt độ, cảm giác như, trạng thái, cao/thấp, thời điểm cập nhật và bốn ô Độ ẩm, Gió, UV, AQI; lưới ô tự co từ hai xuống một cột theo chiều rộng và cỡ chữ. Dự báo giờ là hàng cuộn ngang; dự báo nhiều ngày là danh sách dọc. Ghi công Open-Meteo, CAMS ENSEMBLE và múi giờ dữ liệu ở cuối trang.


## Sự kiện — 0.4

Điều hướng có bốn mục Hôm nay, Lịch, Thời tiết, Sự kiện. Tab Sự kiện có tiêu đề, nút Thêm sự kiện toàn chiều rộng, hai thẻ Sắp tới/Đã qua, ghi chú phân loại và danh sách thẻ sự kiện gồm tên, ngày dương của lần xuất hiện, loại lịch, kiểu lặp và ghi chú điều chỉnh nếu có. Trạng thái trống nêu rõ chưa có sự kiện; đang đọc dữ liệu có vòng tiến trình. Chạm thẻ mở hộp thoại chi tiết gồm ngày gốc (Dương hoặc Âm kèm ngày dương tương ứng), kiểu lặp, lần kế tiếp hoặc trạng thái đã qua, ghi chú và các nút Sửa, Xóa, Đóng; Xóa hỏi xác nhận lần nữa.

Biểu mẫu thêm/sửa có tiêu đề, nút quay lại Hủy, ô Tên sự kiện, hai nút chọn Dương lịch/Âm lịch, ô Ngày/Tháng/Năm bàn phím số, ô Tháng nhuận chỉ bật khi năm/tháng âm có tháng nhuận, dòng xem trước ngày dương tương ứng, nút Dùng ngày hôm nay, danh sách radio Không lặp/Hằng ngày/Hằng tuần/Hằng tháng/Hằng năm, danh sách radio Nhắc nhở Không nhắc/Đúng ngày/Trước 1–3 ngày/Tùy chỉnh (ô số ngày 1–30), ô Ghi chú nhiều dòng, đoạn quy tắc điều chỉnh và nút Lưu sự kiện. Lỗi tên, ngày hoặc số ngày nhắc hiện ngay dưới trường tương ứng; khi lưu thất bại giữ biểu mẫu và hiện thông báo. Chi tiết sự kiện hiển thị thêm dòng Nhắc nhở. Trên Hôm nay, mục Sự kiện của bạn liệt kê tối đa ba lần xuất hiện kế tiếp với đếm ngược và chạm để chọn ngày; Lịch tháng thêm ký hiệu hình thoi cho ngày có sự kiện và chú giải Sự kiện.


## Cài đặt thông báo — 0.5

Điều hướng có năm mục Hôm nay, Lịch, Thời tiết, Sự kiện, Cài đặt. Tab Cài đặt gồm các thẻ cuộn dọc: Thông báo (như mục 0.5), Giao diện, Cấu hình lịch, Tuổi của bạn và Thông tin ứng dụng. Thẻ Giao diện có lưới 8 bảng màu (mỗi ô là một thẻ chọn kèm chấm màu và viền chọn; tự co về một cột khi hẹp hoặc phóng chữ lớn) và danh sách chọn Sáng/Tối/Theo hệ thống. Thẻ Cấu hình lịch có danh sách chọn Tên tháng âm (Số/Truyền thống), Thứ bắt đầu tuần (Thứ Hai/Chủ nhật), Múi giờ tính lịch (Asia/Ho_Chi_Minh/ Theo thiết bị), Ngôn ngữ (Tiếng Việt/English) và Mở ứng dụng vào (Hôm nay/Lịch/Thời tiết/Sự kiện), kèm ghi chú giải thích. Thẻ Tuổi của bạn có hai nút chọn Ngày sinh dương/Năm sinh âm; chế độ dương có dòng ngày đã chọn, nút Chọn ngày sinh mở hộp thoại bộ chọn ngày Material và nút Lưu ngày sinh; chế độ âm có ô Năm sinh âm bàn phím số và nút Lưu năm sinh; lỗi nhập hiện dưới trường. Khi đã lưu, thẻ hiển thị Tuổi dương (ghi ước tính nếu chỉ nhập năm âm), Tuổi âm (tuổi mụ), Can Chi, Con giáp, Ngũ hành nạp âm, Tam hợp, Lục hợp, Tương xung, ngày âm lịch sinh nếu có, và đoạn quy tắc ngắn. Thẻ Thông tin ứng dụng hiển thị tên, phiên bản lấy từ gói cài đặt, nhà phát triển ThanhTaxiXanh, nút Chính sách riêng tư và Giấy phép thư viện mở hộp thoại cuộn được. Khi chọn English, điều hướng năm tab và toàn bộ màn Cài đặt đổi sang tiếng Anh; phần nội dung chuyên sâu khác vẫn tiếng Việt ở bản 0.7. Quyền chỉ được xin khi người dùng bấm nút, không hiện hộp thoại hệ thống khi mới mở ứng dụng.


## Văn khấn — 0.8

Điều hướng vẫn giữ năm mục chính; trên Hôm nay thêm thẻ Văn khấn (sau thẻ Can Chi) hiển thị dịp phù hợp với ngày đang chọn nếu có và nút Mở văn khấn. Màn Văn khấn là đích riêng có nút quay lại Hôm nay, tiêu đề Văn khấn, nút Thông tin khấn, thẻ Ngày khấn gồm nút ngày trước/ngày sau, ngày dương, dòng âm lịch kèm năm Can Chi, nút Hôm nay và dòng Dịp phù hợp; thẻ tóm tắt tên chủ lễ/địa chỉ hoặc lời nhắc chưa nhập; ô Tìm bài khấn (bỏ dấu tiếng Việt vẫn tìm được) và danh sách tám thẻ bài khấn gồm tiêu đề, dịp, mô tả, nhãn Phù hợp ngày đang chọn khi khớp. Trạng thái không có kết quả hiện rõ Không tìm thấy bài khấn phù hợp; đang đọc hồ sơ có vòng tiến trình.

Chạm một bài mở màn chi tiết gồm tiêu đề, dịp và quy tắc, ngày khấn dương và âm kèm Can Chi, tóm tắt Chủ lễ/Địa chỉ (hoặc ghi chú thiếu trường nào), nút Sửa thông tin khấn, các mục Khai lễ/Người khấn/Nội dung khấn đã điền, Lễ vật gợi ý, ghi chú, nguồn, hai nút Sao chép và Chia sẻ cùng ghi chú Đã sao chép sau khi bấm. Hộp thoại Thông tin khấn có ô Tên chủ lễ, ô Địa chỉ, ghi chú chỉ lưu trên thiết bị và nút Lưu/Hủy; thiếu cả hai trường vẫn lưu được và bài khấn bỏ câu xưng danh, không còn ký hiệu mẫu. Nội dung bài khấn là tiếng Việt; các nhãn giao diện hỗ trợ English như các màn khác.


## Widget màn hình chính — 0.9

Widget Lịch Gia Đình dùng nền bo góc theo chế độ sáng/tối và màu chính của bảng màu đang chọn cho dòng thứ, ngày âm và dịp; chữ ngày dương và Can Chi dùng màu chữ tương ứng. Bố cục dọc gồm thứ, ngày dương lớn, dòng âm lịch, dòng Can Chi, dòng dịp (khi có), tiêu đề Sự kiện sắp tới và tối đa ba dòng sự kiện dạng "dd/MM · tên" hoặc dòng Chưa có sự kiện sắp tới. Kích thước nhỏ ẩn dòng dịp và khối sự kiện, rút gọn ngày âm và chỉ hiện Can Chi ngày; kích thước vừa hiện đầy đủ và một sự kiện; kích thước lớn hiện tối đa ba sự kiện. Widget hỗ trợ kéo đổi kích thước; mọi thành phần chạm vào đều mở ứng dụng ở đúng ngày widget hiển thị. Toàn bộ widget dùng tiếng Việt theo nội dung lịch.


## Cập nhật ứng dụng — 0.11

Trong Cài đặt, giữa Tuổi của bạn và Thông tin ứng dụng là thẻ Cập nhật ứng dụng gồm dòng Phiên bản hiện tại (tên và số build), công tắc Tự động cập nhật kèm giải thích kiểm tra khi mở ứng dụng và mỗi ngày, nút Kiểm tra cập nhật toàn chiều rộng, dòng tiến trình Đang kiểm tra/Đang tải, khối Có bản mới (tên, build, ghi chú rút gọn) cùng nút Tải và cập nhật hoặc Cài đặt bản cập nhật khi đã tải, các dòng thông báo/lỗi và ghi chú nguồn GitHub, quyền cài đặt và xác nhận của Android; khi tải về, ứng dụng kiểm tra SHA-256, kích thước, package, versionCode và chữ ký APK, lỗi sai chữ ký hiển thị trong dòng lỗi. Nhãn giao diện hỗ trợ English như các mục Cài đặt khác.
