# Văn khấn và nguồn sử dụng — 0.8

Mục Văn khấn cung cấp tám bài khấn cổ truyền Việt Nam, lưu hoàn toàn ngoại tuyến trong ứng dụng, không gửi dữ liệu ra mạng. Nội dung được lưu có cấu trúc (lời khai lễ, người khấn, nội dung khấn, lễ vật gợi ý, ghi chú, nguồn) và được điền tự động theo ngày âm, năm Can Chi và thông tin chủ lễ/địa chỉ do người dùng nhập.

## Tám nhóm bài

1. Gia tiên mùng 1 và rằm
2. Ngày giỗ
3. Ông Công Ông Táo (23 tháng Chạp)
4. Giao thừa ngoài trời
5. Mùng 1 Tết
6. Rằm tháng Giêng
7. Rằm tháng Bảy (Vu Lan)
8. Tiết Thanh minh

## Quy tắc điền tự động

- Ngày âm và năm Can Chi lấy từ lịch Việt Nam UTC+7 của `calendar-engine` theo ngày người dùng chọn trên màn Văn khấn (mặc định là ngày đang xem trên Hôm nay).
- Câu xưng danh được ghép theo dữ liệu đã nhập: có cả tên và địa chỉ thì "Con là …, ngụ tại …."; chỉ có tên thì "Con là …."; chỉ có địa chỉ thì "Con ngụ tại …."; để trống cả hai thì bỏ câu xưng danh, không còn ký hiệu mẫu `{{…}}`.
- Thông tin chủ lễ và địa chỉ lưu cục bộ trong DataStore `prayer`; không gửi qua mạng.
- Dịp phù hợp với ngày đang chọn được xác định theo lịch âm: mùng 1/rằm hằng tháng, mùng 1 Tết, rằm tháng Giêng, rằm tháng Bảy, 23 tháng Chạp, ngày cuối năm âm lịch (giao thừa) và tiết Thanh minh theo tiết khí. Ngày giỗ không có quy tắc cố định, người dùng tự chọn ngày.
- Tìm kiếm không phân biệt dấu tiếng Việt và chữ hoa/thường, tìm trong tiêu đề, dịp, mô tả, lời khấn và lễ vật. Sao chép và chia sẻ chỉ dùng văn bản đã điền; không gửi dữ liệu đi đâu ngoài ứng dụng người dùng chọn khi bấm Chia sẻ.

## Nguồn và bản quyền nội dung

Các bài khấn là văn khấn cổ truyền lưu hành phổ biến trong dân gian Việt Nam, không có tác giả đơn nhất. Nội dung trong ứng dụng do dự án tự biên soạn, rút gọn theo cấu trúc và lời khấn truyền thống; không sao chép nguyên văn từ sách báo hay trang web có bản quyền. Tài liệu tham khảo về phong tục và mẫu văn khấn:

- Phan Kế Bính, *Việt Nam phong tục* (tác phẩm đã hết thời hạn bảo hộ, dùng tham khảo phong tục thờ cúng, lễ Tết, tảo mộ).
- Thích Thanh Tứ, *Văn khấn cổ truyền Việt Nam* (NXB Văn hóa Thông tin) — tham khảo cấu trúc lời khấn, không chép nguyên văn.
- Các mẫu văn khấn gia tiên, Táo quân, giao thừa, Vu Lan, Thanh minh lưu hành rộng rãi trong cộng đồng; dự án biên tập lại cho ngắn gọn, thống nhất và ghi rõ tính chất tham khảo văn hóa.

Mỗi bài trong ứng dụng đều ghi dòng nguồn tương ứng. Nội dung chỉ để tham khảo văn hóa, không thay thế hướng dẫn của gia đình hay tôn giáo.
