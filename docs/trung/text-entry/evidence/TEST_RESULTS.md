# Kiểm tra ngày 14/11/2026

Môi trường Linux, OpenJDK 21.0.13, Eclipse Java compiler 3.38.0 (target 21),
JavaFX 21.0.2 Linux và Monocle 21.0.2, software rendering.

```
TextEntryLogicTest: 33 checks PASS (fake saver; not CSV acceptance)
PASS: 85 checks
TextEntryUiTest: 19 checks PASS (fake storage, Linux JavaFX)
```

Biên dịch tất cả src/*.java thành công. Các cảnh báo unused import/deprecated của
mã có sẵn chưa được sửa trong PR chức năng này.

01-before-unit.png và 02-after-unit.png là ảnh thử nghiệm với saver giả lập.
03-production-pending-storage.png dùng pendingStorage (saver=null), khóa nút lưu.
Không ảnh nào chứng minh đã lưu CSV. Không chạy OCR ảnh thật trong lượt này.

Lần thử Monocle đầu gặp lỗi owner Stage chưa có Scene; test harness đã sửa bằng
cách tạo Scene cho owner. Harness kết thúc tiến trình sau khi hoàn tất các assert,
tránh teardown native của Monocle bị treo khi đóng chuỗi cửa sổ modal.
Lần chạy cuối kết thúc exit 0. Laptop Windows vẫn cần kiểm tra riêng.
