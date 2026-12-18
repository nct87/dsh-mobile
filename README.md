# DSH Mobile

Ứng dụng Android gọn nhẹ để mở giao diện Web UI của [DeepSeek Harness](https://github.com/deepseek-ai/deepseek-harness) trong WebView toàn màn hình, với bố cục phù hợp điện thoại. Đây là ứng dụng cộng đồng không chính thức, không thuộc DeepSeek AI.

## Cài đặt

Tải APK ở mục **Releases** khi có bản phát hành, cài trên Android và mở ứng dụng. Cho phép cài ứng dụng từ nguồn tải xuống nếu Android yêu cầu.

## Kết nối DSH

1. Khởi chạy Web UI trên máy tính hoặc máy chủ theo [hướng dẫn DSH](https://github.com/deepseek-ai/deepseek-harness#run).
2. Đảm bảo điện thoại truy cập được máy chủ. Nếu DSH chạy trên máy tính trong cùng mạng Wi-Fi, nhập địa chỉ LAN của máy tính, ví dụ `http://192.168.1.10:3080` — không nhập `localhost`.
3. Nhập địa chỉ máy chủ trong ứng dụng và nhấn **Kết nối**. Địa chỉ được lưu trên điện thoại; mở **Máy chủ** để đổi địa chỉ.

Dùng HTTPS khi truy cập qua Internet. HTTP được bật để hỗ trợ máy chủ DSH trong mạng nội bộ; không chuyển tiếp cổng DSH ra Internet công cộng bằng HTTP.

## Phát triển

Cần JDK 17, Android SDK Platform 35 và Gradle 8.9:

```sh
gradle assembleDebug
```

APK đầu ra: `app/build/outputs/apk/debug/app-debug.apk`.

Trên GitHub, chạy workflow **Android APK** thủ công để tải APK từ Artifacts, hoặc đẩy tag phiên bản dạng `v*` để workflow tạo Release có APK đính kèm:

```sh
git tag v0.1.0
git push origin v0.1.0
```

## Logo và giấy phép

Logo DeepSeek Harness được lấy từ `apps/web/public/icon-512.png` trong kho mã nguồn DeepSeek Harness. DSH Mobile là mã nguồn mở theo MIT; DeepSeek Harness được cấp phép MIT riêng. Xem [`LICENSE`](LICENSE).
