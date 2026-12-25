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
