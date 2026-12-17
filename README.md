# Denon M10E IR Remote (Android + GitHub Actions)

Giao diện mô phỏng remote dòng **Denon** (vỏ đen nhám, nút Power đỏ, bố cục tách rõ **Source / CD Playback / Volume / Tuning / Numpad**), tích hợp sẵn giao thức hồng ngoại **Denon/Sharp 15-bit (38kHz)** và phản hồi rung khi bấm.

## Cách xuất file APK bằng GitHub Actions
1. Giải nén file `DenonM10ERemote.zip`.
2. Tạo một repository mới trên GitHub và tải toàn bộ file/thư mục lên nhánh `main` (đảm bảo có `.github/workflows/build-apk.yml`).
3. Vào tab **Actions** → chọn **Build Android APK** → chờ 2–4 phút.
4. Tải Artifact **`DenonM10E-Remote-debug-apk`**, giải nén để lấy `app-debug.apk` và cài lên điện thoại.
