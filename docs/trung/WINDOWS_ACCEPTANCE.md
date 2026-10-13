# Nghiệm thu Windows — CHƯA CHẠY
Phiếu này để ghi kết quả thực tế; không phải chứng nhận đã đạt.

## Chuẩn bị và lưu log
Dùng clone riêng trên nhánh feat/trung-week1-ui; JDK21 và JavaFX21 Windows cùng kiến trúc.
Mở PowerShell ở gốc repo, thay đường dẫn:
```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
$env:JAVAFX_LIB = 'C:\javafx-sdk-21\lib'
New-Item -ItemType Directory -Force build | Out-Null
Start-Transcript -Path build\trung-windows-verification.txt
git rev-parse HEAD
& "$env:JAVA_HOME\bin\java.exe" -version
try {
    .\tests\run-trung-tests.ps1
    .\tests\run-trung-week1-ui.ps1
} finally {
    Stop-Transcript
}
```
Kỳ vọng: 31 logic + 26 adapter + 30 dữ liệu + 41 UI; JVM mới đọc 10 dòng, 307530.50 VND.
Không thao tác chuột/phím khi UI test tự động chạy. Ảnh nằm trong build/trung-week1-run-.../screenshots.
Nếu chính sách máy chặn script, làm theo chính sách máy/trường; không cần sửa source để bỏ chặn.

## Nghiệm thu thủ công
Chạy `run-team.cmd` trong clone thử, dùng dữ liệu giả. Ghi kết quả vào bảng sau:

| Thao tác | Kỳ vọng | Kết quả thực tế |
|---|---|---|
| Menu và các cửa sổ, DPI 100%/125% | Đọc được nhãn, nút và ô nhập | Chưa chạy |
| Nhập tay có tiếng Việt/phẩy/nháy/xuống dòng | Lưu và đọc lại nguyên nội dung | Chưa chạy |
| Nhập số âm/NaN/tiền sai | Báo lỗi, không lưu | Chưa chạy |
| Sửa hóa đơn, thêm/xóa món, lệch tổng | Form cập nhật và chặn dữ liệu sai | Chưa chạy |
| Xác nhận hóa đơn hai lần | Không thêm khoản trùng | Chưa chạy |
| Lịch sử và biểu đồ, lọc ngày/danh mục | Tổng thống nhất, không cộng tổng bill lần nữa | Chưa chạy |
| Xuất TXT qua hộp thoại native | Mở được TXT UTF-8 đúng nội dung | Chưa chạy |
| Danh mục/mục tiêu tiết kiệm/cảnh báo | Thao tác đúng và giữ dữ liệu khi mở lại | Chưa chạy |
| Đóng rồi mở app bằng menu | Khoản chi còn, tổng không tăng | Chưa chạy |

Ghi Windows/version, JDK, JavaFX, commit, người chạy, ngày giờ, log và ảnh.
Chỉ đưa log/ảnh không chứa dữ liệu cá nhân vào docs/trung; không commit build, class hay dữ liệu chạy.
Review độc lập: chưa có. OCR thật: theo OCR_HANDOFF.md, không nằm trong kết quả 128 assertion.
