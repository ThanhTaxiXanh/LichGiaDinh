# Lịch Gia Đình — Báo cáo tiến độ

## Giai đoạn 0: Kiểm kê repository

- Repository: [ThanhTaxiXanh/LichGiaDinh](https://github.com/ThanhTaxiXanh/LichGiaDinh), công khai. Nhánh duy nhất tại thời điểm kiểm kê: `main`.
- Mốc kiểm tra: [c339f18](https://github.com/ThanhTaxiXanh/LichGiaDinh/tree/c339f185a38dd94a03ea7db0cc179b812724d1c6). Bản sao trên thiết bị đồng bộ với `origin/main`, không có thay đổi cục bộ trước báo cáo này.
- Cây Git chỉ chứa `README.md` với tiêu đề dự án. Chưa có mã Kotlin, manifest, module Android, cấu hình Android SDK, Gradle Wrapper, bộ kiểm thử hay workflow GitHub Actions. Không có triển khai cũ cần di chuyển.
- Tệp tạo mới: `docs/progress/PHASE_REPORT.md`. Không sửa hoặc xóa tệp có sẵn.

### Kết quả và giới hạn

Đã đối chiếu danh sách nhánh, cây tệp GitHub, nội dung README và trạng thái Git cục bộ. Chưa triển khai tính năng ứng dụng. Chưa chạy build, lint, unit test hoặc emulator test vì chưa có dự án Android; không có kết quả đạt hay thất bại, chưa có APK hoặc liên kết chạy Actions để báo cáo.

Video tham chiếu nằm ngoài repository. Tệp 74,9 MB vượt giới hạn đọc trực tiếp; chưa trích xuất khung hình hoặc xác minh giao diện. Dùng đặc tả bằng văn bản làm cơ sở khi chưa đọc được video. Không đưa video riêng tư vào repository công khai.

### Công việc kế tiếp

Ghi tài liệu kiến trúc, dữ liệu, giao diện, kiểm thử và phát hành. Thiết lập dự án Kotlin/Compose `vn.lichgiadinh.calendar`, xác minh build nền trên GitHub Actions trước khi phát triển sâu. Mốc sử dụng đầu tiên là tra lịch âm dương ngoại tuyến theo giờ Việt Nam. Cần bộ ngày chuẩn độc lập và báo cáo kiểm thử trước khi kết luận về độ chính xác.


## Giai đoạn 1 — Đặc tả mốc lịch ngoại tuyến

Đã soạn README, ARCHITECTURE, DATABASE, FEATURES, UI_SPEC, TEST_PLAN và RELEASE_PROCESS dưới `docs/` theo phạm vi hai màn hình. Thu thập mốc đối chiếu Tết 2007, 2022–2026 và ranh giới nhuận 2023/2025; đây là dữ liệu tham chiếu, chưa phải kết quả chạy. Chưa chạy test, chưa có lỗi test được ghi nhận. Không đọc được khung hình tệp MP4 nên dùng đặc tả chữ. Bước sau: xác minh nền Android.


## Giai đoạn 2 — Nền Android (chưa xác minh)

Đã cấu hình Gradle Wrapper 8.11.1 với SHA-256 từ Gradle, AGP 8.9.2, Kotlin 2.1.20, JDK 17, module `app` và `calendar-engine`, manifest và hai workflow dùng chung job. Thêm `CalendarApplication`, `CalendarRepository`, Room/KSP, DataStore và factory DI của Activity. Đã kiểm tra cấu trúc nguồn; chưa có lần chạy Actions cho bản nền. Chưa thể xác nhận tương thích thư viện, compile, lint, test hay APK. Yêu cầu xác minh build nền trước khi phát triển sâu chưa đạt; mọi phần viết tiếp ở máy là mã chưa được kiểm chứng. Workflow đặt bước biên dịch trước các kiểm thử và đóng gói.


## Giai đoạn 3 — Hôm nay và Lịch

Đã viết `CalendarUi.kt`, `Theme.kt`, `MonthGrid.kt`, `CalendarPage.kt`, `CalendarViewModel.kt`: điều hướng hai đích, thẻ ngày, vuốt và nút, lưới bắt đầu thứ Hai, chọn ngày, dấu trăng và ngày lễ, thông tin ngày, về hôm nay. Có mô tả ô cho TalkBack; lưới có thể cuộn ngang ở độ rộng dưới 336 dp hoặc khi phóng chữ. Đã rà soát tĩnh luồng chọn ngày. Chưa xác minh bằng ảnh hoặc chạy ứng dụng, chưa kiểm tra trên thiết bị thật.

## Giai đoạn 4 — Nghiệp vụ lịch

Đã viết `Astronomy.kt`, `VietnameseCalendar.kt`, `vietnam.csv` và `VietnameseCalendarTest.kt` cho sóc, trung khí, chuyển đổi hai chiều, độ dài, nhuận và Can Chi. Có 22 mốc kiểm thử tra từ nguồn ngoài, xem TEST_PLAN. Dải dự kiến 1900–2100, không xác nhận độ chính xác toàn dải. Chưa chạy JUnit, chưa biết số ca đạt hoặc thất bại. Không đánh dấu engine hoàn tất.

## Giai đoạn 5 — Dữ liệu ngoại tuyến của mốc đầu

Đã kết nối Room với danh mục ngày lễ, DataStore và SavedStateHandle với lựa chọn; `CalendarPageTest.kt` kiểm tra lưới, lễ và biên chuyển tháng. Chưa chạy trên Android để xác nhận Room, khôi phục sau khi đóng hoặc chuyển ngày khi mất mạng.

## Xác minh mốc đầu

GitHub Actions báo 0 lần chạy khi kiểm tra trước khi đưa thay đổi lên GitHub. Chưa có APK, kết quả build nền, test, lint, hoặc số liệu kích thước. Cần chạy Android CI trên commit chứa nguồn và workflow, đọc báo cáo, sửa lỗi nếu có và xác minh artifact `LichViet-debug.apk`. Không thực hiện các mốc khác.


### CI lần 1 — a0ba1a1

[Job 159946836313](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51739494084/job/159946836313) dừng trước khi biên dịch vì `setup-android@v3` yêu cầu gói SDK `tools` không tìm thấy. Không có kết quả test, lint hay APK ở lần này. Đã sửa `android-build.yml` dùng SDK có sẵn trên runner, chỉ cài thêm nền tảng 35 và Build Tools 35.0.0 khi thiếu. Bổ sung kiểm tra báo cáo JUnit của cả hai module và ghi số byte APK trong thông báo CI. Cần xác minh lại trên lần chạy mới.
