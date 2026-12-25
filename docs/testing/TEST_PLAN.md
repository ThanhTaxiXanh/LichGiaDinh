# Kế hoạch kiểm thử 0.1

## Đối chiếu không sinh từ thuật toán

Nhập tay cặp ngày theo thứ tự năm-tháng-ngày, có cờ nhuận riêng. Đối chiếu cả hai chiều. Chọn các mốc sau, không suy rộng thành độ chính xác của cả khoảng:

- [SGGP](https://www.sggp.org.vn/ngay-mong-mot-tet-dinh-hoi-o-vn-va-tq-post190200.html): Tết Việt 17/02/2007, khác ngày 18 của Trung Quốc. [Lưới 2007](https://lichviet.app/lich-am-2007) để đối chiếu ngày liền trước.
- Lịch Việt: Tết và ranh giới năm [2022](https://lichviet.app/lich-am-2022), [2023](https://lichviet.app/lich-am-2023), [2024](https://lichviet.app/lich-am-2024), [2025](https://lichviet.app/lich-am-2025), [2026](https://lichviet.app/lich-am-2026).
- [Lịch Ngày Tốt](https://lichngaytot.com/chon-ngay-tot/xem-ngay-tot-thang-2-nhuan-nam-2023-280-217851-amp.html): 22/03–19/04/2023 là tháng 2 nhuận. [Thanh Niên](https://thanhnien.vn/lich-am-hom-nay-228-ngay-cuoi-thang-6-nhuan-nguoi-viet-buoc-vao-thang-7-am-lich-185250821092757239.htm): tháng 6 thường 25/06–24/07/2025, tháng 6 nhuận 25/07–22/08/2025.

## Tự động

Kiểm tra độ dài tháng, đầu cuối tháng, ngày không hợp lệ, Can Chi, nghịch đảo mọi ngày trong dải giao diện và tính liên tục tháng qua năm. Khứ hồi chỉ chứng minh tính nhất quán, không thay cho nguồn độc lập. Kiểm tra lưới, đổi tháng và lễ. Chạy compile rồi unit tests, lint, assemble và kiểm tra package/chữ ký APK qua GitHub Actions; lưu XML/HTML kể cả khi thất bại.

## Thiết bị

Mở ở chế độ máy bay, chuyển cả hai chiều qua Tết, thử tháng 2 nhuận, so thứ và rằm, chạm ngày lễ rồi chuyển tab và quay về hôm nay. Kiểm tra nút ở hai biên, xoay màn hình, phóng chữ 1,3 và 2 lần, TalkBack, khôi phục tiến trình, đổi múi giờ máy và qua nửa đêm UTC+7. Không đánh dấu đạt nếu chưa có bằng chứng.


## Giờ và tiết khí — 0.2

`calendar-engine/AlmanacTest` kiểm tra cả 12 chi ngày, từng đầu và cuối giờ, Tý qua 23:00 và 00:00, thứ tự giờ tốt qua ngày, tam hợp và lục xung. `terms2025.csv` ghi 24 mốc UTC+7: 12 trung khí từ [HKO Almanac 2025](https://www.hko.gov.hk/en/gts/astron2025/files/2025SolarTerms24.pdf) trừ một giờ so với HKT; 12 tiết còn lại từ [Hà Lạc](https://halac.vn/tiet-khi/nam-2025). So tên, ngày, trước/sau giao tiết và sai lệch tối đa 20 phút cho mô hình kinh độ xấp xỉ. Không suy rộng dung sai này cho mọi năm.

`app/AlmanacTest` kiểm tra ngày giao thừa, đếm ngược trùng dịp, đổi giờ/tiết, tháng nhuận, ngày cuối dải và giữ ngày duyệt khi qua nửa đêm. Kiểm tra Android: vuốt khỏi ngày thực phải mất chỉ báo hiện tại; chạm dịp, đóng hoặc chọn Xem ngày; theo dõi từ 22:59 qua 23:00 rồi 00:00 UTC+7; thử chữ lớn và xoay máy.
