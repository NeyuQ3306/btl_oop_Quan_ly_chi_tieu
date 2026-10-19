# Minh chứng Windows — Phan Trọng Trung, 19/10/2026

## Windows máy Trung — đã chạy thành công ngày 19/10/2026

Bổ sung lúc 18:25 giờ Việt Nam, thay thế trạng thái “cần chạy lại bản sửa” ở phần lịch sử phía trên.
Commit thực tế được pull và kiểm thử: `19daf1fd7e2670d9b82e4a8198b582789ac220a0`.
Windows, Eclipse Adoptium JDK 21.0.12 và JavaFX SDK 21.0.12 Windows x64.
Trung chạy `tests/run-trung-windows-ui.cmd` trực tiếp trên máy của mình; ảnh PowerShell xác nhận:
- Biên dịch thành công (còn cảnh báo deprecated API).
- PASS 43 week-1 JavaFX UI checks.
- PASS restart: 10 rows, 307530.50 VND, read in a new JVM.
- PASS 26 week-1 regression checks.
- Runner kết thúc và trả về dấu nhắc PowerShell.

87 assertion logic/adapter/dữ liệu đã PASS trong lần chạy trước trên commit 086fce2. Tổng bằng chứng trên máy Trung là 156 assertion qua hai lần chạy và kiểm tra mở lại JVM; không khẳng định cả 156 được chạy cùng một lần hoặc cùng commit.
Ảnh gốc và bản chép các dòng kết quả: [ảnh gốc](windows-ui-pass.png).
Các file log gốc trong build trên máy Trung chưa được tải lên; bản chép từ ảnh được ghi rõ nguồn, không giả làm log thô.
Chưa thay thế review độc lập, chạy cùng phiên bản trên 3 máy, kiểm tra native FileChooser/DPI hoặc OCR thật.


## Ảnh gốc
![PowerShell chạy thành công](windows-ui-pass.png)

Ảnh do Trung cung cấp trong phiên hỗ trợ lúc khoảng 18:22 giờ Việt Nam.
Tên tệp gốc: image(20261019-112225).png.
SHA256 ảnh gốc: `c6ee6be90c3c57ae77cd1df3ad274378c1b68fec9f22cfcb416569cc736daf6d`.
Giữ nguyên ảnh, gồm cả lỗi lần chạy cũ ở phần đầu và lần chạy thành công sau khi pull 19daf1f ở phần cuối.

## Kết quả chép từ ảnh (không phải file log thô)
```text
Running UI checks. Do not interact with test windows.
PASS 43 week-1 JavaFX UI checks
PASS restart: 10 rows, 307530.50 VND, read in a new JVM
PASS 26 week-1 regression checks
```

Thư mục bằng chứng gốc trên máy Trung: `C:\Users\Admin\expense-tracker-trung-review\build\trung-windows-3828-7996`.
Người review có thể tái hiện với JDK21 và JavaFX SDK21 bằng `tests/run-trung-windows-ui.cmd`; đặt JAVA_HOME/JAVAFX_LIB trước. Runner dùng dữ liệu riêng trong build.
