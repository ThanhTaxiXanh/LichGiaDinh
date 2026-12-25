# Bản cài thử trên điện thoại

Hướng dẫn đầy đủ về tải, cài, nâng cấp giữ dữ liệu và danh sách kiểm thử trên máy thật: [DEVICE_TEST_GUIDE](../testing/DEVICE_TEST_GUIDE.md). Changelog: [CHANGELOG](CHANGELOG.md).

1. Đăng nhập GitHub và mở [Actions](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions). Chọn lần **Android CI** thành công của đúng commit hoặc **Android Build → Run workflow** trên nhánh có workflow. Với bản phát hành nội bộ, chạy **Release Build** (`release.yml`): luôn có APK debug và báo cáo; chọn `build_release=true` khi đã cấu hình đủ secrets ký release để có thêm `LichViet-release.apk` và `LichViet.aab`. Mục Summary ghi package, phiên bản, số build, kích thước theo byte, SHA-256 và liên kết tải.
2. Ở Artifacts tải `LichGiaDinh-debug` (hoặc `LichViet-release`) và giải nén. `android-reports`, `release-reports` hoặc `android-instrumented-reports` chứa kết quả kiểm thử, lint, logcat và ảnh khi có. Không cài bản từ nguồn khác.
3. Trên Android 8 trở lên, chạm `LichGiaDinh-debug.apk` (hoặc `LichViet-release.apk`). Nếu được hỏi, chỉ bật quyền cài từ nguồn này cho trình quản lý tệp trong lúc cài rồi tắt lại. Mở Lịch Gia Đình khi đang tắt mạng.

Phiên bản nguồn 0.10.0 (10). Mỗi lần đẩy mã, Android CI chạy thêm kiểm thử instrumented trên emulator Android 34 (`android-instrumented-tests.yml`) song song với build debug/lint/unit test. `release.yml` chạy tay luôn tạo APK debug; chỉ tạo `LichViet-release.apk` và `LichViet.aab` khi được yêu cầu và có đủ secrets ký release. Chữ ký debug của runner có thể khác giữa các lần chạy; không ghi đè được bản khác chữ ký. Không xóa dữ liệu để ép cập nhật. Không tự đăng Google Play; không tuyên bố ổn định trên máy thật khi chưa kiểm thử theo hướng dẫn. Bản 0.10.0 thêm kiểm thử instrumented và quy trình release; 0.9.0 đã thêm widget màn hình chính; Room vẫn schema 4.

## Bản 0.9.0 (9) đã xác minh trên CI

[Tải LichGiaDinh-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51772574161/artifacts/17844035848) (ZIP 11.312.580 byte, SHA-256 `90d4765c053dd2631378dd4c07f90bf61da0e053448498b8a6d6142056b83256`) và giải nén để lấy `LichGiaDinh-debug.apk` (11.813.257 byte, SHA-256 `a3d041cbaad98985d8ced4a87cc3d9ad9a794fce2ddde150de9614d27acbe585`). [Android CI #19](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51772574161) trên `6839eeb` đạt 128/128 kiểm thử (9 engine, 8 astrology-engine, 111 app gồm 14 ca mới cho widget), lint và xác minh APK. Bản này thêm widget màn hình chính hiển thị ngày dương, ngày âm, Can Chi, ngày lễ và sự kiện sắp tới theo kích thước; chưa kiểm thử thêm/đổi kích thước widget, chạm mở đúng ngày hay cập nhật sau nửa đêm trên launcher/thiết bị thật. [Báo cáo kiểm thử và lint](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51772574161/artifacts/17843117924) (ZIP 116.298 byte).

## Bản 0.8.0 (8) đã xác minh trên CI

[Tải LichGiaDinh-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51769265752/artifacts/17842531700) (ZIP 11.288.195 byte, SHA-256 `68a119e42006a86ccf1311e16b9bb7d966fe28f497e70647870bc038c456a374`) và giải nén để lấy `LichGiaDinh-debug.apk` (11.772.773 byte, SHA-256 `211ea5172eeaadd0c858b6e7fd09316a4dd8be94ccc602ac0dc3bfec93c8b0a2`). [Android CI #17](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51769265752) trên `b01f0a3` đạt 114/114 kiểm thử (9 engine, 8 astrology-engine, 97 app gồm 14 ca mới cho Văn khấn), lint và xác minh APK. Bản này thêm mục Văn khấn với 8 bài cổ truyền, tìm kiếm bỏ dấu, sao chép/chia sẻ, tự điền ngày âm và năm Can Chi, hồ sơ chủ lễ/địa chỉ lưu cục bộ; chưa kiểm thử bàn phím, chia sẻ thật hay xoay màn hình trên thiết bị. [Báo cáo kiểm thử và lint](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51769265752/artifacts/17841882900) (ZIP 108.472 byte).

## Bản 0.7.0 (7) đã xác minh trên CI

[Tải LichGiaDinh-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51765352838/artifacts/17840198163) (ZIP 11.207.488 byte, SHA-256 `c459932b7871b6134733cc617f1e319317aa6b4ad93c7158c031c768ac884c4c`) và giải nén để lấy `LichGiaDinh-debug.apk` (11.690.853 byte, SHA-256 `d2725635cf0359e5371b1e64e015c039c183c936f3c4003f7aa7fc62d414886a`). [Android CI #14](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51765352838) trên `62a388f` đạt 100/100 kiểm thử (9 engine, 8 astrology-engine, 83 app gồm 2 ca mới cho Tuổi của bạn), lint và xác minh APK. Bản này thêm mục Tuổi của bạn (ngày sinh dương/năm sinh âm, tuổi dương và tuổi mụ, Can Chi, con giáp, ngũ hành nạp âm, tam hợp, lục hợp, tương xung) lưu cục bộ, không gửi dữ liệu sinh qua mạng; chưa kiểm thử hộp thoại chọn ngày, bàn phím số hay lưu dữ liệu trên thiết bị thật. [Báo cáo kiểm thử và lint](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51765352838/artifacts/17840877397) (ZIP 101.154 byte).

## Bản 0.6.0 (6) đã xác minh trên CI

[Tải LichGiaDinh-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51763604385/artifacts/17839407540) và giải nén để lấy `LichGiaDinh-debug.apk` (11.658.026 byte, SHA-256 `74570b1ef89f4204fa402864c0c809143feb2bda0d521e14f5e936c9a1796c94`). [Android CI #13](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51763604385) trên `a3ffc54` đạt 90/90 kiểm thử (9 engine, 81 app gồm 18 ca Compose Robolectric), lint và xác minh APK. Bản này thêm 8 bảng màu, sáng/tối, cấu hình lịch/ngôn ngữ/tab mở đầu và thông tin ứng dụng; chưa kiểm thử khôi phục tiến trình, xoay màn hình hay đổi màu trên thiết bị thật. [Báo cáo kiểm thử và lint](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51763604385/artifacts/17838569717).

## Bản 0.5.0 (5) đã xác minh trên CI

[Tải LichGiaDinh-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51760995850/artifacts/17839096429) và giải nén để lấy `LichGiaDinh-debug.apk` (11.608.874 byte, SHA-256 `cbd787c38cfb5242e12932ee302126e9e96af9b260d911e67d707baedfbf86f7`). [Android CI #12](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51760995850) trên `e74218d` đạt 81/81 kiểm thử (9 engine, 72 app gồm 14 ca Compose Robolectric), lint và xác minh APK. Bản này thêm tab Cài đặt thông báo, nhắc sự kiện/mùng 1/rằm/giao thừa và migration Room 3→4; chưa kiểm thử quyền, báo thức, khởi động lại hay nâng cấp thật trên thiết bị. [Báo cáo kiểm thử và lint](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51760995850/artifacts/17839053007).

## Bản 0.4.0 (4) đã xác minh trên CI

[Tải LichGiaDinh-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51755428872/artifacts/17836588613) và giải nén để lấy `LichGiaDinh-debug.apk` (11.525.916 byte, SHA-256 `7aa3ce265d2483354ce46c29c316e256cca09751588207572630db9e423d0f23`). [Android CI #11](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51755428872) trên `759a9a9` đạt 61/61 kiểm thử (9 engine, 52 app gồm 11 ca Compose Robolectric), lint và xác minh APK. Bản này thêm sự kiện âm dương và migration Room 2→3; chưa kiểm thử cài đặt, nâng cấp hay nhập liệu thật trên thiết bị. [Báo cáo kiểm thử và lint](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51755428872/artifacts/17836354727).

## Bản 0.3.0 (3) đã xác minh trên CI

[Tải LichGiaDinh-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51751917142/artifacts/17835044447) và giải nén để lấy `LichGiaDinh-debug.apk` (11.394.786 byte). [Android CI #8](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51751917142) trên `528ed15` đạt 40/40 kiểm thử (9 engine, 31 app gồm 6 ca Compose Robolectric), lint và xác minh APK. Bản này dùng Open-Meteo miễn phí; chưa kiểm thử cài đặt, GPS hay mạng thật trên thiết bị. [Báo cáo kiểm thử và lint](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51751917142/artifacts/17834934969).

## Bản 0.2.0 (2) đã xác minh trên CI

[Tải LichGiaDinh-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51748240004/artifacts/17834166939) và giải nén để lấy `LichGiaDinh-debug.apk` (10.795.488 byte). [Android CI #4](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51748240004) trên `27efcdd` đạt 16/16 kiểm thử đơn vị, lint và xác minh APK. Chưa kiểm thử cài đặt trên thiết bị.

## Bản 0.1.0 đã xác minh (tên APK cũ)

[Android CI lần 2](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51740024493) thành công cho commit `9c5490d`: biên dịch, 8 kiểm thử, lint và kiểm tra chữ ký APK đều đạt. [Tải trực tiếp artifact LichViet-debug](https://github.com/ThanhTaxiXanh/LichGiaDinh/actions/runs/51740024493/artifacts/17830152895) (zip 10.280.017 byte, bên trong `LichViet-debug.apk` 10.762.720 byte). Đây là bản debug, chưa kiểm thử cài đặt trên thiết bị thật.
