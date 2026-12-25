# Kiến trúc 0.1

`app` (min 26, target 35) phụ thuộc `calendar-engine` (Kotlin JVM, JDK 17). `java.time.LocalDate` biểu diễn ngày dân sự không gắn giờ; thuần JVM không có Context, Room hay Compose. Khi chuyển nền tảng, ánh xạ hợp đồng năm/tháng/ngày/cờ nhuận và dùng lại fixture CSV; không giả định mã JVM chạy được trên iOS.

`Application` sở hữu đồ thị phụ thuộc thủ công, một Room và DataStore duy nhất. Factory cấp repository qua constructor ViewModel phạm vi Activity. Một dòng trạng thái bất biến cho hai đích Navigation Compose. Khôi phục lựa chọn qua SavedStateHandle, không ghi trạng thái vuốt vào DB. Không để Composable truy vấn hoặc tính lịch. Mô hình tháng tính ở Default; Room và DataStore thực hiện I/O bất đồng bộ. Ngày Việt Nam lấy theo UTC+07:00, không phụ thuộc múi giờ máy.

## Tính lịch

Dùng quy tắc thiên văn lịch Việt hiện đại: ngày địa phương chứa sóc bắt đầu tháng, tháng chứa đông chí là tháng 11. Giữa hai tháng 11 nếu có 13 tháng, tháng đầu tiên không có trung khí lặp số tháng trước. So sánh cung 30° của Mặt Trời lúc bắt đầu hai ngày sóc liên tiếp, không so trực tiếp thời điểm hai hiện tượng. Chỉ số ngày Julius nguyên tại trưa dùng cho Can Chi ngày. Cờ nhuận là một phần khóa tháng, không suy đoán khi đổi ngược.

Cơ sở toán: Jean Meeus, *Astronomical Algorithms*, ấn bản 2, chương 25 và 49. Đây là xấp xỉ, đặc biệt nhạy khi hiện tượng gần nửa đêm. Khung sử dụng là lịch UTC+7 quy ước, không tái hiện các múi giờ lịch sử từng vùng. Không dùng dữ liệu lịch Trung Quốc làm chuẩn.


## Giờ và tiết khí — 0.2

`AuspiciousHours` dùng 12 chi và chỉ số ngày chung với Can Chi. Bảng sáu cặp ngày đối chiếu [Đồ Cúng Tâm Linh](https://docungtamlinh.com.vn/gio-hoang-dao/) và [Ngày Đẹp](https://ngaydep.vn/gio-hoang-dao-la-gi-cach-tinh/). Theo hệ này, Tý là [23:00 hôm trước, 01:00); khoảng tiếp theo tính cả giờ bắt đầu, không tính giờ kết thúc. Từ 23:00 xem bảng của ngày kế, không đổi ngày dân sự. Giờ tốt tiếp theo phải bắt đầu sau thời điểm đang xem và được tính lại theo bảng mới nếu qua ngày. Không hiệu chỉnh giờ mặt trời địa phương.

Tuổi hợp lấy hai chi còn lại của nhóm tam hợp (cách 4 và 8 chi); tuổi xung lấy chi đối diện theo lục xung (cách 6 chi), theo [bảng Bát Tự VN](https://www.bat-tu.vn/blog/luc-hop-luc-xung-12-dia-chi). Chỉ xét chi ngày dân sự, không luận giải cá nhân hay đưa ra dự báo khoa học.

`SolarTerms` chia kinh độ biểu kiến của Mặt Trời thành 24 cung 15°, từ Xuân phân ở 0°. Với ngày chuyển tiết, tìm nhị phân phút đầu thuộc cung mới trong giờ Việt Nam. Dùng cùng công thức Meeus với lịch âm, giữ bước 30° tại 00:00 cho trung khí. Giờ giao tiết là xấp xỉ; độ phân giải một phút không đồng nghĩa sai số một phút.


## Thời tiết và AQI — 0.3

`weather/WeatherModels.kt` chứa mô hình thuần Kotlin, ánh xạ mã WMO sang tiếng Việt, phân loại US AQI và giới hạn dự báo; không phụ thuộc Android Context. `OpenMeteoRemote` gọi ba dịch vụ HTTPS bằng OkHttp và đọc JSON bằng kotlinx.serialization: Weather API cho hiện tại, theo giờ và 7 ngày; Air Quality API cho US AQI, PM2.5, PM10 hiện tại; Geocoding API cho tên địa điểm. `WeatherRepository` điều phối gọi mạng, chuẩn hóa tên địa điểm, lưu cache qua Room và đọc lại cache; địa điểm có tọa độ ngoài miền hợp lệ bị từ chối trước khi gọi mạng. AQI là dữ liệu bổ sung: lỗi API AQI không xóa dự báo thời tiết và không tạo số AQI giả.

Mạng: OkHttp giới hạn kết nối 8 giây, đọc 10 giây, tổng 15 giây; tối đa 2 lần thử cho lỗi IOException hoặc HTTP 429/5xx, chờ 300 ms giữa các lần; HTTP 4xx không thử lại; phản hồi không phải JSON hoặc có `error: true` trở thành lỗi API. Không có API key vì bản miễn phí Open-Meteo không yêu cầu; không cấu hình khóa giả.

Vị trí: `LocationProvider` tách giao diện khỏi Android; `AndroidLocationProvider` dùng LocationManager, ưu tiên vị trí đã biết còn mới trong 10 phút, nếu không thì yêu cầu một lần cập nhật (tối đa 12 giây mỗi nhà cung cấp), dự phòng vị trí cũ trong 24 giờ. Tên địa điểm lấy từ Geocoder của hệ điều hành nếu có; nếu không, hiển thị tọa độ làm nhãn trung thực. Quyền `ACCESS_FINE_LOCATION` và `ACCESS_COARSE_LOCATION` chỉ được xin khi người dùng bấm nút trong tab Thời tiết. `WeatherViewModel` giữ trạng thái tải, làm mới, tìm kiếm, định vị, lỗi, ngoại tuyến và cảnh báo không lưu được cache; khi lỗi, ảnh chụp đang hiển thị vẫn được giữ nguyên. Không tự động gọi mạng khi mở ứng dụng.

### Điều khoản và ghi công Open-Meteo

Đối chiếu [Terms of Use](https://open-meteo.com/en/terms) ngày 25/12/2026:

- API miễn phí chỉ dành cho mục đích phi thương mại, giới hạn 10.000 lệnh/ngày, 5.000 lệnh/giờ và 600 lệnh/phút; dữ liệu theo CC BY 4.0.
- Ứng dụng có quảng cáo, gói trả phí hoặc là sản phẩm thương mại được xem là sử dụng thương mại; khi đó cần đăng ký gói trả phí của Open-Meteo, dùng máy chủ `customer-api.open-meteo.com` và API key. Bản 0.3 đang dùng endpoint miễn phí không khóa, vì vậy chưa được xác nhận đủ điều kiện thương mại cho đến khi có gói trả phí.
- Giao diện ghi công Open-Meteo (CC BY 4.0) và Open-Meteo / CAMS ENSEMBLE cho chất lượng không khí. Tọa độ địa điểm được gửi tới Open-Meteo khi tìm, định vị hoặc làm mới; không gửi ngày sinh hay dữ liệu lịch.


## Sự kiện — 0.4

`events/EventModels.kt` tách hoàn toàn khỏi Android: `Event`, `EventFormInput`, `EventValidation`, `EventOccurrence` và `EventEngine`. `EventEngine.validateForm` kiểm tra tên, ngày dương theo `YearMonth`, ngày âm theo `VietnameseCalendar.lunarMonth`, tháng nhuận theo `leapMonth` và phạm vi 1900–2100; không tự chuẩn hóa ngày gốc không tồn tại. `EventEngine.occurrenceOn(event, date)` quyết định một sự kiện có xuất hiện trong ngày dương cụ thể và trả về danh sách điều chỉnh (`SOLAR_SHORT_MONTH`, `LUNAR_SHORT_MONTH`, `LUNAR_NO_LEAP_MONTH`). `nextOccurrence` tìm lần kế tiếp trong tối đa 400 ngày cho sự kiện lặp đã bắt đầu, hoặc trả ngày gốc nếu còn ở tương lai; `upcomingEvents` sắp xếp theo ngày rồi id và giới hạn số dòng.

`EventRepository` bọc `EventDao` Room: luồng `events` phát danh sách sau mỗi thay đổi; lưu dùng insert cho id 0 và update cho id có sẵn; xóa theo id; kiểm tra ngày gốc hợp lệ trước khi ghi. `EventViewModel` quản lý tab Sắp tới/Đã qua, danh sách, chi tiết, biểu mẫu thêm/sửa, chuyển đổi Dương↔Âm khi đổi loại lịch, kiểm tra hợp lệ và trạng thái lưu/xóa. Quy tắc phân loại: sự kiện lặp luôn ở Sắp tới theo lần kế tiếp; Đã qua chỉ chứa sự kiện không lặp có ngày gốc trước hôm nay. Quy tắc điều chỉnh ngày được ghi trong FEATURES và hiển thị ở biểu mẫu, chi tiết và danh sách khi lần xuất hiện bị điều chỉnh.

`CalendarViewModel` thu cùng luồng `EventRepository.events` và truyền danh sách sự kiện vào `CalendarPage`; trang tháng đánh dấu ngày có sự kiện bằng hình thoi, chi tiết ngày liệt kê tên sự kiện, Hôm nay hiển thị mục Sự kiện của bạn với lần kế tiếp gần nhất. Khi luồng sự kiện lỗi, lịch vẫn dùng lịch và ngày lễ, kèm thông báo chưa đọc được sự kiện. Không có đồng bộ mạng hay tài khoản.


## Nhắc lịch — 0.5

`notifications/ReminderModels.kt` chứa `ReminderSettings`, `PlannedReminder`, `ReminderPlanner`, `ReminderScheduler`; thuần Kotlin, không phụ thuộc Android. `ReminderPlanner.plan` nhận sự kiện, cài đặt và thời điểm hiện tại theo múi giờ `Asia/Ho_Chi_Minh`, sinh tối đa một nhắc kế tiếp cho mỗi sự kiện có `reminderDaysBefore` và cho mỗi dịp được bật (mùng 1, rằm, giao thừa). Sự kiện dùng `EventEngine.nextOccurrence`; nếu giờ nhắc của lần gần nhất đã qua, sự kiện lặp tìm lần sau (tối đa 64 vòng), sự kiện không lặp dừng. Dịp đặc biệt duyệt tối đa 400 ngày để tìm ngày phù hợp kế tiếp; giao thừa xác định theo tháng cuối cùng của `lunarYear`, không đoán theo ngày 30. Mỗi nhắc có khóa ổn định: `event:<id>` hoặc `occasion:first_day/full_moon/new_year_eve`; mã yêu cầu PendingIntent dương cho sự kiện và âm cố định cho dịp, id thông báo riêng.

`ReminderPreferences.kt` lưu DataStore `reminders`: giờ mặc định (phút từ 0h, mặc định 480), ba công tắc dịp (mặc định tắt) và tập khóa nhắc đã lập. `AndroidReminderScheduler.rescheduleAll()` chạy dưới `Mutex`: đọc cài đặt, đọc toàn bộ sự kiện từ Room, lập kế hoạch, hủy tất cả khóa cũ qua `AlarmBackend.cancel`, lập các nhắc mới tương lai và lưu tập khóa mới. Nhờ hủy-theo-tập-khóa, sửa/xóa sự kiện, đổi giờ, tắt công tắc và lập lại nhiều lần không sinh bản trùng hay nhắc mồ côi. `AndroidAlarmBackend` dùng `setExactAndAllowWhileIdle` khi có quyền báo thức chính xác (Android 12+ kiểm tra `canScheduleExactAlarms`; bắt `SecurityException` để lùi về không chính xác) và `setAndAllowWhileIdle` khi chưa có quyền hoặc Android cũ, nên nhắc vẫn đến dù có thể trễ. `ReminderReceiver` đăng thông báo qua kênh `calendar_reminders` nếu có quyền, rồi lập lại lần kế tiếp; nếu thiếu quyền thì bỏ qua đăng nhưng không lỗi. `BootReceiver` nhận khởi động lại, đổi giờ/múi giờ và cập nhật gói để khôi phục từ Room. `MainActivity` lập lại lịch khi mở ứng dụng; `EventViewModel` và `SettingsViewModel` lập lại ngay sau khi lưu/xóa sự kiện hoặc đổi cài đặt. Quyền thông báo và báo thức chính xác chỉ được xin từ màn Cài đặt theo thao tác người dùng; không xin khi mở ứng dụng lần đầu.


## Giao diện và cấu hình — 0.6

`Theme.kt` định nghĩa `AppPalette` (8 bảng màu với màu chính sáng/tối), `AppThemeMode` (Sáng/Tối/Theo hệ thống) và `CalendarTheme(mode, palette, content)`. Scheme Material 3 được dựng từ màu chính của bảng màu, trộn nền/chuyển sắc bằng `compositeOver`, giữ màu chữ đủ tương phản; mọi thành phần giao diện dùng `MaterialTheme.colorScheme` nên đổi bảng màu/chế độ có hiệu lực ngay khi DataStore phát giá trị mới. Thẻ ngày dùng `primary`/`onPrimary` của theme thay cho màu ngọc cố định. `CalendarApp` bọc toàn bộ năm tab trong theme và trong `CompositionLocalProvider(LocalAppLanguage)`; chờ cài đặt tải xong mới dựng `NavHost` để `startDestination` lấy đúng tab mở đầu đã lưu.

`settings/AppSettings.kt` chứa `AppSettings`, các enum `LunarMonthStyle`, `WeekStart`, `CalendarTimezone`, `AppLanguage`, `StartTab` và `ZoneAwareClock`. `ZoneAwareClock` là Clock dùng chung của Application/Repository/Scheduler, có múi giờ thay đổi động; khi cài đặt múi giờ đổi, SettingsViewModel cập nhật clock rồi lập lại lịch nhắc, còn CalendarViewModel/EventViewModel thu cùng DataStore để tính lại ngày/giờ hiện tại và danh sách. `CalendarPage` nhận `weekStart` và `lunarMonthStyle`, tính offset cột đầu tuần, nhãn thứ, vị trí Chủ nhật và tên tháng âm; mặc định Thứ Hai và dạng số giữ nguyên hành vi cũ. `DataStoreAppSettings` lưu từng khóa chuỗi vào DataStore `settings` (`palette`, `theme_mode`, `lunar_month_style`, `week_start`, `timezone`, `language`, `start_tab`), đọc lại có giá trị mặc định an toàn nếu khóa thiếu/hỏng. `SettingsViewModel` kết hợp hai luồng DataStore `settings` và `reminders`; chỉ báo hoàn tất tải khi cả hai đã phát, để tránh hiển thị cấu hình mặc định chớp qua khi khôi phục. `uiText(vi, en)` và `LocalAppLanguage` cung cấp tiếng Anh cho điều hướng và màn Cài đặt; các nội dung lịch/thời tiết/sự kiện chuyên sâu vẫn tiếng Việt trong bản 0.6.


## Tuổi và ngũ hành — 0.7

Module Gradle thuần Kotlin `astrology-engine` (JVM 17, phụ thuộc `calendar-engine`, không Android Context) chứa `BirthInput` (Solar hoặc LunarYear), `BirthReading` và `AstrologyEngine`. `validateSolarBirth` giới hạn ngày sinh từ 01/01/1900 đến hôm nay và không vượt 2100; `validateLunarYear` giới hạn 1900 đến năm âm hiện tại. Với ngày sinh dương, năm âm sinh lấy bằng `VietnameseCalendar.solarToLunar(ngày)`, nên người sinh trước Tết thuộc năm âm trước; tuổi dương là `Period.between(ngày sinh, hôm nay).years`; tuổi âm là năm âm hiện tại trừ năm âm sinh cộng một. Với năm sinh âm, tuổi âm tính trực tiếp theo năm âm; tuổi dương là ước tính `năm dương hiện tại - năm sinh âm` và được đánh dấu `solarAgeIsEstimate`.

Can Chi dùng cùng công thức năm âm với `calendar-engine` (Giáp Tý ứng với năm 4 và lặp mỗi 60 năm); Thiên Can và Địa Chi tách riêng; con giáp dùng 12 tên Việt Nam (Mão = Mèo). Ngũ hành nạp âm lấy theo bảng 30 cặp/60 năm chuẩn (Hải Trung Kim … Đại Hải Thủy), chỉ số `floorMod(năm - 4, 60) / 2`. Tam hợp lấy hai chi còn lại trong bốn nhóm Thân–Tý–Thìn, Dần–Ngọ–Tuất, Hợi–Mão–Mùi, Tỵ–Dậu–Sửu; lục hợp lấy cặp đối trong sáu cặp Tý–Sửu, Dần–Hợi, Mão–Tuất, Thìn–Dậu, Tỵ–Thân, Ngọ–Mùi; tương xung lấy chi cách 6 vị trí. Các lựa chọn trường phái và giới hạn được ghi trong `docs/specifications/ASTROLOGY.md`; kết quả chỉ mang tính tham khảo văn hóa, không dự báo khoa học.

`DataStoreBirthProfile` lưu DataStore `birth` với khóa loại (`solar`/`lunar`), epochDay ngày dương và năm âm; khi lưu loại này sẽ xóa khóa của loại kia để tránh dữ liệu mâu thuẫn. `SettingsViewModel` thu ba luồng `reminders`, `settings`, `birth`; chỉ hoàn tất tải khi cả ba phát; tính `BirthReading` trong ViewModel theo ngày hiện tại từ `ZoneAwareClock` và tính lại khi đổi múi giờ. UI không truyền ngày sinh lên mạng; kết quả tính hoàn toàn cục bộ.


## Văn khấn — 0.8

`prayers/PrayerModels.kt` và `prayers/PrayerLibrary.kt` chứa tám bài khấn cổ truyền có cấu trúc: mỗi bài gồm id, tiêu đề, dịp (`PrayerOccasion`), mô tả, nguồn, lễ vật gợi ý, lời khai lễ, nội dung khấn và ghi chú. Nội dung biên soạn rút gọn từ mẫu văn khấn cổ truyền, không sao chép nguyên văn nguồn có bản quyền; nguồn và quy tắc ghi trong `docs/specifications/PRAYERS.md`. `PrayerEngine` thuần Kotlin, không gọi mạng: `matches` xác định dịp theo lịch âm (mùng 1/rằm, 23 tháng Chạp, ngày cuối năm âm lịch, mùng 1 Tết, rằm tháng Giêng, rằm tháng Bảy) và theo tiết khí Thanh minh; `search` lọc theo tiêu đề, dịp, mô tả, lời khấn, lễ vật với chuẩn hóa bỏ dấu tiếng Việt; `personalize` điền `{{lunarDate}}`, `{{solarDate}}`, `{{canChiYear}}`, `{{identity}}`, `{{hostName}}`, `{{address}}` thành các đoạn có cấu trúc và văn bản đầy đủ cho Sao chép/Chia sẻ, tự bỏ câu xưng danh khi thiếu tên hoặc địa chỉ và kẹp ngày trong 1900–2100.

`DataStorePrayerStore` lưu DataStore `prayer` hai khóa `host_name`, `address` (chuỗi, cắt khoảng trắng); không lưu nội dung bài khấn (đã đóng gói trong mã) và không gửi dữ liệu ra mạng. `PrayerViewModel` giữ trạng thái ngày chọn, từ khóa tìm kiếm, chi tiết bài đang mở, hộp thoại thông tin khấn và lưu hồ sơ; `CalendarViewModel` vẫn là nguồn ngày đang xem trên Hôm nay, truyền ngày đó khi mở màn Văn khấn. Màn Văn khấn là đích điều hướng riêng (`prayers`) trong `NavHost`, vào từ thẻ Văn khấn trên Hôm nay và quay lại Hôm nay; năm tab chính giữ nguyên. Sao chép dùng `ClipboardManager`, chia sẻ dùng `Intent.ACTION_SEND` văn bản thuần; không cần quyền hay bộ nhớ ngoài.


## Widget màn hình chính — 0.9

`widget/CalendarWidgetEngine.kt` thuần Kotlin dựng `WidgetSnapshot` từ ngày hôm nay, danh mục ngày lễ, sự kiện và kiểu tên tháng âm: dùng `DayDetails`, `EventEngine.upcomingEvents` và `CanChi` để có thứ/ngày dương, ngày âm kèm năm Can Chi, Can Chi ngày/tháng/năm, nhãn mùng 1/rằm/ngày lễ và tối đa ba sự kiện sắp tới; ngày ngoài 1900–2100 được kẹp vào biên. `sizeFor(minWidth, minHeight)` chọn `SMALL`/`MEDIUM`/`LARGE`; `texts(snapshot, size)` quyết định nội dung rút gọn hay đầy đủ, giới hạn 0/1/3 sự kiện và dòng rỗng trung thực. `CalendarWidgetProvider` (AppWidgetProvider) dùng `goAsync` + coroutine IO để đọc `AppSettings` từ DataStore `settings` (bảng màu, chế độ, múi giờ, kiểu tháng âm), danh mục ngày lễ từ Room (lỗi thì dùng `bundledHolidays`), sự kiện từ `EventRepository.all()` (lỗi thì rỗng), rồi dựng `RemoteViews` từ `res/layout/widget_calendar.xml`, tô màu theo `AppPalette`/`AppThemeMode` hiện tại và gắn `PendingIntent` mở `MainActivity` với `ACTION_OPEN_DAY` + epochDay. Widget không lưu dữ liệu riêng, không gọi mạng.

Cập nhật widget: khi thêm/đổi kích thước qua `onUpdate`/`onAppWidgetOptionsChanged`; khi sang ngày mới bằng báo thức `AlarmManager.setAndAllowWhileIdle` đặt sau nửa đêm theo múi giờ lịch (`scheduleMidnight`, hủy khi không còn widget), cùng các broadcast hệ thống `DATE_CHANGED`, `TIME_SET`, `TIMEZONE_CHANGED`, `BOOT_COMPLETED`, `MY_PACKAGE_REPLACED` đăng ký ở manifest; khi mở ứng dụng và sau khi lưu/xóa sự kiện hoặc đổi cài đặt giao diện/múi giờ qua `WidgetUpdater.refresh()` gửi broadcast nội bộ tới provider. `MainActivity` nhận `ACTION_OPEN_DAY` ở `onCreate`/`onNewIntent` và gọi `CalendarViewModel.openExternal(ngày)` để chọn đúng ngày widget đang hiển thị (nếu ViewModel chưa tải xong thì lưu lại và áp dụng sau khi khôi phục). Báo thức không chính xác nên có thể trễ trong Doze; đây là giới hạn chạy nền đã ghi trong tài liệu.
