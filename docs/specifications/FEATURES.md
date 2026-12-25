# Phạm vi lịch ngoại tuyến

Hai đích Hôm nay và Lịch dùng chung ngày. Hôm nay mở ngày Việt Nam khi chưa có lựa chọn, vuốt trái sang ngày sau, phải về ngày trước hoặc dùng nút. Hiển thị ngày dương, thứ, ngày âm, tháng thường/nhuận, độ dài tháng, Can Chi ngày/tháng/năm và các dịp trong ngày. Có thao tác trở về ngày hiện hành.

Lịch là lưới thứ Hai đến Chủ nhật. Chọn ngày cập nhật thông tin ngay dưới lưới và trên Hôm nay. Chuyển tháng giữ số ngày nếu có, nếu không lấy ngày cuối. Phân biệt hôm nay, lựa chọn, Chủ nhật, mùng 1, rằm, lễ cố định. Tháng nhuận vẫn có mùng 1 và rằm. Danh mục ngày lễ chỉ để tham khảo, không xác định ngày nghỉ làm.

Phạm vi giao diện 1900–2100 dương lịch. Trả lỗi đầu vào khi ngày âm không tồn tại, kể cả ngày 30 tháng thiếu và cờ nhuận sai. Không tự chuẩn hóa sang ngày khác. Giới hạn đối chiếu độc lập ghi trong kế hoạch kiểm thử.


## Hôm nay — 0.2

Bảng giờ có 12 khung, mỗi khung ghi chi, giờ và hoàng đạo/hắc đạo. Ngày hiện tại có đồng hồ và giờ hoàng đạo kế tiếp, kể cả sang ngày mới. Giờ Tý theo bảng ngày sau từ 23:00, đổi ngày lịch lúc 00:00 UTC+7. Khi duyệt ngày khác, chỉ hiện bảng giờ của ngày đó. Can Chi có thêm tiết khí hiện tại (đầu ngày nếu đang duyệt ngày khác), giờ chuyển tiết gần đúng khi có và tuổi hợp/xung theo chi ngày.

Tính số ngày đến dịp gần nhất của từng loại: ngày lễ, mùng 1, rằm. Mốc tính là ngày đang xem, tính cả ngày đó. Sắp xếp theo ngày; gộp các dịp cùng ngày. Tháng nhuận vẫn có mùng 1 và rằm, lễ âm cố định chỉ tính trong tháng thường. Chạm một dịp để xem chi tiết cả hai lịch và chuyển đến ngày đó. Dừng tại 31/12/2100.


## Thời tiết và AQI — 0.3

Thêm tab Thời tiết và thẻ Thời tiết ngay dưới thẻ ngày trên Hôm nay. Người dùng nhập tên địa điểm để tìm bằng Open-Meteo Geocoding hoặc bấm Dùng vị trí của tôi; quyền vị trí chỉ được hỏi theo ngữ cảnh nút bấm, không hỏi khi mở ứng dụng. Từ chối quyền, thiếu nhà cung cấp định vị hoặc không lấy được vị trí đều có thông báo và vẫn dùng được ô nhập địa điểm.

Thời tiết lấy từ Open-Meteo Weather API; AQI (US AQI) lấy từ Open-Meteo Air Quality API. Hiển thị địa điểm, nhiệt độ, cảm giác như, trạng thái theo mã WMO, nhiệt độ cao/thấp, độ ẩm, gió, UV hiện tại, AQI và mức phân loại, dự báo theo giờ và nhiều ngày. Không tự bịa số liệu khi API thiếu trường: trường thiếu hiển thị dấu gạch, AQI thiếu hiển thị chưa có dữ liệu. Nếu AQI lỗi, thời tiết vẫn được hiển thị và lưu. Làm mới thủ công bằng nút Làm mới. Thời điểm cập nhật tính theo UTC+7; dự báo dùng giờ địa phương của địa điểm do API trả về.

Cache Room lưu một ảnh chụp gần nhất gồm địa điểm, tọa độ, thời điểm lấy, múi giờ, hiện tại, dự báo ngày và giờ. Khi mất mạng, ứng dụng hiển thị bản lưu kèm nhãn ngoại tuyến và thời điểm cập nhật; khi chưa có cache, hiển thị trạng thái trống, không có dữ liệu giả. Lỗi mạng được thử lại tối đa một lần sau lỗi kết nối hoặc HTTP 429/5xx; lỗi 4xx không thử lại; mỗi yêu cầu có timeout kết nối, đọc và tổng thời gian giới hạn.
