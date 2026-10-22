# Đại — bổ sung hồ sơ tuần 1, 22/10/2026

## Kết quả xử lý

Đã khôi phục đủ 8 tệp log môi trường, biên dịch và kết quả từ ZIP Đại từng gửi. Hai bản Dai-Week1-Evidence.zip và Dai-Week1-Evidence(1).zip có cùng SHA-256 e9500a35aeb34cbacca98c7491a2dd2dbcd6dfce3adac55fa3de7abfc8306dfb, khớp hồ sơ tại commit 4b78d21.

Bảy tệp log được giữ nguyên từng byte. Riêng 03-dai-ocr-local/environment.txt thay đường dẫn cài Tesseract bằng <TESSDATA_DIR> theo CONTRIBUTING.md; không lược nội dung kết quả. SHA256.json ghi đường dẫn trong ZIP gốc, đường dẫn bàn giao, kích thước và mã kiểm tra. Chỉ đổi tên thư mục ngoài bằng tiền tố 01/02/03. Không kèm class, dữ liệu CSV thử nghiệm hay ảnh chụp UI; không lược dòng nào trong 8 log. SHA256.json ghi hash nguồn trước khi che; xem REDACTION.md cho phạm vi che dữ liệu.

| Thư mục | Tệp có đủ | Kết quả trong log |
| --- | --- | --- |
| 01-trung-windows-21660-25015 | environment.txt, compile-log.txt, ui-log.txt | 156 assertions PASS; JVM mới đọc 10 dòng, 307530.50 VND |
| 02-quyen-contract-1439-30957 | environment.txt, compile-log.txt, contract-log.txt | 38 OCR + 23 layout + 30 fixture + 20 category + 16 contract = 127; model contract PASS |
| 03-dai-ocr-local | environment.txt, test-results.txt | Môi trường Tesseract; demo 1 ảnh, ngày 2015-11-04, tổng null, 1 món, 2 cảnh báo |

Tổng hai bộ đầu: 283 assertions; bộ OCR ở thư mục 03 là lần chạy khác, không cộng lặp. Cả ba environment ghi SHA 6337fd7272bcc9ff202ec7e1a8c4f32cc39314f1. Windows, Temurin 21.0.12.1; JavaFX 21.0.2 trong log UI; Tesseract 5.5.3.20260724 có vie/eng trong log OCR. Hai compile-log chỉ có ghi chú deprecated API. Git status ghi ?? src/.cph/: không gọi toàn bộ working tree là sạch.

Đây là kiểm tra minh chứng cũ được cung cấp, không phải chạy mới trên laptop. Ba hash ui-log/contract-log/test-results khớp chính xác windows-environment-summary.md trên nhánh feat/dai-ocr-week1.

## Phần đối chiếu ảnh

Xem DOI_CHIEU_ANH_DEMO.md. Đã phục hồi kết quả OCR thô từ ảnh chụp màn hình ngày 21/10, nhưng chưa có ảnh hóa đơn gốc hoadon_moi.png để xác minh từng trường. Log Java không lưu merchant hoặc nội dung món duy nhất. Bảng đánh dấu rõ những ô chưa đánh giá; không tuyên bố hoàn thành mục này hay chốt tuần 1.

Cần bổ sung đúng hoadon_moi.png (demo 04/11/2015, 435000 VND, sáu món), và kết quả chi tiết ReceiptDraft nếu còn. Không cần chạy lại 283 kiểm tra. Khi có ảnh, có thể chạy riêng demo để thu chi tiết; phải ghi đây là lần chạy mới, không sửa log cũ.

## Cách bàn giao

Hồ sơ bổ sung trên nhánh feat/dai-ocr-week1, thuộc PR #4. Chỉ cập nhật tài liệu và log; không thay đổi src/test hay merge main. Quyền tiếp tục quy trình tích hợp PR #5 sau khi đủ bằng chứng.
