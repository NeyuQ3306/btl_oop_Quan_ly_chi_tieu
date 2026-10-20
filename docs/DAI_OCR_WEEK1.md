# Văn Đại — OCR tuần 1

## Phạm vi
- Đã có interface `ReceiptExtractor`, model `ReceiptDraft` và `ReceiptItemDraft` trên nhánh `feat/dai-ocr`; nhánh này kế thừa, không đổi hợp đồng.
- `TesseractReceiptExtractor` chạy Tesseract CLI riêng biệt, trả bản nháp và cảnh báo; không sửa CSV, không gọi JavaFX.
- `ReceiptTextParser` thử tách ngày dd/MM/yyyy, tổng tiền VND, món đơn giản theo từng dòng, số lượng xN.
- `KeywordClassifier` hiện là bộ quy tắc nhỏ, chưa bảo đảm bao phủ mọi món.
- Không có ảnh hóa đơn thật/đã ẩn thông tin trong repo để đo độ chính xác. Không tuyên bố đã kiểm thử 5 hoặc 10–15 ảnh.

## Cài đặt Windows
1. Cài Tesseract OCR và thêm thư mục chứa `tesseract.exe` vào PATH (hoặc đặt `TESSERACT_CMD` trỏ đến executable).
2. Cài dữ liệu ngôn ngữ `vie.traineddata` và `eng.traineddata` trong thư mục `tessdata`.
3. Mở PowerShell mới, chạy `tesseract --version` và `tesseract --list-langs` để xác nhận `vie`, `eng`.
4. Thử OCR độc lập: `tesseract "duong-dan-anh.jpg" stdout -l vie+eng --psm 6`.
5. Nếu PATH chưa nhận, kiểm tra lại biến môi trường và mở cửa sổ terminal mới.

## Biên dịch và thử parser (không cần JavaFX)
Chạy tại thư mục gốc với JDK 21:

```powershell
javac -encoding UTF-8 -d build src/ReceiptDraft.java src/ReceiptItemDraft.java src/ReceiptExtractor.java src/KeywordClassifier.java src/ReceiptTextParser.java src/TesseractReceiptExtractor.java tests/ReceiptOcrWeek1Test.java
java -cp build ReceiptOcrWeek1Test
```

## Giới hạn và bàn giao
- Dữ liệu thiếu để trống (tổng = 0 theo model hiện tại), kèm warnings. Không tự lưu khoản chi.
- Parser chỉ là heuristic: chưa hỗ trợ bảng nhiều cột, giảm giá, giá đơn vị/tổng dòng, dấu thập phân, số lượng nằm ở cột riêng, ảnh mờ, dòng OCR lẫn.
- Cần xác nhận hợp đồng model và giá trị thiếu với Quyền/Trung trước khi tích hợp; OCR nên chạy trên luồng nền ở UI.
- Bước tiếp theo: thu thập 10–15 ảnh đã che dữ liệu cá nhân, ít nhất 5 ảnh thử độc lập; ghi text OCR, expected/actual, lỗi, số lần sửa tay; cải tiến parser theo kết quả.
