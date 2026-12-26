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


## Sự kiện âm dương — 0.4

Thêm tab Sự kiện với danh sách Sắp tới và Đã qua, xem chi tiết, thêm, sửa, xóa có xác nhận, ghi chú và chọn ngày dương hoặc âm. Sự kiện lưu Room gồm tên, ghi chú, loại lịch, ngày/tháng/năm gốc, cờ tháng nhuận và kiểu lặp; sự kiện âm giữ nguyên ngày âm gốc và cờ nhuận, mỗi lần tính lại ngày dương. Không lặp, hằng ngày, hằng tuần, hằng tháng, hằng năm. Ngày gốc phải tồn tại khi tạo: kiểm tra ngày dương theo độ dài tháng, ngày âm theo độ dài tháng âm và tháng nhuận có thật trong năm âm; phạm vi 1900–2100.

Quy tắc lặp và điều chỉnh được hiển thị trong biểu mẫu, chi tiết sự kiện và ghi chú trên lần xuất hiện:

- Dương lịch: hằng ngày cộng 1 ngày từ ngày gốc; hằng tuần cộng 7 ngày; hằng tháng lặp cùng ngày, nếu tháng thiếu ngày thì dùng ngày cuối tháng; hằng năm lặp cùng tháng/ngày, nếu ngày không tồn tại (29/02 năm không nhuận) thì dùng ngày cuối tháng.
- Âm lịch: không lặp theo đúng ngày gốc; hằng ngày/hằng tuần tính theo ngày dương của ngày âm gốc cộng 1/7 ngày; hằng tháng lặp theo từng tháng âm kể từ tháng gốc, nếu tháng chỉ có 29 ngày mà ngày gốc là 30 thì dùng ngày 29; hằng năm lặp theo năm âm, nếu tháng gốc là tháng nhuận mà năm đó không có tháng nhuận cùng số thì dùng tháng thường cùng số, và nếu tháng thiếu ngày thì dùng ngày cuối tháng.
- Sự kiện lặp lại luôn nằm ở Sắp tới với lần kế tiếp gần nhất; Đã qua chứa sự kiện không lặp đã qua ngày. Sự kiện cá nhân xuất hiện trên Hôm nay và Lịch: đánh dấu ngày trong lưới tháng, liệt kê tên trong chi tiết ngày và mục Sự kiện của bạn trên Hôm nay. Mọi thay đổi trong tab Sự kiện được phản ánh ngay sang Hôm nay và Lịch nhờ cùng nguồn Room.


## Nhắc lịch — 0.5

Mỗi sự kiện có lựa chọn nhắc: Không nhắc (mặc định), Đúng ngày, Trước 1 ngày, Trước 2 ngày, Trước 3 ngày hoặc Tùy chỉnh từ 1 đến 30 ngày trước. Giờ nhắc lấy theo giờ mặc định trong Cài đặt (mặc định 08:00, múi giờ Việt Nam UTC+7); người dùng đổi giờ trong Cài đặt bằng hộp thoại giờ/phút có kiểm tra 0–23 và 0–59. Thông báo sự kiện dùng ngày xuất hiện kế tiếp: nếu lần xuất hiện gần nhất đã qua giờ nhắc, sự kiện lặp sẽ được lập cho lần kế tiếp; sự kiện không lặp đã qua giờ nhắc thì không còn nhắc. Cài đặt có ba công tắc riêng cho Nhắc mùng 1, Nhắc ngày rằm, Nhắc giao thừa, mặc định tắt. Mùng 1 và rằm nhắc vào ngày âm tương ứng hằng tháng (kể cả tháng nhuận); giao thừa nhắc vào ngày cuối cùng của năm âm lịch, tại giờ nhắc đã chọn.

Thông báo cục bộ dùng AlarmManager và BroadcastReceiver, không cần máy chủ. Ứng dụng chỉ lập lần nhắc kế tiếp cho mỗi sự kiện/dịp; khi một nhắc chạy, bộ nhận lập lại lần kế tiếp. Mỗi khóa nhắc có mã yêu cầu PendingIntent ổn định; trước khi lập lại, bộ lập lịch hủy các khóa cũ đã lưu, nên sửa/xóa sự kiện, đổi giờ hoặc tắt công tắc không để lại nhắc cũ hoặc nhắc trùng. Thiết bị khởi động lại, đổi giờ/múi giờ hoặc cập nhật ứng dụng sẽ đọc lại sự kiện từ Room và cài đặt từ DataStore để khôi phục lịch nhắc. Mở ứng dụng cũng lập lại lịch.

Quyền thông báo được giải thích và xin trong Cài đặt khi người dùng bấm Cho phép thông báo, không xin ngay khi mở ứng dụng lần đầu. Khi chưa cấp quyền, bộ nhận không đăng thông báo nhưng không gây lỗi. Từ Android 12, báo thức chính xác cần quyền đặc biệt; Cài đặt hiển thị trạng thái và nút mở màn hình cấp quyền, đồng thời giải thích rằng nếu chưa cấp, nhắc vẫn hoạt động bằng báo thức không chính xác và có thể đến trễ vài phút do tối ưu pin. Thông báo dùng kênh Nhắc lịch, mở ứng dụng khi chạm và không đồng bộ ra máy chủ.


## Tùy chỉnh giao diện và lịch — 0.6

Cài đặt gồm đủ năm nhóm: giao diện, cấu hình lịch, múi giờ, ngôn ngữ và thông tin ứng dụng (nhóm Thông báo đã có từ 0.5). Tám bảng màu chủ đạo: Đỏ son, Hổ phách, Hồng sen, Tím Huế, Xanh lam, Xanh ngọc (mặc định), Xanh trúc, Nâu trầm. Chế độ hiển thị Sáng, Tối hoặc Theo hệ thống. Màu được áp dụng đồng bộ qua MaterialTheme cho thanh điều hướng, nút, ngày đang chọn, thẻ, biểu tượng, hộp thoại và các lựa chọn; thẻ ngày dùng màu chính và màu chữ tương ứng thay cho màu ngọc cố định. Chưa có widget nên phạm vi widget chưa áp dụng ở bản này.

Tên tháng âm có hai kiểu: số (tháng 1–12) hoặc tên truyền thống (Giêng, Hai, Ba, Tư, Năm, Sáu, Bảy, Tám, Chín, Mười, Mười một, Chạp). Thứ bắt đầu tuần chọn Thứ Hai (mặc định) hoặc Chủ nhật; lưới tháng đổi thứ tự cột, vị trí ngày mùng 1 và tô Chủ nhật tương ứng. Múi giờ tính lịch mặc định `Asia/Ho_Chi_Minh (UTC+7)`, có thể chọn Theo thiết bị; lựa chọn này điều khiển ngày hiện tại, giờ hiện tại của lịch, ngày sự kiện hôm nay và giờ lập nhắc. Ngôn ngữ chọn Tiếng Việt (mặc định) hoặc English; Tiếng Việt là ngôn ngữ chính, English hiện áp dụng cho điều hướng năm tab và toàn bộ màn Cài đặt, ghi rõ giới hạn này trong ứng dụng. Tab mở đầu chọn Hôm nay, Lịch, Thời tiết hoặc Sự kiện.

Mọi cài đặt lưu trong DataStore `settings` và được đọc lại khi mở ứng dụng, khôi phục sau khi tiến trình bị dừng. Thông tin ứng dụng hiển thị tên, phiên bản lấy từ package, nhà phát triển ThanhTaxiXanh, chính sách riêng tư và danh sách giấy phép thư viện trong hộp thoại cuộn được. Chính sách nêu rõ dữ liệu lưu cục bộ, không tài khoản/quảng cáo/SDK theo dõi, tọa độ chỉ gửi Open-Meteo khi người dùng tìm/định vị/làm mới thời tiết và không có máy chủ dự án hay sao lưu đám mây tự động.


## Tuổi của bạn — 0.7

Trong Cài đặt có mục Tuổi của bạn: chọn Ngày sinh dương bằng bộ chọn ngày hoặc Năm sinh âm bằng ô số bốn chữ số, lưu cục bộ vào DataStore `birth` và tự khôi phục khi mở lại ứng dụng. Không gửi ngày sinh hay năm sinh lên mạng. Kết quả hiển thị tuổi dương, tuổi âm (tuổi mụ), Can Chi năm sinh, con giáp, ngũ hành nạp âm (tên đầy đủ và hành), tam hợp, lục hợp và tương xung; với ngày sinh dương còn hiển thị ngày âm lịch sinh theo kiểu tên tháng đang chọn.

Quy tắc được ghi trong ứng dụng và `docs/specifications/ASTROLOGY.md`: năm sinh âm lấy theo lịch Việt Nam UTC+7 (người sinh trước Tết thuộc năm âm trước, sau Tết thuộc năm mới); con giáp dùng tên Việt Nam (Mão là Mèo); Can Chi theo chu kỳ 60 năm; ngũ hành nạp âm theo bảng 60 năm chuẩn; tam hợp theo bốn nhóm Thân–Tý–Thìn, Dần–Ngọ–Tuất, Hợi–Mão–Mùi, Tỵ–Dậu–Sửu; lục hợp theo sáu cặp Tý–Sửu, Dần–Hợi, Mão–Tuất, Thìn–Dậu, Tỵ–Thân, Ngọ–Mùi; tương xung theo chi đối diện. Tuổi dương tính số năm tròn theo ngày sinh dương; tuổi âm tính theo năm âm hiện tại trừ năm sinh âm cộng một và tăng từ Tết. Khi chỉ nhập năm sinh âm, tuổi dương là ước tính theo năm dương hiện tại trừ năm sinh âm. Phạm vi 1900–2100; chỉ để tham khảo văn hóa, không phải dự báo khoa học.


## Văn khấn — 0.8

Từ thẻ Văn khấn trên Hôm nay hoặc nút Mở văn khấn, màn Văn khấn cung cấp tám bài khấn cổ truyền có nguồn sử dụng hợp lệ (gia tiên mùng 1 và rằm, ngày giỗ, Ông Công Ông Táo, giao thừa ngoài trời, mùng 1 Tết, Rằm tháng Giêng, Rằm tháng Bảy, tiết Thanh minh). Nội dung lưu có cấu trúc gồm lời khai lễ, người khấn, nội dung khấn, lễ vật gợi ý, ghi chú và nguồn; hoạt động hoàn toàn ngoại tuyến, không gửi dữ liệu ra mạng.

Người dùng chọn ngày khấn bằng nút ngày trước/ngày sau hoặc về hôm nay; ứng dụng tự điền ngày âm, ngày dương và năm Can Chi theo lịch Việt Nam UTC+7, đồng thời đánh dấu các bài có dịp phù hợp với ngày đang chọn (mùng 1/rằm, mùng 1 Tết, rằm tháng Giêng, rằm tháng Bảy, 23 tháng Chạp, giao thừa, tiết Thanh minh). Ngày giỗ không có quy tắc cố định. Tìm kiếm lọc theo tiêu đề, dịp, mô tả, lời khấn và lễ vật, không phân biệt dấu tiếng Việt. Màn chi tiết hiển thị bài đã điền và có nút Sao chép, Chia sẻ văn bản; thông tin khấn gồm tên chủ lễ và địa chỉ được nhập trong hộp thoại Thông tin khấn, lưu cục bộ DataStore `prayer`. Khi thiếu một hoặc cả hai trường, câu xưng danh được lược bỏ gọn gàng, không để lại ký hiệu mẫu; bài khấn vẫn đọc được. Nguồn tài liệu và giới hạn được ghi trong ứng dụng và `docs/specifications/PRAYERS.md`.


## Widget màn hình chính — 0.9

Ứng dụng cung cấp widget Android trên màn hình chính (Lịch Gia Đình), có thể thêm, kéo đổi kích thước ngang/dọc và ghim nhiều bản. Widget hiển thị ngày hôm nay theo múi giờ đã chọn trong Cài đặt: thứ và ngày dương, ngày âm kèm năm Can Chi, Can Chi ngày/tháng/năm, dịp trong ngày (mùng 1, rằm, ngày lễ) và danh sách sự kiện sắp tới. Nội dung thay đổi theo kích thước: bản nhỏ hiển thị gọn thứ, ngày dương, ngày âm rút gọn và Can Chi ngày; bản vừa hiển thị đầy đủ Can Chi, dịp và một sự kiện sắp tới; bản lớn hiển thị tối đa ba sự kiện sắp tới, và ghi rõ Chưa có sự kiện sắp tới khi danh sách rỗng. Màu chữ và nền widget dùng chung bảng màu, chế độ Sáng/Tối/Theo hệ thống đã chọn trong ứng dụng.

Chạm widget mở ứng dụng và chọn đúng ngày widget đang hiển thị. Widget tự cập nhật khi thêm/đổi kích thước, khi sang ngày mới (báo thức đặt sau nửa đêm theo múi giờ lịch và các sự kiện hệ thống đổi ngày/giờ/múi giờ), khi khởi động lại thiết bị hoặc cập nhật ứng dụng, khi mở ứng dụng và khi sửa/xóa sự kiện hay đổi cài đặt giao diện/múi giờ. Widget đọc chung Room sự kiện và DataStore cài đặt, không tự lưu bản sao dữ liệu và không gọi mạng; danh mục ngày lễ lỗi thì dùng danh mục đóng gói. Báo thức cập nhật dùng báo thức không chính xác nên hệ điều hành có thể trì hoãn trong chế độ tiết kiệm pin/Doze; mở ứng dụng hoặc thay đổi giờ hệ thống sẽ cập nhật lại.


## Tải, cài và phát hành nội bộ — 0.10

Mỗi lần đẩy mã, Android CI chạy song song quy trình xây dựng/kiểm thử đơn vị/lint/APK debug (`android-build.yml`) và quy trình kiểm thử instrumented trên emulator Android 34 (`android-instrumented-tests.yml`). Quy trình instrumented cài APK debug và APK kiểm thử, bật chế độ máy bay, mở ứng dụng và đi qua năm tab, chuyển tháng lịch, tạo/xóa sự kiện, lưu năm sinh âm trong Cài đặt, mở chính sách riêng tư, mở/tìm/sao chép văn khấn; lưu kết quả XML/HTML, logcat và ảnh chụp màn hình khi có thể, đồng thời cung cấp artifact APK đã kiểm thử trên emulator.

`release.yml` chạy tay từ tab Actions: luôn kiểm tra hồi quy (biên dịch, kiểm thử đơn vị ba module, Android Lint), tạo và xác minh `LichGiaDinh-debug.apk` kèm phiên bản/số build, kích thước byte, SHA-256, changelog, báo cáo và liên kết tải; chỉ tạo `LichViet-release.apk` và `LichViet.aab` đã ký khi người dùng chọn `build_release=true` và đã cấu hình đủ bốn secrets ký release; nếu thiếu điều kiện thì chỉ có APK debug. Workflow không tự đăng Google Play và không tuyên bố ổn định trên thiết bị thật khi chưa có bằng chứng. Hướng dẫn tải, cài, nâng cấp giữ dữ liệu và danh sách kiểm thử trên máy thật nằm trong `docs/testing/DEVICE_TEST_GUIDE.md`.


## Cập nhật ứng dụng — 0.11

Trong Cài đặt có thẻ Cập nhật ứng dụng hiển thị phiên bản hiện tại (tên và số build), công tắc Tự động cập nhật (mặc định tắt, lưu DataStore `settings` khóa `auto_update`) và nút Kiểm tra cập nhật. Khi kiểm tra, ứng dụng đọc bản phát hành mới nhất từ GitHub Releases của dự án, tải tệp `update.json` và so sánh `versionCode`; nếu bản phát hành có số build lớn hơn thì hiển thị tên bản, số build, ghi chú và nút Tải và cập nhật; nếu không thì báo đang dùng bản mới nhất. Ứng dụng không gửi dữ liệu cá nhân khi kiểm tra cập nhật.

Bản cập nhật `LichViet-release.apk` được tải về thư mục riêng của ứng dụng, bắt buộc khớp kích thước và SHA-256 trong `update.json`, đúng package và `versionCode`, và chữ ký APK phải khớp chữ ký ứng dụng đang cài (hoặc có trong lịch sử xoay khóa) trước khi lưu; sau đó ứng dụng mở trình cài đặt hệ thống để người dùng xác nhận. Android 8 trở lên cần quyền cài đặt từ nguồn này (`REQUEST_INSTALL_PACKAGES`); nếu chưa có, ứng dụng mở màn hình cấp quyền và hướng dẫn bấm Cài đặt lại. Nút Tải và cập nhật tự mở trình cài đặt sau khi tải xong; nút Cài đặt bản cập nhật dùng lại tệp đã tải và kiểm tra. Mọi lỗi mạng, thiếu tệp, sai SHA-256 hoặc sai chữ ký đều hiển thị thông báo, không cài tệp hỏng.

Chế độ Tự động cập nhật khi bật sẽ kiểm tra khi mở ứng dụng (tối đa một lần mỗi ngày trong phiên) và qua báo thức nền mỗi 24 giờ (không chính xác, khôi phục sau khởi động lại). Nếu có bản mới, ứng dụng tự tải, kiểm tra SHA-256 và gửi thông báo để người dùng chạm xác nhận cài đặt (Android không cho phép cài im lặng nếu ứng dụng không phải Device Owner). Thiếu quyền thông báo thì bản tải vẫn được giữ và hiển thị trong thẻ Cập nhật ứng dụng. Khóa ký release được cung cấp qua 4 GitHub Actions Secrets (`RELEASE_KEYSTORE_BASE64`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`); không lưu khóa/mật khẩu trong repository và không fallback khóa công khai. Khóa cũ của bản 0.11.0 đã bị lộ, xem `docs/release/SIGNING_ROTATION.md`; bản debug khác khóa nên cần gỡ trước khi cài bản release lần đầu.
