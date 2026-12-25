# Quy tắc Tuổi và Ngũ hành — 0.7

Mục Tuổi của bạn chỉ mang tính tham khảo văn hóa, không phải dự báo khoa học hay tư vấn cá nhân. Module thuần Kotlin `astrology-engine` thực hiện các quy tắc sau, không phụ thuộc Android và không truyền dữ liệu ra mạng.

## Năm sinh và tuổi

- Ngày sinh dương phải từ 01/01/1900 đến hôm nay và không vượt 2100. Năm sinh âm phải từ 1900 đến năm âm hiện tại.
- Năm âm sinh của người sinh ngày dương được xác định bằng lịch Việt Nam UTC+7 (`VietnameseCalendar.solarToLunar`): sinh trước Tết thuộc năm âm trước, từ ngày mùng 1 Tết thuộc năm mới.
- Tuổi dương là số năm tròn theo ngày sinh dương (`Period.between(ngày sinh, hôm nay).years`).
- Tuổi âm (tuổi mụ) = năm âm hiện tại − năm âm sinh + 1, tăng từ Tết.
- Khi người dùng chỉ nhập năm sinh âm, tuổi dương hiển thị là ước tính = năm dương hiện tại − năm sinh âm và được ghi rõ "(ước tính)".

## Can Chi, con giáp, nạp âm

- Thiên Can theo thứ tự Giáp, Ất, Bính, Đinh, Mậu, Kỷ, Canh, Tân, Nhâm, Quý; Địa Chi theo Tý, Sửu, Dần, Mão, Thìn, Tỵ, Ngọ, Mùi, Thân, Dậu, Tuất, Hợi. Chỉ số Can = (năm âm + 6) mod 10; chỉ số Chi = (năm âm + 8) mod 12 (Giáp Tý ứng với năm 4, chu kỳ 60 năm).
- Con giáp dùng tên Việt Nam: Tý–Chuột, Sửu–Trâu, Dần–Hổ, Mão–Mèo, Thìn–Rồng, Tỵ–Rắn, Ngọ–Ngựa, Mùi–Dê, Thân–Khỉ, Dậu–Gà, Tuất–Chó, Hợi–Lợn.
- Ngũ hành nạp âm dùng bảng 30 cặp/60 năm chuẩn (Hải Trung Kim, Lư Trung Hỏa, Đại Lâm Mộc, ... Đại Hải Thủy), chỉ số cặp = floorMod(năm âm − 4, 60) / 2. Hành tương ứng: Kim, Hỏa, Mộc, Thổ, Thủy theo bảng.

## Tam hợp, lục hợp, tương xung

- Tam hợp: Thân–Tý–Thìn (Thủy), Dần–Ngọ–Tuất (Hỏa), Hợi–Mão–Mùi (Mộc), Tỵ–Dậu–Sửu (Kim). Hiển thị hai chi còn lại trong nhóm.
- Lục hợp: Tý–Sửu, Dần–Hợi, Mão–Tuất, Thìn–Dậu, Tỵ–Thân, Ngọ–Mùi. Hiển thị chi đối hợp.
- Tương xung: chi đối diện cách 6 vị trí (Tý–Ngọ, Sửu–Mùi, Dần–Thân, Mão–Dậu, Thìn–Tuất, Tỵ–Hợi).

Các bảng trên là hệ quy tắc phổ thông được chọn cho sản phẩm; không xét ngũ hành của tháng/ngày/giờ sinh, không luận giải mệnh trạch hay dự báo vận hạn. Nguồn tham khảo văn hóa: bảng Can Chi – nạp âm 60 năm và bảng tam hợp/lục hợp/lục xung 12 chi; phần lịch âm dùng thuật toán trong `calendar-engine` (xem ARCHITECTURE).
