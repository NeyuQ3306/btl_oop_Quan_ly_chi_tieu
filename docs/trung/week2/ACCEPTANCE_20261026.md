# Trung — kiểm thử laptop 2 ngày 26/10/2026

## Kết luận
Đã xác minh 12 file log trong ZIP do Trung cung cấp: 424 kiểm tra có số đếm đều PASS, kèm kiểm tra model contract và khởi động JVM mới. Đây là bằng chứng kiểm thử tự động trên source chung, chưa phải nghiệm thu toàn bộ tuần 2.

- Source được kiểm thử: `e38c8f2f6e2fef785ddc9b11c34f38404448b2f0`.
- Worktree máy người dùng: `C:\Users\Admin\expense-tracker-trung-week2-review26`.
- Lệnh đã chạy: `tests\run-quyen-week2.cmd`. Ảnh terminal người dùng cung cấp trước ZIP hiển thị `RUNNER_EXIT_CODE=0`; mã thoát không được lưu trong 12 log này.
- environment.txt của suite tuần 1 ghi working tree sạch; cả 4 environment.txt ghi cùng source SHA.
- Windows 10.0.26300.9711; Temurin JDK/javac 21.0.12; JavaFX 21.0.12+2.
- Thời điểm bắt đầu trong log: 26/10/2026 17:42:39,20 (giờ máy).
- ZIP nguồn: `Trung-week2-review26-20261026-180145.zip`.
- SHA-256 ZIP: `96b579adad233ee6b5e218f11a677d78ede66d84ec0f6199a2253faa11bf790d`.

## Kết quả và log gốc

| Bộ kiểm thử | Số kiểm tra PASS | Minh chứng |
| --- | ---: | --- |
| Tuần 1 và regression | 156 | [ui-log](evidence/20261026/logs/trung-windows-5064-26228/ui-log.txt) |
| OCR/model/UI/CSV contract và evidence-output | 137 | [contract-log](evidence/20261026/logs/quyen-contract-12455-19477/contract-log.txt) |
| UI OCR tuần 2, injected engine, parser và CSV thật | 28 | [ui-log](evidence/20261026/logs/trung-week2-2471-26509/ui-log.txt) |
| Tích hợp tuần 2, native OCR, UI tiếng Việt | 103 | [integration-log](evidence/20261026/logs/quyen-week2-30583-17050/integration-log.txt) |
| Tổng số kiểm tra có số đếm | **424** | Không cộng lại dòng tổng kết suite |

Mỗi thư mục log có environment.txt và compile-log.txt. Compile chỉ ghi cảnh báo deprecated API; không có lỗi compile được ghi. Kiểm tra JVM mới xác nhận 10 dòng / 307530.50 VND ở suite tuần 1 và 2 dòng / 70000 VND (Food 55000, Education 15000) ở suite tuần 2.

## Giới hạn và việc còn lại

- Native Tesseract PASS dùng ảnh tổng hợp. Không suy ra độ chính xác hóa đơn thực tế từ 424 kiểm tra này.
- Chưa có kết quả batch ReceiptVQA-12 mới trên laptop 2 trong ZIP này.
- Chưa có minh chứng thao tác thủ công trên source e38c8f2 cho hủy OCR, sửa/lưu hóa đơn, đóng/mở app và hiển thị ở Scale/Display resolution của máy.
- Cần kiểm tra lại thông báo lỗi lưu cũ sau khi sửa dữ liệu hợp lệ; chưa đánh dấu đã sửa.
- Quyền đối chiếu bằng chứng laptop 1 và laptop 2 cùng source trước khi chốt nghiệm thu chung.
- [Bằng chứng 25/10](ACCEPTANCE_20261025.md) là lịch sử trên source cũ, không thay thế kiểm tra thủ công source mới.
- Commit chứa tài liệu này chỉ bổ sung bằng chứng vào nhánh Trung; không có nghĩa code của nhánh Trung đã được đồng bộ với source được kiểm thử.

Chỉ đưa 12 log liên quan lên Git, giữ nội dung log gốc. Không đưa class files, CSV chạy thử hay toàn bộ ZIP vào repository. Không chạy lại các bộ test đã hoàn tất.
