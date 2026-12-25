# Phạm vi lịch ngoại tuyến

Hai đích Hôm nay và Lịch dùng chung ngày. Hôm nay mở ngày Việt Nam khi chưa có lựa chọn, vuốt trái sang ngày sau, phải về ngày trước hoặc dùng nút. Hiển thị ngày dương, thứ, ngày âm, tháng thường/nhuận, độ dài tháng, Can Chi ngày/tháng/năm và các dịp trong ngày. Có thao tác trở về ngày hiện hành.

Lịch là lưới thứ Hai đến Chủ nhật. Chọn ngày cập nhật thông tin ngay dưới lưới và trên Hôm nay. Chuyển tháng giữ số ngày nếu có, nếu không lấy ngày cuối. Phân biệt hôm nay, lựa chọn, Chủ nhật, mùng 1, rằm, lễ cố định. Tháng nhuận vẫn có mùng 1 và rằm. Danh mục ngày lễ chỉ để tham khảo, không xác định ngày nghỉ làm.

Phạm vi giao diện 1900–2100 dương lịch. Trả lỗi đầu vào khi ngày âm không tồn tại, kể cả ngày 30 tháng thiếu và cờ nhuận sai. Không tự chuẩn hóa sang ngày khác. Giới hạn đối chiếu độc lập ghi trong kế hoạch kiểm thử.


## Hôm nay — 0.2

Bảng giờ có 12 khung, mỗi khung ghi chi, giờ và hoàng đạo/hắc đạo. Ngày hiện tại có đồng hồ và giờ hoàng đạo kế tiếp, kể cả sang ngày mới. Giờ Tý theo bảng ngày sau từ 23:00, đổi ngày lịch lúc 00:00 UTC+7. Khi duyệt ngày khác, chỉ hiện bảng giờ của ngày đó. Can Chi có thêm tiết khí hiện tại (đầu ngày nếu đang duyệt ngày khác), giờ chuyển tiết gần đúng khi có và tuổi hợp/xung theo chi ngày.

Tính số ngày đến dịp gần nhất của từng loại: ngày lễ, mùng 1, rằm. Mốc tính là ngày đang xem, tính cả ngày đó. Sắp xếp theo ngày; gộp các dịp cùng ngày. Tháng nhuận vẫn có mùng 1 và rằm, lễ âm cố định chỉ tính trong tháng thường. Chạm một dịp để xem chi tiết cả hai lịch và chuyển đến ngày đó. Dừng tại 31/12/2100.
