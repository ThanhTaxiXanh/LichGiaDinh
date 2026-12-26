# Việc cần chủ dự án kiểm tra trên điện thoại (Xiaomi / Redmi / POCO, Android 13)

Các mục dưới đây là những gì CI/emulator **không** chứng minh được. Ghi lại phiên bản build, máy, ảnh hoặc mô tả lỗi; không kết luận “ổn định” nếu chưa thử.

## 1. Cài đặt và nâng cấp

1. Tải artifact `LichGiaDinh-debug` của lần chạy `Android CI` xanh gần nhất trên nhánh/PR, giải nén, cài `LichGiaDinh-debug.apk`. Cho phép cài từ nguồn này khi hệ thống hỏi.
2. Mở app ở chế độ máy bay: không crash, hiện Hôm nay/Lịch bình thường.
3. Nếu đã cài bản v0.11.0 (release cũ): **không** cài đè bản debug (khác chữ ký). Chỉ thử cập đè khi có bản release mới ký cùng khóa hoặc bản có lineage xoay khóa (xem `docs/release/SIGNING_ROTATION.md`). Trước khi nâng cấp thật, ghi lại dữ liệu mẫu (1 sự kiện, 1 cài đặt) để đối chiếu còn nguyên; nếu phải gỡ bản cũ thì ghi rõ mất dữ liệu cục bộ.

## 2. Năm tab và lịch

- Duyệt Hôm nay, Lịch, Thời tiết, Sự kiện, Cài đặt.
- Chuyển ngày bằng vuốt/nút; mở Lịch tháng, chuyển tháng trước/sau; kiểm tra Can Chi, giờ hoàng đạo, tiết khí, đếm ngược ngày lễ/mùng 1/rằm; thử ngày Tết 2025 (29/01/2025), tháng 6 nhuận 2025 (25/07–22/08/2025).
- Để qua nửa đêm UTC+7 khi app đang mở; đổi múi giờ máy; thử chữ lớn 1,3–2 lần, xoay ngang/dọc, vùng tai thỏ/camera, TalkBack.

## 3. Sự kiện và nhắc lịch (quan trọng trên MIUI/HyperOS)

1. Tạo sự kiện dương hôm nay, sự kiện âm lặp năm, sửa giờ nhắc trong Cài đặt thành 1–2 phút tới; cấp quyền Thông báo (Android 13) và Báo thức chính xác (Android 12+) trong Cài đặt của app.
2. Khóa màn hình, chờ thông báo: có đến đúng giờ không, chạm thông báo có mở app không.
3. Khởi động lại điện thoại: sau khi mở khóa máy (không mở app), chờ thông báo của sự kiện đã đặt; xác nhận nhắc được khôi phục. Nếu trễ/không đến, vào Cài đặt hệ thống → Ứng dụng → Lịch Gia Đình: bật Tự khởi động (Autostart), tắt tối ưu pin cho app (Không giới hạn), cho phép thông báo nổi khóa màn hình; ghi lại model/MIUI.
4. Xóa sự kiện/sửa giờ nhắc: xác nhận nhắc cũ không còn đến; bật/tắt nhắc mùng 1/rằm/giao thừa xem có tạo nhắc đúng.
5. Đổi giờ hệ thống/múi giờ: kiểm tra nhắc được tính lại (đặc biệt khi chọn “Theo thiết bị” trong Cài đặt, khởi động lại máy rồi chờ nhắc).

## 4. Thời tiết/GPS

- Bật mạng, bấm tìm “Hà Nội”; kiểm tra số liệu, AQI, dự báo giờ/ngày, ghi công Open-Meteo.
- Bấm “Dùng vị trí của tôi”: từ chối quyền lần đầu → thông báo rõ; cấp quyền lại → lấy vị trí hoặc báo lỗi trung thực; không có dữ liệu giả khi mất mạng.
- Tắt mạng rồi mở app: hiển thị cache kèm nhãn ngoại tuyến; làm mới khi mất mạng không xóa cache.

## 5. Văn khấn và Tuổi

- Văn khấn: tìm có dấu/không dấu (“ong cong”, “ông táo”), mở bài, nhập tên/địa chỉ rồi lưu, sao chép dán sang app khác, chia sẻ thật; kiểm tra không còn `{{`.
- Tuổi: nhập ngày sinh dương và năm sinh âm (ví dụ 1990), kiểm tra Can Chi/con giáp/nạp âm; xoay màn hình/đóng mở app; thử sinh sát Tết 2025.
- Xác nhận dữ liệu tuổi/văn khấn không gửi lên mạng nếu có thể quan sát (hoặc ghi nhận không phát hiện).

## 6. Widget

- Thêm widget Lịch Gia Đình từ launcher, thử nhỏ/vừa/lớn, kéo đổi kích thước; đổi bảng màu/Sáng/Tối rồi kiểm tra widget cập nhật.
- Chạm widget khi app chưa mở và khi đang mở: mở đúng ngày đang hiển thị.
- Chờ qua nửa đêm hoặc đổi giờ hệ thống; khởi động lại máy; sửa/xóa sự kiện; xóa widget khỏi màn hình xem app có lỗi không.

## 7. Cập nhật trong app (khi đã có bản release mới được ký đúng)

- Chỉ thực hiện sau khi chủ dự án cấu hình đủ 4 secrets, phát hành bản release mới (versionCode cao hơn 11) và quyết định phương án chữ ký.
- Cài bản release mới nhất từ GitHub Release, mở Cài đặt → Cập nhật ứng dụng → Kiểm tra cập nhật:
  - Đang mới nhất: báo đúng.
  - Có bản mới: hiện tên/build/ghi chú; tải; kiểm tra SHA-256; mở trình cài đặt; cấp quyền cài từ nguồn này nếu hỏi; xác nhận cài đặt đè và dữ liệu cũ còn nguyên.
  - Thử tắt mạng: báo lỗi rõ, không crash.
  - Bật Tự động cập nhật: mở lại app tự kiểm tra; thử khởi động lại máy và chờ báo thức 24 giờ; thông báo cập nhật hiện khi có quyền.
- Không phát hành release mới nếu chưa có kiểm chứng chữ ký/upgrade.

## 8. Nếu có lỗi, gửi lại

- Model máy, phiên bản Android/MIUI/HyperOS.
- Phiên bản app (Cài đặt → Thông tin ứng dụng hoặc Summary của run).
- Thao tác từng bước, ảnh chụp màn hình hoặc video ngắn, giờ xảy ra lỗi.
- Với lỗi nhắc lịch: giờ đặt nhắc, giờ nhận thông báo, trạng thái quyền Thông báo/Báo thức chính xác/Tối ưu pin/Tự khởi động.
- Với lỗi cập nhật: phiên bản trước/sau, thông báo lỗi, đã cấp quyền cài đặt chưa, logcat nếu lấy được.
