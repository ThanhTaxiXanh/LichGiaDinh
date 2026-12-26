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


## Thời tiết và AQI — 0.3

Kiểm thử JVM không gọi mạng ngoài:

- `WeatherModelsTest`: ánh xạ mã WMO tiêu biểu, ranh giới 6 mức US AQI theo tài liệu Open-Meteo, lọc giờ dự báo từ giờ hiện tại, chọn ngày hiện tại trong dự báo.
- `OpenMeteoRemoteTest`: dùng MockWebServer với JSON mẫu theo tài liệu Weather API, Air Quality API và Geocoding API; kiểm tra tham số bắt buộc, giá trị hiện tại/giờ/ngày, AQI thiếu trả về null, tìm kiếm rỗng không gọi mạng, không có kết quả ném lỗi địa điểm, HTTP 503 thử lại một lần rồi thành công, HTTP 400 không thử lại, timeout thành lỗi mạng sau số lần giới hạn, JSON hỏng thành lỗi API.
- `WeatherRepositoryTest`: lưu và đọc lại cache Room giả lập đầy đủ; lỗi AQI vẫn giữ thời tiết không bịa AQI; lỗi mạng không xóa cache cũ; lỗi ghi cache vẫn trả ảnh chụp kèm cờ cảnh báo; tọa độ sai bị từ chối trước khi gọi mạng; tên địa điểm trống có nhãn dự phòng trung thực.
- `WeatherUiTest` (Robolectric + Compose UI test): trạng thái trống không có số liệu giả; snapshot cache hiển thị đủ địa điểm, nhiệt độ, cảm giác, cao/thấp, ẩm, gió, UV, AQI, thời điểm, ngoại tuyến, dự báo giờ/ngày và ghi công; nút làm mới và tìm gửi đúng sự kiện; lỗi có cache hiện Thử lại và giữ dữ liệu; thẻ Hôm nay hiển thị tóm tắt, nhãn ngoại tuyến và mở tab Thời tiết; thẻ trống hướng dẫn bắt đầu.

Chưa kiểm thử: gọi API thật trên thiết bị, xin quyền GPS thực, Geocoder thực, cài đặt nâng cấp từ schema 1 lên schema 2 trên máy thật, trải nghiệm xoay màn hình/chữ lớn trong tab Thời tiết. Các mục này cần kiểm thử giả lập hoặc thiết bị ở mốc kiểm thử thiết bị.


## Sự kiện âm dương — 0.4

- `EventEngineTest`: sự kiện dương không lặp, bắt đầu xa trong tương lai, hằng ngày/tuần, hằng tháng ngày 31 dùng cuối tháng, hằng năm 29/02 dùng 28/02 năm thường và 29/02 năm nhuận; kiểm tra biểu mẫu tên trống, ngày dương 31/02, ngày âm 30 trong tháng 29 ngày, tháng nhuận không tồn tại, Tết 2025 là 29/01/2025; sự kiện âm hằng năm khớp ngày chuyển đổi qua các năm 2024–2030; tháng nhuận gốc 2025/6 rơi về tháng thường cùng số ở năm không có tháng nhuận 6; ngày 30 âm rơi về ngày 29 ở tháng thiếu; hằng tháng âm đi qua tháng thiếu; hằng ngày/tuần âm neo theo ngày dương gốc; sắp xếp/giới hạn sự kiện sắp tới; biên 2100 và năm ngoài phạm vi.
- `EventRoomTest` (Robolectric): tạo sự kiện âm qua `EventRepository`, đóng database, mở lại cùng tệp và xác nhận dữ liệu còn nguyên; sửa giữ id; luồng `events` phản ánh bản sửa; xóa sạch.
- `EventCalendarPageTest`: sự kiện âm cá nhân xuất hiện trong chi tiết ngày, lưới tháng và mục Sự kiện của bạn trên Hôm nay; chỉ sự kiện tương lai được đưa vào mục Hôm nay.
- `EventsUiTest` (Robolectric + Compose): trạng thái trống và nút thêm; danh sách Sắp tới hiển thị lần kế tiếp và mở chi tiết; chi tiết Đã qua hiển thị ngày gốc, ghi chú, nút Sửa, hộp thoại xác nhận Xóa; biểu mẫu hiển thị lỗi, xem trước ngày dương, tháng nhuận và chuyển sự kiện nhập liệu/lưu/hủy; mục Sự kiện của bạn hiển thị đếm ngược và chọn ngày.

Chưa kiểm thử: nâng cấp Room schema 2→3 trên máy thật, nhập liệu bàn phím số thực tế, xoay màn hình/chữ lớn trong tab Sự kiện, thông báo nhắc sự kiện (mốc sau).


## Nhắc lịch — 0.5

- `ReminderPlannerTest`: giờ mặc định 08:00 và ba công tắc tắt mặc định; nhắc trước 1 ngày, đúng ngày trước giờ, đúng ngày sau giờ không còn; khoảng tùy chỉnh 5 ngày và giờ tùy chỉnh; sự kiện lặp bỏ qua lần đã qua giờ và tìm lần kế tiếp; sự kiện không nhắc không sinh alarm; bật mùng 1/rằm/giao thừa sinh đúng ba khóa duy nhất tại 08:00, giao thừa là ngày cuối năm âm lịch, rằm có ngày âm 15; tháng nhuận vẫn có mùng 1; tắt công tắc không sinh dịp; sự kiện/dịp trùng không sinh khóa trùng; mã yêu cầu PendingIntent ổn định và khác nhau.
- `ReminderSchedulerTest` (Robolectric + Room): lập lịch đọc sự kiện từ Room, tạo đúng một alarm cho mỗi khóa; gọi lại nhiều lần hủy khóa cũ và không nhân bản; bộ lập lịch mới (mô phỏng khởi động lại) đọc Room và tập khóa đã lưu để khôi phục; sửa số ngày nhắc cập nhật giờ kích hoạt; xóa sự kiện hủy nhắc cũ; thiếu quyền báo thức chính xác dùng cờ không chính xác; bật/tắt dịp thêm và hủy đúng alarm.
- `ReminderNotificationTest` (Robolectric): từ chối quyền thông báo trả false, không đăng, không crash; cấp quyền thì đăng đúng tiêu đề/nội dung vào kênh nhắc.
- `SettingsUiTest` (Robolectric + Compose): kiểm tra parse giờ/phút hợp lệ và ngoài miền; màn Cài đặt hiển thị 08:00, công tắc và giải thích quyền/báo thức chính xác; trạng thái quyền bị từ chối có nút cấp quyền; hộp thoại đổi giờ gửi đúng giờ/phút; công tắc gửi đúng thay đổi; khi đã cấp quyền hiển thị Đã cấp và ẩn nút xin quyền.
- `EventsUiTest`/`EventEngineTest`/`EventRoomTest` bổ sung: lựa chọn nhắc và số ngày tùy chỉnh được chuyển đúng, lỗi số ngày hiển thị; Room giữ `reminderDaysBefore` sau đóng/mở lại và cập nhật đúng; kiểm tra validation 0/31 ngày và ánh xạ đúng ngày/1–3 ngày.

Chưa kiểm thử trên thiết bị thật: hộp thoại quyền thông báo Android 13+, quyền báo thức chính xác Android 12+, khởi động lại thật, đổi giờ/múi giờ thật, tối ưu pin theo hãng, thời điểm giao thông báo thực tế và nâng cấp Room schema 3→4 trên máy thật.


## Tùy chỉnh giao diện và lịch — 0.6

- `AppSettingsStoreTest` (Robolectric + DataStore tệp thật): giá trị mặc định đúng; ghi đủ 8 trường (bảng màu, chế độ, kiểu tháng âm, đầu tuần, múi giờ, ngôn ngữ, tab mở đầu); đóng DataStore bằng cách hủy scope, mở instance mới trên cùng tệp và xác nhận khôi phục đủ; 8 bảng màu có nhãn và màu sáng/tối riêng; mặc định múi giờ Asia/Ho_Chi_Minh.
- `ThemeAndFormatTest` (Robolectric + Compose): `CalendarTheme` áp dụng đúng màu chính sáng khi chọn Đỏ son/Sáng và màu tối khi đổi Tím Huế/Tối, nền đổi theo; tên tháng âm số và truyền thống (Giêng/Tư/Chạp), tiêu đề ngày âm đổi theo cài đặt; đầu tuần Thứ Hai giữ offset cũ, đầu tuần Chủ nhật đặt CN đầu cột và ngày 01/09/2024 vào ô đầu; lưới tháng render không lỗi ở cỡ chữ 2x và khung dọc 320×640 lẫn ngang 640×320.
- `SettingsUiTest` bổ sung: bấm từng bảng màu/chế độ/kiểu tháng/đầu tuần/múi giờ/ngôn ngữ/tab mở đầu gửi đúng callback; thông tin phiên bản, nhà phát triển hiển thị; mở hộp thoại Chính sách riêng tư và Giấy phép thư viện, đọc nội dung rồi đóng; đặt `LocalAppLanguage = ENGLISH` và phóng chữ 2x vẫn render tiêu đề Settings/Notifications/Appearance/Calendar settings/About.

Chưa kiểm thử trên thiết bị thật: đổi màu và chữ lớn trong toàn bộ năm tab, xoay màn hình thật, khôi phục cấu hình sau khi Android dừng tiến trình, hành vi hệ thống khi đổi múi giờ thiết bị, nội dung tiếng Anh ngoài điều hướng/Cài đặt (bản 0.6 chưa dịch toàn bộ lịch/thời tiết/sự kiện).


## Tuổi và ngũ hành — 0.7

- `AstrologyTest` (JVM, `astrology-engine`, không gọi mạng): sinh dương sát Tết 2025 (28/01 thuộc năm âm 2024 Giáp Thìn, 29/01 thuộc 2025 Ất Tỵ; tuổi dương 0, tuổi mụ tăng từ 1 lên 2); tách biệt tuổi dương (đủ năm theo ngày dương, tăng sau sinh nhật) và tuổi mụ (theo năm âm, tăng từ Tết); nhập năm sinh âm 1990 tính tuổi mụ trực tiếp và đánh dấu tuổi dương là ước tính; Can Chi, con giáp Việt (Mèo), ngũ hành và tên nạp âm khớp các năm đã biết 1984, 2023, 2025, 2026; tam hợp, lục hợp, tương xung theo bảng 12 chi (ví dụ Tý và Tỵ); đủ 12 chi có đối tác phân biệt và không trùng chính mình; từ chối ngày sinh tương lai, trước 1900, năm âm ngoài 1900..năm âm hiện tại; giữ ngày sinh âm cho hiển thị khi nhập ngày dương.
- `BirthProfileStoreTest` (Robolectric + DataStore tệp thật): lưu ngày sinh dương, đóng và mở lại instance mới trên cùng tệp để khôi phục; lưu năm sinh âm, đóng/mở lại và khôi phục.
- `SettingsUiTest` bổ sung: thẻ Tuổi của bạn hiển thị kết quả đúng cho ngày sinh dương 29/01/2025 (tuổi dương 1, tuổi mụ 2, Can Chi Ất Tỵ, con giáp Rắn, Hỏa (Phú Đăng Hỏa), tam hợp Dậu/Sửu, lục hợp Thân, tương xung Hợi, ngày sinh dương); bấm Lưu ngày sinh gửi đúng ngày; chuyển sang Năm sinh âm, nhập 1990 và gửi đúng giá trị.

Chưa kiểm thử trên thiết bị thật: hộp thoại chọn ngày Material3, bàn phím số thực tế, lưu/xoay màn hình khi hộp thoại mở, thay đổi ngày hiện tại qua Tết khi ứng dụng mở, và xác nhận không có gói tin mạng từ thông tin tuổi bằng cách bắt gói trên thiết bị.


## Văn khấn — 0.8

- `PrayerEngineTest` (JVM): đủ 8 bài khấn với 8 dịp, id duy nhất, đủ trường cấu trúc và không dùng ký hiệu mẫu lạ; tìm kiếm rỗng trả đủ 8 bài, tìm theo tiêu đề/dịp/lời khấn/lễ vật, không phân biệt dấu tiếng Việt (ông táo/ong cong, cá chép/ca chep, Rằm tháng Bảy/ram thang bay, Thanh minh, Văn khấn ngày giỗ) và trả rỗng khi không khớp; khớp dịp theo lịch âm (mùng 1 Tết, giao thừa ngày cuối năm, rằm tháng Giêng, rằm tháng Bảy, 23 tháng Chạp, ngày giỗ không tự khớp, ngoài phạm vi 1900–2100) và tiết Thanh minh theo tiết khí; điền ngày âm/dương/năm Can Chi và câu xưng danh khi có đủ tên, địa chỉ; bỏ gọn câu xưng danh khi thiếu cả hai, thiếu một trong hai hoặc chỉ có khoảng trắng, không còn `{{…}}`; điền tháng nhuận và kẹp ngày ngoài phạm vi.
- `PrayerStoreTest` (Robolectric + DataStore tệp thật): mặc định rỗng; lưu tên/địa chỉ được cắt khoảng trắng; lưu đè và đóng/mở lại instance mới trên cùng tệp vẫn khôi phục.
- `PrayerUiTest` (Robolectric + Compose): danh sách hiển thị đủ 8 bài, dịp phù hợp và nhãn Phù hợp ngày đang chọn, gọi đúng sự kiện ngày trước/hôm nay/mở chi tiết; tìm kiếm lọc còn đúng bài và hiện trạng thái không có kết quả; chi tiết hiển thị ngày dương, âm lịch, Can Chi, câu xưng danh đã điền, không còn ký hiệu mẫu, bấm Sao chép ghi đúng văn bản vào clipboard và hiện Đã sao chép; thiếu hồ sơ vẫn hiển thị bài và bỏ câu xưng danh; hộp thoại Thông tin khấn nhận tên/địa chỉ, gửi Lưu/Hủy; thẻ Văn khấn trên Hôm nay hiển thị dịp và mở màn; `shareIntentFor` tạo ACTION_SEND văn bản thuần.

Chưa kiểm thử trên thiết bị thật: bàn phím và ô địa chỉ nhiều dòng, hộp chọn ứng dụng chia sẻ thật, bảng clipboard hệ thống thực tế, xoay màn hình/chữ lớn trong màn Văn khấn, và bắt gói mạng để xác nhận lần nữa không có dữ liệu khấn gửi đi (mã nguồn không gọi mạng trong module văn khấn).


## Widget màn hình chính — 0.9

- `WidgetEngineTest` (JVM): dựng nội dung cho ngày Tết 29/01/2025 gồm thứ, ngày dương, ngày âm kèm năm Can Chi, Can Chi ngày/tháng/năm khớp engine, nhãn Mùng 1 và Tết Nguyên đán, sự kiện sắp tới đúng thứ tự và bỏ sự kiện đã qua; kiểu tên tháng truyền thống (tháng Giêng) và sự kiện âm lặp; ngày không dịp/không sự kiện trả rỗng trung thực và dòng Chưa có sự kiện sắp tới; nội dung nhỏ/vừa/lớn giới hạn 0/1/3 sự kiện, ẩn/hiện dịp và dùng ngày âm/Can Chi rút gọn ở bản nhỏ; thiếu danh mục ngày lễ vẫn có mùng 1 mà không bịa ngày lễ; ngưỡng chọn kích thước theo minWidth/minHeight; kẹp ngày ngoài 1900–2100 và biên 1900/2100; giới hạn maxEvents.
- `WidgetProviderTest` (Robolectric): áp dụng `RemoteViews` cho bản lớn kiểm tra chữ thứ, ngày dương, ngày âm, Can Chi, dịp, hai sự kiện hiển thị và dòng thứ ba ẩn, màu chính theo bảng màu đỏ son; bản nhỏ kiểm tra ngày âm rút gọn, chỉ Can Chi ngày, ẩn dịp/sự kiện và màu tối Tím Huế; bản vừa không có sự kiện hiện dòng rỗng và ẩn dịp; `widgetOpenIntent` mang đúng action, epochDay và cờ; báo thức nửa đêm tính đúng mốc 00:00:30 ngày kế theo Asia/Ho_Chi_Minh, đặt vào AlarmManager và hủy được; provider nhận các broadcast đổi ngày/giờ/múi giờ, khởi động lại, gỡ widget mà không lỗi.

Chưa kiểm thử trên thiết bị thật: thêm widget từ launcher, kéo đổi kích thước thật, hiển thị màu tối/sáng theo launcher, chạm widget khi ứng dụng chưa mở và khi đang mở để mở đúng ngày, cập nhật sau nửa đêm trong Doze/tiết kiệm pin, khôi phục sau khởi động lại thật và giới hạn chạy nền theo hãng.


## Kiểm thử nội bộ và phát hành — 0.10

- `InternalFlowTest` (instrumented, Android 34 emulator, chế độ máy bay do `UiAutomation` bật trước khi mở Activity): chờ màn Hôm nay ngoại tuyến; mở Lịch, kiểm tra tiêu đề tháng hiện tại, bấm Tháng sau và kiểm tra tiêu đề tháng kế tiếp; mở Thời tiết kiểm tra trạng thái Chưa có dữ liệu thời tiết khi ngoại tuyến; mở Sự kiện, tạo sự kiện dương hôm nay tên “Sự kiện kiểm thử”, thấy trong danh sách, mở chi tiết, xóa và xác nhận biến mất; mở Cài đặt, chọn Năm sinh âm, nhập 1990, lưu và kiểm tra Can Chi Canh Ngọ; mở hộp thoại Chính sách riêng tư và đóng; quay lại Hôm nay, mở Văn khấn, tìm “ong cong”, mở bài Ông Công Ông Táo, kiểm tra lời khấn và không còn `{{`, bấm Sao chép và kiểm tra thông báo Đã sao chép; chụp ảnh màn hình từng bước vào thư mục ngoài của ứng dụng để workflow kéo về khi có thể.
- Workflow `android-instrumented-tests.yml`: cài SDK/emulator, bật KVM, dựng APK debug và APK kiểm thử, chạy `:app:connectedDebugAndroidTest`, luôn lưu `android-instrumented-reports` gồm XML/HTML kết quả, ảnh chụp, ảnh màn hình cuối, logcat và APK đã kiểm thử (`LichGiaDinh-internal-tested`). Android CI gọi workflow này song song với `android-build.yml`.
- Workflow `release.yml` (chạy tay): kiểm tra hồi quy biên dịch/kiểm thử đơn vị/lint; dựng và xác minh APK debug, ghi phiên bản/số build/kích thước/SHA-256, changelog và báo cáo, luôn tải `LichGiaDinh-debug` và `release-reports`; chỉ dựng `LichViet-release.apk`/`LichViet.aab` đã ký khi `build_release=true` và có đủ secrets ký release, xác minh chữ ký/package/activity và tải artifact `LichViet-release`.
- Hướng dẫn tải, cài, nâng cấp và danh sách kiểm thử máy thật nằm trong `docs/testing/DEVICE_TEST_GUIDE.md`.

Đã xác minh trên CI: Android CI #22 (verify + instrumented trên emulator Android 34) và Release Build #1 (nhánh debug, chưa có secrets). Chưa kiểm thử: nhánh release có ký thật cần secrets của người dùng (chưa cấu hình trong repo); hành vi máy thật theo danh sách trong `DEVICE_TEST_GUIDE.md`; thời gian chờ/Doze thực tế; nâng cấp đè giữa các bản debug khác chữ ký runner.


## Cập nhật ứng dụng và khóa ký release — 0.11

- `UpdateEngineTest` (JVM): so sánh `versionCode`; đọc `update.json` hợp lệ/thiếu/sai SHA/versionCode 0/hỏng JSON; dựng `UpdateRelease` từ JSON GitHub Releases và manifest, kiểm tra URL/tag/notes; từ chối thiếu `update.json`, thiếu APK, lệch kích thước hoặc JSON hỏng; tính SHA-256 và chép giới hạn kích thước.
- `UpdateRepositoryTest` (Robolectric + MockWebServer): kiểm tra HTTP tới `/latest`, `/update.json`, tải `/LichViet-release.apk`; nhận bản mới khi `versionCode` lớn hơn, báo đã mới nhất khi bằng, lỗi khi thiếu manifest hoặc HTTP 404; tải đúng và xác minh SHA-256, lưu tệp; tải sai hash bị từ chối và không để lại tệp cuối.
- `UpdateUiTest` (Robolectric + Compose): thẻ Cập nhật ứng dụng hiển thị phiên bản hiện tại, bản mới/ghi chú, nút kiểm tra/tải/cài gọi đúng callback, công tắc tự động cập nhật gọi đúng giá trị, trạng thái đã tải đổi sang nút Cài đặt, hiển thị tiến trình/thông báo/lỗi; thông báo cập nhật tôn trọng quyền POST_NOTIFICATIONS; bộ lập lịch đặt và hủy báo thức 24 giờ.
- `AppSettingsStoreTest` bổ sung: khóa `auto_update` mặc định false, lưu true và khôi phục sau khi mở lại DataStore.
- Kiểm thử thủ công cần làm trên máy thật: tạo GitHub Release có `update.json`/`LichViet-release.apk` từ `release.yml`, cài bản release cũ, bấm Kiểm tra cập nhật, tải, xác nhận quyền cài đặt, cài đè giữ dữ liệu; bật Tự động cập nhật, kiểm tra khi mở ứng dụng, báo thức nền/khởi động lại, thông báo và chạm cài đặt; thử mất mạng, tệp sai hash và bản đã mới nhất. Chưa thực hiện trên thiết bị thật.

Đã xác minh trên CI (trước audit): Release Build #4 (139/139 kiểm thử đơn vị, lint, APK debug, ký release bằng khóa managed, đăng GitHub Release v0.11.0 với APK/AAB/update.json). Chưa kiểm thử: cập nhật thực tế trên điện thoại, quyền cài đặt, thông báo, báo thức nền/khởi động lại và Doze; secrets ký riêng chưa cấu hình (khóa managed công khai trong `signing/` đã bị lộ và bị xóa khỏi cây mã trong audit; cần cấu hình 4 secrets trước khi phát hành release mới).

## Audit và củng cố — nhánh `ai/audit-remediation`

- `CalendarMigrationTest` (Robolectric): tạo database thô schema 1/2/3 rồi mở Room với `MIGRATION_1_2`, `MIGRATION_2_3`, `MIGRATION_3_4`; xác nhận dữ liệu bảng `holidays`, `weather_cache`, `events` cũ còn nguyên, cột `reminderDaysBefore` được thêm và dùng được.
- `UpdateRepositoryTest` bổ sung: từ chối và xóa APK khi `ApkVerifier` báo chữ ký không khớp; `UpdateEngineTest` bổ sung: từ chối APK/manifest khác origin hoặc asset không phải `.apk`.
- `VietnameseCalendarTest` mở rộng bộ ngày Tết độc lập 2000–2030 (47 dòng CSV; 2030 dùng ngày Tết Việt 02/02/2030, khác Trung Quốc do múi giờ UTC+7) và giữ khứ hồi toàn dải 1900–2100.
- Workflow `security-audit.yml`: kiểm tra không còn keystore/signing.properties trong repo, không có mẫu mật khẩu hardcoded/private key block, không `write-all`, không tham chiếu khóa công khai cũ, allowlist quyền manifest, receiver nội bộ/FileProvider không export, không URL HTTP cleartext trong mã app.
- Workflow `android-instrumented-tests.yml`: matrix emulator API 33 và 34, artifact tách theo API.
- Chưa kiểm thử: hành vi xác minh chữ ký APK thật trên thiết bị/emulator với APK ký đúng/sai, cập nhật đè bằng khóa xoay vòng có lineage, và toàn bộ danh sách thiết bị thật.
