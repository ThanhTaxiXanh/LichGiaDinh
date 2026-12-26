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

## Xác minh mốc đầu — trước khi đưa lên GitHub

Trước khi đẩy mã, GitHub Actions báo 0 lần chạy và chưa có APK. Phần dưới ghi kết quả thực tế sau khi đưa lên `main`.


### CI lần 1 — a0ba1a1

[Job 159946836313](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51739494084/job/159946836313) dừng trước khi biên dịch vì `setup-android@v3` yêu cầu gói SDK `tools` không tìm thấy. Không có kết quả test, lint hay APK ở lần này. Đã sửa `android-build.yml` dùng SDK có sẵn trên runner, chỉ cài thêm nền tảng 35 và Build Tools 35.0.0 khi thiếu. Bổ sung kiểm tra báo cáo JUnit của cả hai module và ghi số byte APK trong thông báo CI. Cần xác minh lại trên lần chạy mới.


### CI lần 2 — 9c5490d: đạt

[Android CI #2](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51740024493) kết thúc thành công ngày 2026-12-25. [Job 159948522065](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51740024493/job/159948522065) ghi nhận các bước biên dịch, unit tests, `lintDebug`, `assembleDebug`, `apksigner verify` và `aapt dump badging` đều đạt; các bước upload artifact cũng đạt.

- Kiểm thử: `calendar-engine` 5 ca đạt (gồm 22 mốc đối chiếu, khứ hồi toàn bộ ngày 1900–2100, liên tục các tháng và độ dài tháng); `app` 3 ca đạt; tổng 8, không lỗi, không bỏ qua.
- Artifact `LichViet-debug`: [tải từ Actions](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51740024493/artifacts/17830152895), zip 10.280.017 byte, digest SHA-256 `659f49be67f436be554f3592972157e8479237c6dc1e6665b9535e2f768ddfd9`. Bên trong là `LichViet-debug.apk` 10.762.720 byte, package `vn.lichgiadinh.calendar`, phiên bản 0.1.0 (1), chữ ký debug hợp lệ, activity khởi chạy `vn.lichgiadinh.calendar.MainActivity`.
- Artifact `android-reports`: báo cáo JUnit, HTML lint, schema Room và badging. Đã upload 25 tệp.

### Phạm vi xác minh và giới hạn còn lại

Mốc lịch ngoại tuyến đã triển khai đủ hai màn hình, tính lịch và lưu trữ; build, test, lint và APK đạt theo điều kiện của mốc. Chưa có kiểm thử instrumentation/UI chạy trên emulator, ảnh màn hình hay cài đặt và khôi phục tiến trình trên điện thoại thật. Vì vậy không tuyên bố đã kiểm thử thiết bị thật hoặc độ chính xác tuyệt đối ngoài các mốc đã đối chiếu. Không đọc được khung hình video, nên giao diện xanh ngọc dựa trên đặc tả chữ. CI còn cảnh báo Node.js 20 và `gradlew` thiếu bit thực thi (action tự cấp quyền); cả hai không làm thất bại bản dựng. Các mốc khác chưa được thực hiện.

## Mốc giờ hoàng đạo và tiết khí — 0.2.0 (2)

Đã thêm `ChineseHour`, `AuspiciousHours`, `DayRelations`, `SolarTerms`, thẻ giờ hiện tại/kế tiếp và lưới 12 giờ, tiết khí cùng tuổi hợp/xung ở Can Chi, danh sách dịp gần nhất kèm hộp thoại chi tiết và nút xem ngày. Ứng dụng tính lại thẻ Hôm nay mỗi phút, đổi bảng giờ từ 23:00 và đổi ngày lúc 00:00 UTC+7; khi đang duyệt ngày khác không hiển thị giờ hiện hành. Bảng quy tắc tham chiếu hai nguồn Việt Nam, xem ARCHITECTURE và TEST_PLAN. Thẻ giờ mới nằm ngay dưới thẻ ngày.

Đã thêm 4 kiểm thử engine và 4 kiểm thử app (tổng dự kiến 16 ca). Kiểm tra toán độc lập bằng JavaScript trên 24 mốc năm 2025 cho sai lệch lớn nhất 13 phút, đều cùng ngày; đây không phải chạy bộ kiểm thử dự án. Ứng viên 0.2.0 được hợp nhất với commit `2b51eae` của chủ dự án đổi tên artifact thành `LichGiaDinh-debug`; cần chạy Android CI trên commit hợp nhất và ghi kết quả thực tế. Chưa chạy emulator hay thiết bị thật, chưa xác minh giao diện bằng ảnh. Không thực hiện mốc khác.



### Android CI #4 — 0.2.0 (2), đạt

[Job 159974861328](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51748240004/job/159974861328) của commit `27efcdd` trên `main` hoàn tất thành công ngày 25/12/2026. Đã biên dịch Kotlin, chạy 9 ca `calendar-engine` và 7 ca `app` (16 đạt, 0 lỗi, 0 bỏ qua), chạy lint, đóng gói và xác minh chữ ký debug, package và activity khởi chạy. Các kiểm thử bao gồm ranh giới giờ Tý, bảng giờ, hợp/xung, đếm ngược và 24 mốc tiết khí năm 2025 với dung sai 20 phút.

- [LichGiaDinh-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51748240004/artifacts/17834166939): ZIP 10.311.588 byte chứa `LichGiaDinh-debug.apk` 10.795.488 byte. SHA-256 của ZIP: `1874d600aa616f76ebe1ba5816f40f323def3f9960de8a751b334b39aa3a8fcc`.
- [Báo cáo kiểm thử và lint](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51748240004/artifacts/17834490025).

CI còn cảnh báo về Node.js 20, setup-java v4 và quyền thực thi của gradlew được tự bổ sung. Chưa kiểm thử tương tác, hiển thị hay cài đặt trên giả lập hoặc máy thật. Đây không phải bản phát hành ổn định.



## Mốc thời tiết và AQI — 0.3.0 (3)

Đã thêm tab Thời tiết và thẻ Thời tiết trên Hôm nay: nhập địa điểm qua Open-Meteo Geocoding hoặc dùng GPS theo ngữ cảnh nút bấm; hiển thị địa điểm, nhiệt độ, cảm giác như, trạng thái WMO, cao/thấp, độ ẩm, gió, UV, US AQI và phân loại, dự báo theo giờ và nhiều ngày; làm mới thủ công. AQI lỗi không xóa dự báo thời tiết; dữ liệu thiếu hiển thị dấu gạch hoặc chưa có, không bịa số liệu.

Đã thêm lớp `weather/` gồm mô hình thuần Kotlin, `OpenMeteoRemote` với OkHttp và kotlinx.serialization (timeout kết nối 8 giây, đọc 10 giây, tổng 15 giây, tối đa 2 lần thử cho IOException/429/5xx), `WeatherRepository` lưu cache Room và `WeatherViewModel`. Room nâng schema 1→2 bằng `MIGRATION_1_2`, thêm bảng `weather_cache`, `weather_days`, `weather_hours`; nạp cache khi mở ứng dụng, giữ cache khi lỗi mạng, cảnh báo nếu không ghi được cache. `AndroidLocationProvider` chỉ xin quyền khi bấm Dùng vị trí của tôi, dùng vị trí mới/cũ có giới hạn, Geocoder hệ điều hành hoặc nhãn tọa độ trung thực. Manifest thêm quyền INTERNET, ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION.

Điều khoản thương mại Open-Meteo đã đối chiếu ngày 25/12/2026: API miễn phí chỉ phi thương mại, giới hạn 10.000/ngày, 5.000/giờ, 600/phút, dữ liệu CC BY 4.0; ứng dụng có quảng cáo/gói trả phí hoặc sản phẩm thương mại cần gói trả phí, máy chủ `customer-api.open-meteo.com` và API key. Bản 0.3 dùng endpoint miễn phí không khóa nên chưa được xác nhận đủ điều kiện thương mại. Giao diện có ghi công Open-Meteo và CAMS ENSEMBLE.

Đã thêm 31 kiểm thử app (gồm 4 mô hình, 6 repository, 8 remote/MockWebServer, 6 giao diện Compose bằng Robolectric) và giữ 9 kiểm thử engine. Bộ phản hồi mẫu khớp cấu trúc phản hồi thật đã đối chiếu thủ công cho Weather, Air Quality và Geocoding ngày 25/12/2026. Chạy `gradlew` bỏ `--stacktrace` ở bước kiểm thử để log lỗi gọn hơn.

### Android CI #8 — 0.3.0 (3), đạt

[Job 159986553462](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51751917142/job/159986553462) của commit `528ed15` trên `main` hoàn tất thành công ngày 25/12/2026: biên dịch Kotlin, 9 ca `calendar-engine` và 31 ca `app` (40 đạt, 0 lỗi, 0 bỏ qua), Android Lint, đóng gói và xác minh chữ ký/package/activity APK debug đều đạt.

- [LichGiaDinh-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51751917142/artifacts/17835044447): ZIP 10.911.289 byte chứa `LichGiaDinh-debug.apk` 11.394.786 byte. SHA-256 của ZIP: `42f36f75a33d45d57ae6d0b2ee02dc84ffaddbbc9daf42474b5b8886aa92e751`.
- [Báo cáo kiểm thử và lint](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51751917142/artifacts/17834934969): ZIP 60.602 byte.

Giới hạn: các ca giao diện chạy bằng Robolectric trên JVM, không phải emulator hay máy thật. Chưa kiểm thử xin quyền GPS thực, Geocoder thực, gọi API thật từ ứng dụng, tắt mạng trên thiết bị, xoay/chữ lớn trên thiết bị hay nâng cấp schema 1→2 trên máy thật. CI còn cảnh báo Node.js 20, setup-java v4 và quyền thực thi `gradlew`. Không thực hiện mốc khác.



## Mốc quản lý sự kiện âm dương — 0.4.0 (4)

Đã thêm tab Sự kiện với danh sách Sắp tới/Đã qua, chi tiết, thêm/sửa/xóa có xác nhận, ghi chú, chọn lịch Dương hoặc Âm, ô tháng nhuận theo năm/tháng, xem trước ngày dương tương ứng và các kiểu lặp Không lặp/Hằng ngày/Hằng tuần/Hằng tháng/Hằng năm. Biểu mẫu kiểm tra tên, ngày dương theo độ dài tháng, ngày âm theo độ dài tháng âm, tháng nhuận có thật và phạm vi 1900–2100. Quy tắc điều chỉnh được nêu trong biểu mẫu và hiển thị trên lần xuất hiện bị điều chỉnh: tháng dương thiếu ngày dùng ngày cuối tháng; tháng âm thiếu ngày dùng ngày cuối tháng; năm không có tháng nhuận gốc dùng tháng thường cùng số; hằng ngày/hằng tuần âm neo theo ngày dương gốc.

Đã thêm `events/EventModels.kt`, `EventRepository.kt`, `EventViewModel.kt`, `EventsUi.kt`; Room nâng schema 2→3 bằng `MIGRATION_2_3` thêm bảng `events` lưu ngày gốc và cờ nhuận, không lưu ngày dương suy diễn. `CalendarViewModel` thu luồng sự kiện từ Room; Lịch tháng đánh dấu sự kiện bằng hình thoi, chi tiết ngày liệt kê tên sự kiện, Hôm nay có mục Sự kiện của bạn tối đa ba lần kế tiếp; thao tác thêm/sửa/xóa phản ánh ngay sang Hôm nay và Lịch. Sự kiện lặp luôn ở Sắp tới theo lần kế tiếp; Đã qua chỉ chứa sự kiện không lặp đã qua ngày.

Đã thêm 21 kiểm thử app (13 quy tắc lặp/kiểm tra ngày, 1 Room đóng/mở lại, 2 đồng bộ lịch/Hôm nay, 5 giao diện Compose Robolectric), nâng tổng lên 52 kiểm thử app và 9 engine. CI cũng xác nhận smoke test toàn bộ giao diện hiện có tiếp tục đạt.

### Android CI #11 — 0.4.0 (4), đạt

[Job 159997974097](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51755428872/job/159997974097) của commit `759a9a9` trên `main` hoàn tất thành công ngày 25/12/2026: biên dịch Kotlin, 9 ca `calendar-engine` và 52 ca `app` (61 đạt, 0 lỗi, 0 bỏ qua), Android Lint, đóng gói và xác minh chữ ký/package/version 0.4.0 (4)/activity APK debug đều đạt.

- [LichGiaDinh-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51755428872/artifacts/17836588613): ZIP 11.029.608 byte chứa `LichGiaDinh-debug.apk` 11.525.916 byte; SHA-256 APK `7aa3ce265d2483354ce46c29c316e256cca09751588207572630db9e423d0f23`; SHA-256 ZIP `41be48694aec9397b226731997b2c3b0ba6058ef36cd9463462dd72d664162ed`.
- [Báo cáo kiểm thử và lint](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51755428872/artifacts/17836354727): ZIP 70.266 byte.

Giới hạn: kiểm thử giao diện và Room chạy bằng Robolectric trên JVM, không phải emulator hay máy thật. Chưa kiểm thử nâng cấp schema 2→3 trên điện thoại thật, bàn phím số thực tế, xoay màn hình/chữ lớn trong tab Sự kiện hoặc thiết bị thật. Chưa triển khai thông báo nhắc sự kiện (mốc sau). CI còn cảnh báo Node.js 20, setup-java v4 và quyền thực thi `gradlew`. Không thực hiện mốc khác.



## Mốc nhắc lịch — 0.5.0 (5)

Đã thêm lựa chọn nhắc cho từng sự kiện (Không nhắc, Đúng ngày, Trước 1/2/3 ngày, Tùy chỉnh 1–30 ngày), giờ nhắc mặc định 08:00 và ba công tắc Nhắc mùng 1, Nhắc ngày rằm, Nhắc giao thừa trong tab Cài đặt (nhóm Thông báo; các nhóm cài đặt khác thuộc mốc sau). Giao thừa được tính là ngày cuối cùng của năm âm lịch, không đoán theo ngày 30; tháng nhuận vẫn có nhắc mùng 1/rằm. Mỗi sự kiện/dịp chỉ lập một nhắc kế tiếp tại giờ đã chọn; sự kiện lặp bỏ qua lần đã qua giờ nhắc, sự kiện không lặp đã qua thì không nhắc.

Đã thêm `notifications/ReminderModels.kt`, `ReminderPreferences.kt`, `ReminderScheduler.kt`, `ReminderReceiver.kt`, `settings/SettingsViewModel.kt`, `settings/SettingsUi.kt` và biểu tượng thông báo. Bộ lập lịch dùng AlarmManager với `setExactAndAllowWhileIdle` nếu có quyền báo thức chính xác, lùi về `setAndAllowWhileIdle` nếu thiếu quyền hoặc Android cũ. Khóa nhắc ổn định (`event:<id>`, `occasion:*`) được lưu trong DataStore `reminders`; mỗi lần lập lại sẽ hủy khóa cũ trước khi lập khóa mới nên không trùng hoặc sót nhắc khi sửa/xóa sự kiện, đổi giờ hay tắt công tắc. `ReminderReceiver` đăng thông báo qua kênh Nhắc lịch khi có quyền, bỏ qua an toàn khi bị từ chối quyền và lập lần kế tiếp; `BootReceiver` nhận khởi động lại, đổi giờ/múi giờ, cập nhật gói và khôi phục từ Room. Mở ứng dụng cũng lập lại lịch. Quyền thông báo và báo thức chính xác chỉ được xin từ Cài đặt theo thao tác người dùng, kèm giải thích giới hạn Android 12+/tối ưu pin. Room nâng schema 3→4 bằng `MIGRATION_3_4` thêm cột `reminderDaysBefore` nullable, giữ dữ liệu cũ.

Đã thêm 20 kiểm thử app (10 quy tắc lập lịch, 3 scheduler Room/khôi phục/chống trùng, 2 quyền thông báo, 3 Cài đặt, 1 biểu mẫu sự kiện, 1 kiểm tra nhắc), nâng tổng lên 72 kiểm thử app và 9 engine.

### Android CI #12 — 0.5.0 (5), đạt

[Job 160015933303](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51760995850/job/160015933303) của commit `e74218d` trên `main` hoàn tất thành công ngày 25/12/2026: biên dịch Kotlin, 9 ca `calendar-engine` và 72 ca `app` (81 đạt, 0 lỗi, 0 bỏ qua), Android Lint, đóng gói và xác minh chữ ký/package/version 0.5.0 (5)/activity APK debug đều đạt.

- [LichGiaDinh-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51760995850/artifacts/17839096429): ZIP 11.116.323 byte chứa `LichGiaDinh-debug.apk` 11.608.874 byte; SHA-256 APK `cbd787c38cfb5242e12932ee302126e9e96af9b260d911e67d707baedfbf86f7`; SHA-256 ZIP `2eb0eabbb43ece1c0b5873ba64d0735dee10c0e47bffed1c60d23d7cb9ebf063`.
- [Báo cáo kiểm thử và lint](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51760995850/artifacts/17839053007): ZIP 87.000 byte.

Giới hạn: kiểm thử chạy bằng Robolectric/JVM, chưa kiểm thử trên điện thoại thật các hộp thoại quyền thông báo Android 13+, quyền báo thức chính xác Android 12+, khởi động lại thiết bị, đổi giờ/múi giờ, tối ưu pin theo hãng, thời điểm thông báo thực tế hay nâng cấp Room schema 3→4. Chưa có giao diện cài đặt giao diện/lịch (mốc sau). CI còn cảnh báo Node.js 20, setup-java v4 và quyền thực thi `gradlew`. Không thực hiện mốc khác.



## Mốc tùy chỉnh giao diện và lịch — 0.6.0 (6)

Đã hoàn thiện điều hướng năm tab và Cài đặt gồm bốn thẻ cuộn: Thông báo, Giao diện, Cấu hình lịch, Thông tin ứng dụng. Thêm `Theme.kt` với 8 bảng màu (Đỏ son, Hổ phách, Hồng sen, Tím Huế, Xanh lam, Xanh ngọc, Xanh trúc, Nâu trầm) và ba chế độ Sáng/Tối/Theo hệ thống; scheme Material 3 được tạo từ màu chính, áp dụng cho thanh điều hướng, nút, thẻ, ngày chọn, biểu tượng và hộp thoại; thẻ ngày bỏ màu ngọc cố định để theo theme. Thêm `AppSettingsStore` DataStore `settings` lưu bảng màu, chế độ, kiểu tên tháng âm (số/truyền thống), thứ bắt đầu tuần (Thứ Hai/Chủ nhật), múi giờ (mặc định Asia/Ho_Chi_Minh UTC+7 hoặc Theo thiết bị), ngôn ngữ và tab mở đầu; `ZoneAwareClock` dùng chung để đổi múi giờ ảnh hưởng ngày/giờ hiện tại, sự kiện hôm nay và giờ nhắc. `CalendarPage`/`MonthGrid` áp dụng đầu tuần, vị trí Chủ nhật và tên tháng âm; `CalendarViewModel`/`EventViewModel` thu cài đặt để tính lại khi đổi; `CalendarApp` áp dụng theme, ngôn ngữ và chờ cài đặt tải xong mới chọn tab mở đầu.

Thêm mục Thông tin ứng dụng hiển thị tên, phiên bản lấy từ package, nhà phát triển ThanhTaxiXanh, hộp thoại Chính sách riêng tư và Giấy phép thư viện; thêm tài liệu `PRIVACY.md`, `LICENSES.md`. Ngôn ngữ English được áp dụng cho điều hướng năm tab và toàn bộ màn Cài đặt; nội dung lịch/thời tiết/sự kiện chuyên sâu vẫn tiếng Việt trong bản 0.6 và được ghi rõ trong ứng dụng/tài liệu. Chưa có widget nên chưa áp dụng màu cho widget.

Đã thêm 9 kiểm thử app: 2 kiểm thử lưu/khôi phục DataStore và 8 bảng màu, 5 kiểm thử theme/định dạng/đầu tuần/lưới tháng chữ lớn dọc-ngang/tab mở đầu, 2 kiểm thử Cài đặt cho callback bảng màu/cấu hình/hộp thoại và tiếng Anh + chữ lớn. Tổng thành 81 kiểm thử app và 9 engine.

### Android CI #13 — 0.6.0 (6), đạt

[Job 160024265252](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51763604385/job/160024265252) của commit `a3ffc54` trên `main` hoàn tất thành công ngày 25/12/2026: biên dịch Kotlin, 9 ca `calendar-engine` và 81 ca `app` (90 đạt, 0 lỗi, 0 bỏ qua), Android Lint, đóng gói và xác minh chữ ký/package/version 0.6.0 (6)/activity APK debug đều đạt.

- [LichGiaDinh-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51763604385/artifacts/17839407540): ZIP 11.173.779 byte chứa `LichGiaDinh-debug.apk` 11.658.026 byte; SHA-256 APK `74570b1ef89f4204fa402864c0c809143feb2bda0d521e14f5e936c9a1796c94`; SHA-256 ZIP `2f0acdc59bedcab8795b0197da4091c961bfedf392285bd3ac96bf74ec390bd6`.
- [Báo cáo kiểm thử và lint](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51763604385/artifacts/17838569717): ZIP 91.381 byte.

Giới hạn: kiểm thử bằng Robolectric/JVM, chưa kiểm thử trên điện thoại thật việc khôi phục sau khi Android dừng tiến trình, xoay màn hình thật, đổi múi giờ thiết bị hay đổi màu/chữ lớn trên toàn bộ năm tab; chưa có ảnh chụp giao diện thật. English mới áp dụng cho điều hướng và Cài đặt. Chưa làm widget. CI còn cảnh báo Node.js 20, setup-java v4 và quyền thực thi `gradlew`. Không thực hiện mốc khác.



## Mốc tuổi và ngũ hành — 0.7.0 (7)

Đã thêm module thuần Kotlin JVM `astrology-engine` (phụ thuộc `calendar-engine`, không dùng Android, không gọi mạng) chứa `AstrologyEngine` với quy tắc: ngày sinh dương hợp lệ 01/01/1900 đến hôm nay (không quá 2100), năm sinh âm 1900 đến năm âm hiện tại; năm âm sinh từ ngày dương lấy qua lịch Việt Nam UTC+7 nên sinh trước Tết thuộc năm âm trước; tuổi dương là số năm tròn theo ngày sinh dương; tuổi mụ = năm âm hiện tại − năm âm sinh + 1, tăng từ Tết; chỉ nhập năm sinh âm thì tuổi dương là ước tính; Can Chi (Giáp Tý ứng năm 4, chu kỳ 60), con giáp Việt (Mão–Mèo), ngũ hành và tên nạp âm theo bảng 30 cặp/60 năm; tam hợp, lục hợp, tương xung theo 12 chi. Quy tắc được ghi rõ trong `docs/specifications/ASTROLOGY.md`.

Đã thêm `BirthProfileStore` DataStore `birth` lưu riêng ngày sinh dương hoặc năm sinh âm (lưu loại này xóa khóa loại kia), `SettingsViewModel` nạp thêm luồng tuổi, tính lại kết quả khi đổi múi giờ và chỉ tắt trạng thái đang tải khi cả ba nguồn xong. Màn Cài đặt có thẻ "Tuổi của bạn" trước "Thông tin ứng dụng": chọn Ngày sinh dương (hộp thoại chọn ngày Material3) hoặc Năm sinh âm (ô số), lưu cục bộ và hiển thị tuổi dương, tuổi mụ, Can Chi, con giáp, ngũ hành nạp âm, tam hợp, lục hợp, tương xung, ngày sinh âm quy đổi và ghi chú quy tắc; mọi chuỗi mới hỗ trợ English. Cập nhật chính sách riêng tư nêu rõ thông tin tuổi chỉ lưu trên máy. Nâng phiên bản 0.7.0 (7), User-Agent `LichGiaDinh/0.7.0 (Android)`; Room vẫn schema 4.

Đã thêm 10 kiểm thử: 8 kiểm thử JVM `AstrologyTest` (ranh giới Tết 28/01/2025 và 29/01/2025, phân biệt tuổi dương/tuổi mụ, ước tính tuổi dương từ năm âm, Can Chi/con giáp/nạp âm cho 1984, 2023, 2025, 2026, bảng tam hợp/lục hợp/tương xung, đủ 12 chi có đối tác phân biệt, từ chối dữ liệu sai, giữ ngày sinh âm), 1 kiểm thử Robolectric `BirthProfileStoreTest` lưu/khôi phục DataStore dương và âm qua instance mới, và 1 kiểm thử Compose `SettingsUiTest` hiển thị kết quả tuổi và gửi đúng ngày sinh dương/năm sinh âm. Workflow chạy thêm `:astrology-engine:test` và kiểm tra báo cáo ba module.

### Android CI #14 — 0.7.0 (7), đạt

[Job 160029876705](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51765352838/job/160029876705) của commit `62a388f` trên `main` hoàn tất thành công ngày 25/12/2026: biên dịch Kotlin, 9 ca `calendar-engine`, 8 ca `astrology-engine` và 83 ca `app` (100 đạt, 0 lỗi, 0 bỏ qua), Android Lint, đóng gói và xác minh chữ ký/package/version 0.7.0 (7)/activity APK debug đều đạt.

- [LichGiaDinh-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51765352838/artifacts/17840198163): ZIP 11.207.488 byte chứa `LichGiaDinh-debug.apk` 11.690.853 byte; SHA-256 APK `d2725635cf0359e5371b1e64e015c039c183c936f3c4003f7aa7fc62d414886a`; SHA-256 ZIP `c459932b7871b6134733cc617f1e319317aa6b4ad93c7158c031c768ac884c4c`.
- [Báo cáo kiểm thử và lint](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51765352838/artifacts/17840877397): ZIP 101.154 byte.

Giới hạn: kiểm thử bằng JVM/Robolectric, chưa kiểm thử trên điện thoại thật hộp thoại chọn ngày Material3, bàn phím số thực tế, xoay màn hình khi hộp thoại mở, đổi ngày hiện tại qua Tết khi ứng dụng đang mở, hay xác nhận bằng bắt gói mạng rằng thông tin tuổi không được gửi đi (mã nguồn không có lời gọi mạng nào trong module và luồng lưu trữ). English vẫn chỉ áp dụng cho điều hướng và Cài đặt. Chưa có widget. CI còn cảnh báo Node.js 20, setup-java v4 và quyền thực thi `gradlew`. Không thực hiện mốc khác.



## Mốc đọc và cá nhân hóa văn khấn — 0.8.0 (8)

Đã thêm gói `prayers` trong app với tám bài khấn cổ truyền có cấu trúc (gia tiên mùng 1 và rằm, ngày giỗ, Ông Công Ông Táo, giao thừa ngoài trời, mùng 1 Tết, Rằm tháng Giêng, Rằm tháng Bảy, tiết Thanh minh), mỗi bài gồm lời khai lễ, nội dung khấn, lễ vật gợi ý, ghi chú và nguồn. Nội dung do dự án biên soạn rút gọn từ mẫu văn khấn cổ truyền, không chép nguyên văn nguồn có bản quyền; nguồn và quy tắc ghi trong `docs/specifications/PRAYERS.md`. `PrayerEngine` thuần Kotlin: khớp dịp theo lịch âm và tiết khí Thanh minh, tìm kiếm không phân biệt dấu tiếng Việt, điền tự động ngày âm, ngày dương, năm Can Chi và câu xưng danh từ tên chủ lễ/địa chỉ; khi thiếu một hoặc cả hai trường thì lược bỏ gọn, không còn ký hiệu mẫu. Toàn bộ hoạt động ngoại tuyến, không gửi dữ liệu khấn qua mạng.

Đã thêm `PrayerStore` DataStore `prayer` lưu tên chủ lễ và địa chỉ (cắt khoảng trắng), `PrayerViewModel` giữ ngày chọn, từ khóa tìm kiếm, chi tiết và hộp thoại thông tin khấn, `CalendarApplication`/`MainActivity` nối store và ViewModel. Trên Hôm nay có thẻ Văn khấn hiển thị dịp phù hợp ngày đang chọn và mở màn `prayers` (năm tab chính giữ nguyên); màn Văn khấn có chọn ngày trước/sau/hôm nay, tìm kiếm, danh sách tám bài, chi tiết đã điền, nút Sao chép (ClipboardManager) và Chia sẻ (ACTION_SEND văn bản), hộp thoại Thông tin khấn. Cập nhật chính sách riêng tư, tài liệu đặc tả/kiến trúc/dữ liệu/giao diện; nâng phiên bản 0.8.0 (8), User-Agent `LichGiaDinh/0.8.0 (Android)`; Room vẫn schema 4.

Đã thêm 14 kiểm thử: 6 kiểm thử JVM `PrayerEngineTest` (cấu trúc 8 bài và ký hiệu mẫu hợp lệ, tìm kiếm có/không dấu và rỗng, khớp dịp âm lịch/Tết/giao thừa/Táo quân/Thanh minh, điền ngày âm dương Can Chi và xưng danh, thiếu dữ liệu hồ sơ, tháng nhuận và kẹp phạm vi ngày), 1 kiểm thử Robolectric `PrayerStoreTest` lưu/khôi phục DataStore, 7 kiểm thử Compose `PrayerUiTest` (danh sách, dịp phù hợp, tìm kiếm và rỗng, chi tiết + sao chép clipboard, thiếu hồ sơ, hộp thoại thông tin, thẻ Hôm nay, Intent chia sẻ). Hai lần CI đầu của mốc đã bắt lỗi khai báo `PrayerActions` thiếu dấu `)` và hai ca kiểm thử (tìm kiếm nhiều từ khóa và ngày cuối năm âm 2024 chỉ có 29 ngày), đã sửa và chạy lại.

### Android CI #17 — 0.8.0 (8), đạt

[Job 160042461661](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51769265752/job/160042461661) của commit `b01f0a3` trên `main` hoàn tất thành công ngày 25/12/2026: biên dịch Kotlin, 9 ca `calendar-engine`, 8 ca `astrology-engine` và 97 ca `app` (114 đạt, 0 lỗi, 0 bỏ qua), Android Lint, đóng gói và xác minh chữ ký/package/version 0.8.0 (8)/activity APK debug đều đạt.

- [LichGiaDinh-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51769265752/artifacts/17842531700): ZIP 11.288.195 byte chứa `LichGiaDinh-debug.apk` 11.772.773 byte; SHA-256 APK `211ea5172eeaadd0c858b6e7fd09316a4dd8be94ccc602ac0dc3bfec93c8b0a2`; SHA-256 ZIP `68a119e42006a86ccf1311e16b9bb7d966fe28f497e70647870bc038c456a374`.
- [Báo cáo kiểm thử và lint](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51769265752/artifacts/17841882900): ZIP 108.472 byte.

Giới hạn: kiểm thử bằng JVM/Robolectric, chưa kiểm thử trên điện thoại thật bàn phím và ô địa chỉ nhiều dòng, hộp chọn ứng dụng chia sẻ thật, clipboard hệ thống thực tế, xoay màn hình/chữ lớn trong màn Văn khấn hay bắt gói mạng xác nhận không gửi dữ liệu khấn (mã nguồn không gọi mạng trong luồng văn khấn). Nội dung bài khấn là tiếng Việt; English vẫn chỉ áp dụng cho điều hướng và Cài đặt. Chưa có widget. CI còn cảnh báo Node.js 20, setup-java v4 và quyền thực thi `gradlew`. Không thực hiện mốc khác.



## Mốc widget màn hình chính — 0.9.0 (9)

Đã thêm widget Android Lịch Gia Đình trên màn hình chính (resize ngang/dọc, nhiều bản, target 2×2, min 110dp) với `CalendarWidgetEngine` thuần Kotlin dựng nội dung từ ngày hôm nay theo múi giờ đã chọn: thứ và ngày dương, ngày âm kèm năm Can Chi, Can Chi ngày/tháng/năm, dịp mùng 1/rằm/ngày lễ và tối đa ba sự kiện sắp tới. Nội dung theo kích thước: bản nhỏ hiển thị gọn ngày âm và Can Chi ngày, ẩn dịp/sự kiện; bản vừa hiển thị đầy đủ kèm một sự kiện; bản lớn hiển thị tối đa ba sự kiện và dòng Chưa có sự kiện sắp tới khi rỗng. `RemoteViews` dùng nền bo góc sáng/tối và màu chữ theo bảng màu, chế độ Sáng/Tối/Theo hệ thống đang chọn (đọc chung DataStore `settings`), danh mục ngày lễ từ Room (lỗi thì dùng bản đóng gói) và sự kiện từ Room; không lưu bản sao, không gọi mạng, Room vẫn schema 4.

Chạm widget mở `MainActivity` với action `OPEN_DAY` và epochDay của ngày đang hiển thị; `CalendarViewModel.openExternal` chọn đúng ngày đó kể cả khi tiến trình chưa tải xong. Widget tự cập nhật khi thêm/đổi kích thước, qua báo thức `AlarmManager.setAndAllowWhileIdle` đặt sau nửa đêm theo múi giờ lịch (hủy khi không còn widget), qua broadcast hệ thống đổi ngày/giờ/múi giờ và khởi động lại/cập nhật gói, khi mở ứng dụng và sau khi lưu/xóa sự kiện hoặc đổi cài đặt giao diện/múi giờ. Cập nhật nền giới hạn bởi báo thức không chính xác nên có thể trễ trong Doze; đã ghi rõ trong tài liệu. Nâng phiên bản 0.9.0 (9), User-Agent `LichGiaDinh/0.9.0 (Android)`.

Đã thêm 14 kiểm thử: 8 kiểm thử JVM `WidgetEngineTest` (nội dung ngày Tết 29/01/2025, Can Chi khớp engine, thứ tự/giới hạn sự kiện, kiểu tháng truyền thống, trạng thái rỗng trung thực, nội dung nhỏ/vừa/lớn, thiếu danh mục ngày lễ, ngưỡng kích thước, kẹp ngày 1900–2100) và 6 kiểm thử Robolectric `WidgetProviderTest` (áp dụng RemoteViews cho bản lớn/nhỏ/vừa kiểm tra chữ, sự kiện, màu bảng màu và ẩn/hiện; Intent mở đúng ngày; báo thức nửa đêm theo múi giờ và hủy; provider nhận broadcast hệ thống/gỡ widget không lỗi). Lần CI #18 đã bắt một ca kiểm thử báo thức so mốc cố định với thời điểm chạy thật, đã sửa và chạy lại.

### Android CI #19 — 0.9.0 (9), đạt

[Job 160053234948](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51772574161/job/160053234948) của commit `6839eeb` trên `main` hoàn tất thành công ngày 25/12/2026: biên dịch Kotlin, 9 ca `calendar-engine`, 8 ca `astrology-engine` và 111 ca `app` (128 đạt, 0 lỗi, 0 bỏ qua), Android Lint, đóng gói và xác minh chữ ký/package/version 0.9.0 (9)/activity APK debug đều đạt.

- [LichGiaDinh-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51772574161/artifacts/17844035848): ZIP 11.312.580 byte chứa `LichGiaDinh-debug.apk` 11.813.257 byte; SHA-256 APK `a3d041cbaad98985d8ced4a87cc3d9ad9a794fce2ddde150de9614d27acbe585`; SHA-256 ZIP `90d4765c053dd2631378dd4c07f90bf61da0e053448498b8a6d6142056b83256`.
- [Báo cáo kiểm thử và lint](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51772574161/artifacts/17843117924): ZIP 116.298 byte.

Giới hạn: kiểm thử bằng JVM/Robolectric với RemoteViews áp dụng trên Robolectric, chưa kiểm thử trên launcher/thiết bị thật việc thêm widget, kéo đổi kích thước, hiển thị màu tối/sáng theo launcher, chạm mở đúng ngày khi ứng dụng chưa mở hoặc đang mở, cập nhật sau nửa đêm trong Doze/tiết kiệm pin, khôi phục sau khởi động lại thật hay giới hạn chạy nền theo hãng. English vẫn chỉ áp dụng cho điều hướng/Cài đặt; widget dùng tiếng Việt theo nội dung lịch. CI còn cảnh báo Node.js 20, setup-java v4 và quyền thực thi `gradlew`. Không thực hiện mốc khác.




## Mốc tải, cài và phát hành nội bộ — 0.10.0 (10)

Đã thêm kiểm thử instrumented `InternalFlowTest` và workflow `android-instrumented-tests.yml` chạy trên emulator Android 34 (KVM): cài APK debug và APK kiểm thử, bật chế độ máy bay trước khi mở Activity, duyệt năm tab, kiểm tra Lịch tháng và chuyển tháng, Thời tiết rỗng khi ngoại tuyến, tạo sự kiện dương hôm nay rồi xóa, lưu năm sinh âm 1990 và kiểm tra Can Chi Canh Ngọ, mở Chính sách riêng tư, mở Văn khấn, tìm “ong cong”, mở bài Ông Công Ông Táo, kiểm tra không còn `{{`, sao chép và thấy thông báo Đã sao chép; chụp ảnh màn hình từng bước và lưu logcat, XML/HTML báo cáo, APK đã kiểm thử. Thêm testTag cho năm mục điều hướng. Android CI gọi workflow này sau khi verify đạt (tuần tự để tránh nghẽn mạng khi tải artifact Robolectric). Workflow `release.yml` chạy tay: kiểm tra hồi quy (biên dịch, 128 kiểm thử đơn vị, lint), luôn tạo và xác minh `LichGiaDinh-debug.apk` kèm phiên bản/số build, kích thước, SHA-256, changelog, báo cáo, liên kết tải; chỉ tạo `LichViet-release.apk` và `LichViet.aab` đã ký khi chọn `build_release=true` và có đủ bốn secrets ký release (cấu hình signingConfigs trong `app/build.gradle.kts`, không bật minify). Thêm `docs/release/CHANGELOG.md` và `docs/testing/DEVICE_TEST_GUIDE.md` hướng dẫn tải, cài, nâng cấp giữ dữ liệu và danh sách kiểm thử trên máy thật; cập nhật tài liệu đặc tả/kiểm thử/release. Nâng phiên bản 0.10.0 (10), User-Agent `LichGiaDinh/0.10.0 (Android)`; Room vẫn schema 4.

Trong quá trình kiểm chứng, emulator đã phát hiện lỗi thật trên Android: regex `\{\{([a-zA-Z]+)}}` trong `PrayerEngine` ném `PatternSyntaxException` trên ICU (chỉ lỗi trên Android, JVM không báo), đã sửa thành `\\}\\}`; lần chạy song song đầu còn gặp Robolectric không tải được artifact do nghẽn mạng và ca kiểm thử chờ nhãn “Can Chi và tiết khí” trong khi màn Lịch tháng hiển thị “Can Chi”, đã sửa và chạy lại. Các ca unit test app vẫn 111, astrology-engine 8, calendar-engine 9.

### Android CI #22 — 0.10.0 (10), đạt cả verify và instrumented

[Run 51777954408](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51777954408) trên `d73edb0` hoàn tất thành công ngày 25/12/2026:

- [Job 160070463711](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51777954408/job/160070463711) `verify / debug`: 9 ca `calendar-engine`, 8 ca `astrology-engine`, 111 ca `app` (128 đạt, 0 lỗi, 0 bỏ qua), Android Lint, APK debug 0.10.0 (10) 11.813.257 byte, SHA-256 `fc26aaa873d0dea88b42366a5f7f694621c2e58ec870c707e25f2b686cd76327`. [LichGiaDinh-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51777954408/artifacts/17845307249) ZIP 11.313.242 byte, SHA-256 `d1ca72e3495283135c1af8b8e0455c858a6ec6881a722d1071106dfdb5bcbd30`; [android-reports](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51777954408/artifacts/17845162618) ZIP 116.960 byte.
- [Job 160071534796](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51777954408/job/160071534796) `instrumented / instrumented`: emulator Android 34 boot, cài APK, chạy `InternalFlowTest` đạt 1/1 ca; APK đã kiểm thử 11.813.257 byte, SHA-256 `c5beac15c045e4093639bb02516788f9acd451321eb3afc9905655c8eebc11f9`, artifact [LichGiaDinh-internal-tested](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51777954408/artifacts/17845434977) ZIP 11.313.241 byte, SHA-256 `6414a0ad63c7bdb75244e45f58d299b2da5e75a2c9007949d8142e57a1228d0a`; [android-instrumented-reports](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51777954408/artifacts/17845629425) ZIP 12.547.483 byte gồm XML/HTML, logcat, ảnh chụp màn hình và APK.

### Release Build #1 — 0.10.0 (10), nhánh debug đạt

[Run 51779268037](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51779268037) ([job 160074644315](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51779268037/job/160074644315)) trên `9ac057a` (chạy để kiểm chứng workflow, sau đó bỏ trigger push để workflow chỉ chạy tay): hồi quy 128/128 kiểm thử, lint, tạo/xác minh APK debug 0.10.0 (10), ghi `versionCode=10 versionName=0.10.0`, chuẩn bị changelog và báo cáo; bước ký release bị bỏ qua đúng thiết kế vì chưa có secrets. [LichGiaDinh-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51779268037/artifacts/17846590708) ZIP 11.315.358 byte, SHA-256 `b5c95646fcac07e24837d4f5de705ab1639adf75272c0500ae5d8f7ee319719a`; [release-reports](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51779268037/artifacts/17846665478) ZIP 119.206 byte.

Giới hạn: nhánh ký thật `LichViet-release.apk`/`LichViet.aab` chưa chạy vì repo chưa cấu hình bốn secrets ký release; kiểm thử instrumented chỉ trên emulator Android 34 với một luồng chính, chưa phải ma trận nhiều API/thiết bị; các hành vi phụ thuộc máy thật (quyền thông báo/báo thức chính xác, khởi động lại, Doze, widget/launcher, chia sẻ, bàn phím, xoay màn hình, nâng cấp đè) chưa được kiểm thử theo hướng dẫn `DEVICE_TEST_GUIDE.md`; chưa có bằng chứng thiết bị thật nên không tuyên bố ổn định. CI còn cảnh báo Node.js 20, setup-java v4 và quyền thực thi `gradlew`. Không tự đăng Google Play. Không thực hiện mốc khác.



## Mốc cập nhật ứng dụng và khóa ký release cố định — 0.11.0 (11)

Đã thêm gói `updates` gồm `UpdateEngine` thuần Kotlin (so sánh `versionCode`, đọc JSON GitHub Releases và `update.json` bằng kotlinx.serialization thủ công, kiểm tra SHA-256/kích thước, tính SHA-256 khi tải), `UpdateRepository` với `OkHttpUpdateRemote` gọi GitHub Release mới nhất, tải `LichViet-release.apk` và lưu vào `filesDir/updates/`; `UpdateInstaller`/`AndroidUpdateInstaller` dùng `FileProvider` và mở trình cài đặt hệ thống sau khi kiểm tra quyền cài từ nguồn này (`REQUEST_INSTALL_PACKAGES`); `UpdateNotifications` tạo kênh `app_updates` và thông báo khi bản cập nhật đã tải; `UpdateScheduler`/`UpdateCheckReceiver` kiểm tra nền 24 giờ và khôi phục sau khởi động lại; `UpdateViewModel` điều phối kiểm tra thủ công/tự động, tải, cài đặt và trạng thái; `UpdateUi` thêm thẻ Cập nhật ứng dụng trong Cài đặt với phiên bản hiện tại, công tắc Tự động cập nhật (DataStore `settings` khóa `auto_update`), nút Kiểm tra cập nhật, hiển thị bản mới/ghi chú/tiến trình/lỗi và nút Tải và cập nhật hoặc Cài đặt bản cập nhật; `MainActivity` xử lý action `INSTALL_UPDATE` và kiểm tra khi mở ứng dụng. Không gửi dữ liệu cá nhân; cập nhật chỉ tải từ GitHub Releases của dự án; Android luôn hỏi xác nhận cài đặt.

Đã cấu hình ký release cố định để cập nhật đè giữ dữ liệu: thêm `setup-release-signing.yml` tự tạo khóa PKCS12 và commit `signing/release.keystore.b64` + `signing/signing.properties` (đã chạy thành công ở Setup Release Signing #2, commit `cedc4c6`); `release.yml` ưu tiên 4 secrets GitHub Actions (`RELEASE_KEYSTORE_BASE64`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`) nếu có, nếu không dùng khóa quản lý trong `signing/`; khi chọn `build_release=true` workflow ký APK/AAB, tạo `update.json` với versionCode/versionName/SHA-256/kích thước/ghi chú và đăng GitHub Release `v<versionName>` mới nhất. Tài liệu cập nhật: FEATURES/UI_SPEC/PRIVACY/ARCHITECTURE/DATABASE/TEST_PLAN/DEVICE_TEST_GUIDE/CHANGELOG/RELEASE_PROCESS; nâng phiên bản 0.11.0 (11), User-Agent `LichGiaDinh/0.11.0 (Android)`; Room vẫn schema 4.

Đã thêm 11 kiểm thử app: 4 ca `UpdateEngineTest`, 4 ca `UpdateRepositoryTest` (MockWebServer, kiểm tra tải/kiểm tra SHA-256/bản mới nhất/lỗi), 3 ca `UpdateUiTest` (Compose thẻ cập nhật, thông báo, lịch 24 giờ) và bổ sung `AppSettingsStoreTest` cho `auto_update`. Tổng app 122, astrology-engine 8, calendar-engine 9 = 139 kiểm thử đơn vị. Trong lần đầu, hai ca UI của app thất bại (SettingsUiTest trùng chữ "Phiên bản" do thẻ mới và UpdateUiTest thiếu Column bao ngoài) và workflow Setup lỗi keytool vì file tạm rỗng; đã sửa và chạy lại.

### Release Build #4 — 0.11.0 (11), đạt có ký release và đăng GitHub Release

[Run 51783692321](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51783692321) ([job 160088786929](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51783692321/job/160088786929)) trên `b7456e6` thành công: 139/139 kiểm thử đơn vị (9 engine, 8 astrology-engine, 122 app), lint, APK debug 11.863.054 byte (SHA-256 `4fc400b49bd233ffb6ad68d41ff4861d55418c8bb28330f1513a877609196ac3`), ký release bằng khóa managed, tạo `update.json`, đăng GitHub Release [v0.11.0](https://github.com/ThanhTaxiXanh/LichGiaDinh/releases/tag/v0.11.0): `LichViet-release.apk` 8.663.817 byte (SHA-256 `ca733bb1fab960795fe4d064a3dcdb4103ea55366cddeabbe59e44f9252670ee`), `LichViet.aab` 8.290.736 byte (SHA-256 `f93a34438b692ceeb0f06fc917072e28f33d9e53f5d16a98f7033f7a4870096b`), `update.json` 4.501 byte. Artifact: [LichViet-release](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51783692321/artifacts/17846929060) ZIP 16.387.756 byte, [LichGiaDinh-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51783692321/artifacts/17847033544) ZIP 11.372.797 byte, [release-reports](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51783692321/artifacts/17848251739) ZIP 131.165 byte.

Giới hạn: chưa kiểm thử trên điện thoại thật việc tải/cài cập nhật, quyền cài từ nguồn này, chạm thông báo, cập nhật đè giữ dữ liệu, báo thức nền 24 giờ/khởi động lại hay Doze; kiểm thử đơn vị không thay thế thiết bị thật. GitHub secrets ký release chưa thể ghi từ môi trường này nên dùng khóa cố định công khai trong `signing/`; khi thêm 4 secrets workflow sẽ tự ưu tiên khóa riêng. Không tự đăng Google Play; không tuyên bố ổn định trên thiết bị thật khi chưa có bằng chứng. Không thực hiện mốc iOS.

## Audit khắc phục — nhánh `ai/audit-remediation` (2026-12-25/26)

- Đã kiểm tra toàn bộ repository, lịch sử Git liên quan khóa ký, 5 workflow hiện có, các module và tài liệu. Báo cáo chi tiết: [INITIAL_AUDIT](../audit/INITIAL_AUDIT.md), [SECURITY_AUDIT](../audit/SECURITY_AUDIT.md), [CODE_QUALITY_AUDIT](../audit/CODE_QUALITY_AUDIT.md), [TEST_REPORT](../audit/TEST_REPORT.md), [REMEDIATION_REPORT](../audit/REMEDIATION_REPORT.md), [SIGNING_ROTATION](../release/SIGNING_ROTATION.md), [DEVICE_TEST_REQUIRED](../audit/DEVICE_TEST_REQUIRED.md).
- **P0 signing:** phát hiện `signing/release.keystore.b64` và `signing/signing.properties` (mật khẩu rõ) đã bị commit công khai; v0.11.0 ký bằng khóa này. Đã xóa hai tệp khỏi cây mã (còn trong lịch sử Git), xóa `setup-release-signing.yml`, sửa `release.yml` chỉ ký bằng 4 GitHub Secrets, không fallback khóa công khai, không đăng GitHub Release khi thiếu secrets. Chưa cấu hình secrets mới, chưa tạo khóa mới, chưa phát hành release mới; **P0 chưa hoàn tất** vì còn lịch sử Git và tính liên tục chữ ký v0.11.0.
- **Cập nhật:** thêm `AndroidApkVerifier` kiểm tra package, versionCode, chữ ký APK (hỗ trợ lineage Android 9+) sau SHA-256/kích thước; kiểm tra cùng origin APK/manifest và đuôi `.apk`; thêm test verifier giả.
- **Nhắc lịch:** đọc lại múi giờ đã lưu trước khi lập lịch (bù trường hợp tiến trình khởi động lại với cài đặt “Theo thiết bị”).
- **Kiểm thử:** thêm `CalendarMigrationTest` (Room 1→4, 2→4, 3→4); mở rộng bộ ngày Tết độc lập lên 47 dòng 2000–2030. CI lần đầu phát hiện dòng 2030 sai (03/02 thay vì 02/02, do khác Trung Quốc UTC+8); đã sửa và chạy lại.
- **CI/CD:** thêm `security-audit.yml`; emulator matrix API 33/34; concurrency cho Android CI. Không nâng cấp dependency, không đổi applicationId/package/Room schema/versionCode/versionName.
- **Kết quả thực tế trên commit `f9f5a75` (PR #1; code app/test giống `c251bac`):**
  - [Android CI #34](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51876741071) `verify / debug` ([job 160386339340](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51876741071/job/160386339340)) đạt: compile Kotlin, 143/143 kiểm thử đơn vị/Robolectric (9 engine, 8 astrology-engine, 126 app gồm 3 migration + 1 verifier mới), Android Lint, APK debug 0.11.0 (11) 11.863.054 byte SHA-256 `6c82187ac252608394404945ecb3a1a1c36be10de53b18913a00d6798b1c5692`, artifact [LichGiaDinh-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51876741071/artifacts/17882999126), báo cáo [android-reports](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51876741071/artifacts/17883737178).
  - `Security Audit` đạt trên PR ([run 51876741107](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51876741107), job 160386335058).
  - Emulator matrix API 33 ([job 160387383713](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51876741071/job/160387383713)) và API 34 ([job 160387383678](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51876741071/job/160387383678)) đều đạt `InternalFlowTest` trên emulator, tổng run 7m18s; artifact kiểm thử/báo cáo tách theo API (`LichGiaDinh-internal-tested-api33/api34`, `android-instrumented-reports-api33/api34`). Đây là emulator, không phải thiết bị thật. Commit `c251bac` trước đó cũng đạt cùng bộ kiểm thử trên Android CI #32; một run push trùng commit gặp lỗi tải Robolectric tạm thời và đã được xử lý bằng gom concurrency group theo nhánh.
- **Chưa kiểm thử:** release build có secrets, xác minh chữ ký APK thật trên emulator/thiết bị, cập đè lineage, Xiaomi/Redmi/POCO Android 13 thật; xem `docs/audit/DEVICE_TEST_REQUIRED.md`.