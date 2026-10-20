# Văn Đại — phản hồi review OCR (20/10/2026)

## Hợp đồng đã chỉnh theo PR #1
Dùng trực tiếp `ReceiptDraft` và `ReceiptItemDraft` bất biến của Minh Quyền: receiptId UUID, purchaseDate LocalDate, totalVnd Long nullable, quantity BigDecimal. Không sửa định nghĩa model chung. `ReceiptExtractor.extract(Path)` trả `ReceiptDraft`, giữ `extract(String)` để hỗ trợ lời gọi cũ. Mock cũng dùng model mới. Mỗi bản nháp có UUID, giao diện cần giữ lại UUID đó khi sửa/lưu thử. OCR không ghi CSV.

## Giá trị thiếu
Không đọc được tổng: `null` kèm warnings; đọc rõ `Tổng tiền 0đ`: `0L` hợp lệ, chưa được coi là hoàn toàn xác nhận. Ngày sai: `null` kèm warnings. Parser chấp nhận ngày dạng dd/MM/yyyy, yyyy-MM-dd, dd-MM-yy, số lượng xN hoặc x0.5. Không tự coi tiền RM thập phân `9.00` là tiền VND nguyên.

## Tesseract không deadlock
Một thread daemon tiêu thụ stdout/stderr đã gộp ngay khi chạy, đồng thời `waitFor(timeout)`, chặn đầu ra 2 MiB, timeout 20 giây, dừng process khi lỗi/interrupt. Các test Linux giả lập dữ liệu nhiều và timeout kiểm tra trả về đúng thay vì treo.

## Hướng dẫn nối UI của Trung (chưa ghép)
```java
ReceiptExtractor engine = new TesseractReceiptExtractor();
ReceiptUiPorts.Extractor uiExtractor =
        image -> ReceiptStorageAdapter.toEditor(engine.extract(image));
```
Trung dùng `uiExtractor` trong `ReceiptUiPorts.Bindings`. Task nền là trách nhiệm của UI; chỉ lưu sau sửa/xác nhận. Không thay thế model của Quyền bằng model cũ Đại.

## Cách chạy thử
```bash
javac -encoding UTF-8 -d build src/ReceiptDraft.java src/ReceiptItemDraft.java src/ReceiptExtractor.java src/KeywordClassifier.java src/MockReceiptExtractor.java src/ReceiptTextParser.java src/TesseractReceiptExtractor.java tests/ReceiptOcrWeek1Test.java tests/OcrContractCompileTest.java
java -cp build ReceiptOcrWeek1Test
java -cp build OcrContractCompileTest
```

## Giới hạn & việc còn lại
- Đã có kiểm thử lập trình và thử OCR trên ảnh chữ tiếng Việt tự tạo, **không tính là hóa đơn Việt Nam thật**.
- Báo cáo SROIE 5 hóa đơn Malaysia là dữ liệu tham khảo về OCR thô, không đánh giá chính xác tổng tiền VND.
- Còn thiếu 5 hóa đơn Việt Nam thật che dữ liệu cá nhân, nhãn chuẩn và báo cáo độ chính xác; chưa thể kết luận đã nghiệm thu tiêu chí này.
- Chưa nối trực tiếp luồng JavaFX chọn ảnh → bản nháp → sửa → xác nhận → CSV; Trung/Quyền review và tích hợp ở PR kế tiếp.
- Chi nhánh OCR phụ thuộc model PR #1; sau khi PR #1 được merge mới xem xét merge OCR. Không merge thẳng vào main khi model chung chưa ở main.

## Review bổ sung — số âm và ngoại tệ (20/10/2026)
- `Tổng tiền -10.000`, dấu âm Unicode `−`, hoặc `(10.000)`: không đổi thành +10.000; tổng giữ `null` và có cảnh báo.
- Món âm bị bỏ qua kèm cảnh báo, không cộng thành khoản chi dương.
- Dòng tiền có ký hiệu/viết tắt ngoại tệ như `Total RM 1,000`, `RM1,000`, `USD`, `$`: không được coi là VND; tổng giữ `null`, món ngoại tệ không tự thêm.
- Dòng có nhiều số tiền chưa rõ cách tính giữ `null`; hóa đơn VND dương và tổng 0 VND rõ ràng vẫn hỗ trợ.
- Đã bổ sung test hồi quy cụ thể trong `ReceiptOcrWeek1Test`. Parser không thực hiện quy đổi ngoại tệ; người dùng phải kiểm tra và nhập thủ công.
