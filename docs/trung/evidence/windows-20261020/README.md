# Windows máy Trung — đủ bộ PASS ngày 20/10/2026

Trung cung cấp ảnh PowerShell lúc khoảng 09:29 giờ Việt Nam.
Ảnh thể hiện git pull fast-forward đến commit `6238412cb7a6ff4eda788d4b97b7f5ea84ab2f09`, chạy `tests/run-trung-windows-ui.cmd`, tất cả bộ kiểm thử PASS và trả lại dấu nhắc.

![Ảnh gốc](windows-full-pass.png)

## Kết quả chép từ ảnh
```text
PASS 31 checks
PASS 26 week-1 integration checks
PASS: 30 checks; test data isolated in temporary folder.
PASS 43 week-1 JavaFX UI checks
PASS restart: 10 rows, 307530.50 VND, read in a new JVM
PASS 26 week-1 regression checks
PASS complete suite: 156 assertions and JVM restart.
```

Đủ 156 assertion trong một lần chạy, trên cùng commit ở máy Trung. Đây thay thế hạn chế trước đó chỉ có kết quả chia ở hai commit. Chưa chứng minh ba máy đã chạy cùng bản.
Ảnh gốc SHA256: `669a8a424ea7be13e2ceba15f5f336b00cca0a0c3e0d4282fe4a49685b0ed3ee`.
Thư mục log trên máy Trung: `build/trung-windows-17691-27995`. Chưa nhận environment.txt, compile-log.txt, ui-log.txt; nội dung trên là chép từ ảnh, không phải log thô.
Môi trường được đặt theo hướng dẫn: Windows/JDK21.0.12/JavaFX SDK21.0.12 x64; phiên bản trong environment.txt chưa được đối chiếu ở lần này.
Còn review độc lập, hai máy khác chạy cùng commit, FileChooser/DPI và phần OCR thật của Đại.
