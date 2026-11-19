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

## Bổ sung sau khi ghép #27 (580878c), cùng ngày 14/11/2026

```
PASS TextExpenseBatchTest
PASS TextEntryReopenCheck: new JVM, 6 rows, 1456000 VND, no duplicate
TextEntryStorageIntegrationTest: 20 checks PASS (real CSV + separate JVM)
TextEntryRealUiTest: 21 checks PASS (real CSV, history TableView and PieChart)
```

Toàn bộ src/*.java biên dịch target21. Các bộ 85/33/19 checks cũ chạy lại PASS.
Test UI thật mở từ MainMenuWindow, sửa dòng xăng, chọn nghìn, nhấn lưu lặp,
kiểm tra file thật có 3 dòng/205.000. Mở và đóng lại màn hình lịch sử/biểu đồ,
đối chiếu 3 hàng và 3 lát biểu đồ đúng phân bổ. Bài test mở file ở JVM riêng
kiểm tra chống trùng bền vững và hai ngày khác nhau. Không sử dụng dữ liệu cá nhân.

Ảnh 04-real-before-unit / 05-real-saved / 06-real-history / 07-real-chart
chụp từ lượt UI thật. Đây vẫn là Linux headless, chưa phải laptop Windows.
