# Hướng dẫn tải, cài, nâng cấp và kiểm thử trên máy thật

Tài liệu này dành cho bản Android nội bộ của Lịch Gia Đình (`vn.lichgiadinh.calendar`). Không có máy chủ dự án và không tự động phát hành lên Google Play.

## 1. Tải bản dựng từ GitHub Actions

- **Android CI → verify / debug**: mỗi lần đẩy mã hoặc chạy tay **Android Build** đều tạo APK debug và báo cáo kiểm thử/lint. Vào run thành công → Artifacts → tải `LichGiaDinh-debug` (giải nén lấy `LichGiaDinh-debug.apk`) và `android-reports`. Summary ghi package, `versionCode`, `versionName`, kích thước byte và SHA-256.
- **Android CI → instrumented / instrumented**: chạy kiểm thử trên emulator Android API 33 và 34 qua `android-instrumented-tests.yml`; mỗi API có artifact riêng `LichGiaDinh-internal-tested-api33`/`api34` và `android-instrumented-reports-api33`/`api34` (XML/HTML kết quả, logcat, ảnh chụp màn hình nếu thiết bị/emulator cho phép).
- **Release Build** (`release.yml`): chạy tay từ tab Actions. Luôn kiểm tra hồi quy (biên dịch, kiểm thử đơn vị, lint), tạo và xác minh `LichGiaDinh-debug`, kèm `build-info.txt`, `changelog.txt`, `release-reports` và liên kết tải trong Summary. Khi chọn `build_release=true` **và** đã cấu hình đủ 4 GitHub Secrets, workflow ký `LichViet-release.apk`/`LichViet.aab` bằng khóa riêng từ Secrets, tạo `update.json` và đăng GitHub Release mới nhất để app tự cập nhật; thiếu bất kỳ secret nào thì chỉ tạo APK debug, không dùng khóa công khai và không đăng release. Workflow không tự đăng Google Play.

Secrets ký release (bắt buộc cho bản release; cấu hình trong Settings → Secrets and variables → Actions): `RELEASE_KEYSTORE_BASE64` (file `.jks`/`.p12`/`.keystore` mã hóa base64), `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`. Không lưu keystore hoặc mật khẩu trong repository nữa. Khóa ký cũ trong `signing/` (dùng cho v0.11.0) từng bị commit công khai nên được coi là đã lộ; xem [SIGNING_ROTATION](../release/SIGNING_ROTATION.md) để chọn cách giữ khả năng cập đè (chữ ký liên tục) hoặc cài mới. Bản release không bật minify/shrink nên không có file mapping obfuscation.

## 2. Cài lần đầu

1. Trên Android 8 trở lên, tải artifact, giải nén và chạm `LichGiaDinh-debug.apk` (hoặc `LichViet-release.apk` nếu có).
2. Nếu hệ thống hỏi, chỉ bật quyền cài từ nguồn này cho trình quản lý tệp trong lúc cài rồi tắt lại.
3. Mở Lịch Gia Đình khi đang tắt mạng để kiểm tra lần đầu ngoại tuyến. Ứng dụng không hỏi quyền thông báo/vị trí ngay khi mở.
4. Có thể cài qua máy tính bằng `adb install LichGiaDinh-debug.apk` nếu thích; không bắt buộc.

## 3. Nâng cấp và giữ dữ liệu

- Dữ liệu (ngày chọn, sự kiện, cài đặt, hồ sơ tuổi, thông tin khấn) nằm cục bộ trong Room và DataStore; `allowBackup=false`, không có sao lưu mây.
- Bản debug trên Actions được ký bằng debug keystore của runner; khóa này có thể khác giữa các lần chạy. Nếu cài đè bản mới lên bản cũ mà hệ thống báo chữ ký khác, hãy gỡ bản cũ (sẽ mất dữ liệu cục bộ) rồi cài lại — không xóa dữ liệu chỉ để ép cập nhật khi cùng chữ ký.
- Khi muốn nâng cấp đè giữ nguyên dữ liệu qua nhiều bản, cấu hình đủ 4 secrets ký release và dùng `LichViet-release.apk` cùng khóa ký. Khóa cũ của v0.11.0 đã bị lộ; bản ký bằng khóa mới chỉ cài đè được lên v0.11.0 nếu có chứng thư xoay khóa (APK Signature Scheme v3 lineage) hoặc phải gỡ bản cũ (mất dữ liệu cục bộ). Xem `docs/release/SIGNING_ROTATION.md`. Bản release và debug khác khóa nên không cài đè nhau được.
- Các migration Room hiện ở schema 4 (từ schema 1/2/3 lên 4) đã có kiểm thử Robolectric/đóng mở lại; nâng cấp từ bản rất cũ trên máy thật cần ghi nhận kết quả vào báo cáo.

## 4. Kiểm thử trên máy thật

Ghi lại phiên bản/build (đọc trong Cài đặt → Thông tin ứng dụng hoặc Summary của run), thiết bị, phiên bản Android, ảnh/video hoặc logcat (`adb logcat`) cho từng mục. Không kết luận “ổn định” nếu chưa có bằng chứng.

### Ngoại tuyến và năm tab

Bật chế độ máy bay, mở ứng dụng: duyệt Hôm nay, Lịch, Thời tiết, Sự kiện, Cài đặt; lịch tháng chuyển tháng; Thời tiết chưa có dữ liệu không hiển thị số liệu giả; thử tạo sự kiện, lưu tuổi, mở và sao chép văn khấn. Sau đó tắt máy bay, thử tìm địa điểm/làm mới thời tiết và kiểm tra quyền vị trí chỉ được hỏi khi bấm nút.

### Lịch và Hôm nay

Đổi ngày bằng vuốt và nút, qua Tết, tháng nhuận, ngày 29/30 âm; kiểm tra Can Chi, giờ hoàng đạo, tiết khí, đếm ngược dịp; xoay màn hình và phóng chữ lớn; để qua nửa đêm UTC+7; đổi múi giờ trong Cài đặt và kiểm tra ngày hiện tại.

### Sự kiện và nhắc lịch

Tạo sự kiện âm và dương, lặp ngày/tuần/tháng/năm, sửa, xóa có xác nhận, đóng mở lại ứng dụng. Đặt nhắc 1–2 phút tới, thử công tắc mùng 1/rằm/giao thừa; cấp quyền thông báo trên Android 13+ và báo thức chính xác Android 12+; khởi động lại thiết bị; đổi giờ/múi giờ hệ thống; kiểm tra tối ưu pin theo hãng; xác nhận thông báo đến và chạm mở ứng dụng.

### Tuổi và văn khấn

Trong Cài đặt → Tuổi của bạn, chọn ngày sinh dương bằng bộ chọn ngày và nhập năm sinh âm bằng bàn phím số; xoay màn hình, đóng mở lại; kiểm tra kết quả sát Tết. Trong Văn khấn, nhập tên chủ lễ/địa chỉ rồi lưu, thử để trống, tìm kiếm có/không dấu, sao chép (dán thử sang ứng dụng khác) và chia sẻ thật; kiểm tra không còn ký hiệu `{{…}}`.

### Widget màn hình chính

Thêm widget Lịch Gia Đình từ launcher; thử kích thước nhỏ/vừa/lớn và kéo đổi kích thước; đổi bảng màu và Sáng/Tối rồi xem widget cập nhật; chạm mở đúng ngày đang hiển thị khi ứng dụng chưa mở và khi đang mở; chờ qua nửa đêm hoặc đổi giờ hệ thống; thử sau khởi động lại và trong Doze/tiết kiệm pin; sửa/xóa sự kiện để kiểm tra widget làm mới; xóa widget để kiểm tra không lỗi.

### Giao diện, cài đặt và trạng thái

Đổi cả 8 bảng màu, Sáng/Tối/Theo hệ thống; đổi tên tháng âm, đầu tuần, múi giờ, English và tab mở đầu; mở Chính sách riêng tư và Giấy phép; kiểm tra chữ lớn 1,3–2 lần trên cả năm tab, màn Văn khấn và widget; khôi phục sau khi Android dừng tiến trình; kiểm tra hộp thoại quyền và vùng an toàn (tai thỏ, camera).

### Cập nhật ứng dụng

Cài `LichViet-release.apk` từ một GitHub Release (cùng khóa ký với các bản sau). Trong Cài đặt → Cập nhật ứng dụng bấm Kiểm tra cập nhật: khi đã mới nhất phải báo đúng; khi có bản mới phải hiện tên/build/ghi chú, tải về, kiểm tra SHA-256, kích thước, package, versionCode và chữ ký APK (không khớp chữ ký thì từ chối và báo lỗi), rồi mở trình cài đặt. Lần đầu Android hỏi cho phép cài từ nguồn này; cấp quyền rồi bấm Cài đặt lại. Xác nhận cài đặt đè giữ nguyên dữ liệu. Thử mất mạng (báo lỗi rõ), bản mới nhất và tệp bị lỗi. Bật Tự động cập nhật: mở lại ứng dụng phải tự kiểm tra; chờ báo thức 24 giờ hoặc khởi động lại thiết bị; khi có bản mới phải tự tải và hiện thông báo, chạm thông báo mở xác nhận cài đặt. Ghi lại phiên bản trước/sau, thông báo, quyền và ảnh/logcat.

### Nâng cấp

Cài đè bản mới cùng chữ ký lên bản cũ, kiểm tra dữ liệu cũ còn nguyên; nếu có bản cũ schema 1–3, thử nâng cấp và ghi lại migration. Ghi rõ trường hợp phải gỡ do khác chữ ký debug.

## 5. Giới hạn và bằng chứng

Các kiểm thử tự động hiện chạy JVM/Robolectric trên CI và một luồng instrumented trên emulator Android 34 (chế độ máy bay, năm tab, lịch, sự kiện, cài đặt/tuổi, văn khấn). Những hành vi phụ thuộc thiết bị thật (quyền hệ thống, báo thức chính xác, khởi động lại, Doze, launcher/widget, hộp chia sẻ, bàn phím, xoay màn hình) cần kiểm thử theo danh sách trên trước khi coi là ổn định. Báo cáo tiến độ ghi riêng phần đã xác minh và phần chưa kiểm thử.
