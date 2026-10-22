# Đại — hồ sơ hoàn tất đối chiếu tuần 1

Cập nhật cuối 22/10/2026: đã nhận Dai-demo-minhchung.zip qua Quyền, xem ảnh, đối chiếu hash và đầu ra Java chi tiết. [Bảng kết quả cuối](DOI_CHIEU_ANH_DEMO.md). Không còn thiếu ảnh/chi tiết demo. Bộ log mới 121 assertions ở 8d107dd là lần riêng; log 283 tại 6337fd7 giữ nguyên bên dưới. Ảnh gốc không đưa lên Git; log mới có ghi rõ phần che.

---

## Hồ sơ log lần nghiệm thu chung (giữ nguyên)



Đã khôi phục đủ 8 tệp log môi trường, biên dịch và kết quả từ ZIP Đại từng gửi. Hai bản Dai-Week1-Evidence.zip và Dai-Week1-Evidence(1).zip có cùng SHA-256 e9500a35aeb34cbacca98c7491a2dd2dbcd6dfce3adac55fa3de7abfc8306dfb, khớp hồ sơ tại commit 4b78d21.

Bảy tệp log được giữ nguyên từng byte. Riêng 03-dai-ocr-local/environment.txt thay đường dẫn cài Tesseract bằng <TESSDATA_DIR> theo CONTRIBUTING.md; không lược nội dung kết quả. SHA256.json ghi đường dẫn trong ZIP gốc, đường dẫn bàn giao, kích thước và mã kiểm tra. Chỉ đổi tên thư mục ngoài bằng tiền tố 01/02/03. Không kèm class, dữ liệu CSV thử nghiệm hay ảnh chụp UI; không lược dòng nào trong 8 log. SHA256.json ghi hash nguồn trước khi che; xem REDACTION.md cho phạm vi che dữ liệu.

| Thư mục | Tệp có đủ | Kết quả trong log |
| --- | --- | --- |
| 01-trung-windows-21660-25015 | environment.txt, compile-log.txt, ui-log.txt | 156 assertions PASS; JVM mới đọc 10 dòng, 307530.50 VND |
| 02-quyen-contract-1439-30957 | environment.txt, compile-log.txt, contract-log.txt | 38 OCR + 23 layout + 30 fixture + 20 category + 16 contract = 127; model contract PASS |
| 03-dai-ocr-local | environment.txt, test-results.txt | Môi trường Tesseract; demo 1 ảnh, ngày 2015-11-04, tổng null, 1 món, 2 cảnh báo |

Tổng hai bộ đầu: 283 assertions; bộ OCR ở thư mục 03 là lần chạy khác, không cộng lặp. Cả ba environment ghi SHA 6337fd7272bcc9ff202ec7e1a8c4f32cc39314f1. Windows, Temurin 21.0.12.1; JavaFX 21.0.2 trong log UI; Tesseract 5.5.3.20260724 có vie/eng trong log OCR. Hai compile-log chỉ có ghi chú deprecated API. Git status ghi ?? src/.cph/: không gọi toàn bộ working tree là sạch.

Đây là kiểm tra minh chứng cũ được cung cấp, không phải chạy mới trên laptop. Ba hash ui-log/contract-log/test-results khớp chính xác windows-environment-summary.md trên nhánh feat/dai-ocr-week1.

