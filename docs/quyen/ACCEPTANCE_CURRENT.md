# Bản nghiệm thu tuần 1 sau cập nhật OCR

Cập nhật tối 20/10/2026. Nhánh: feat/quyen-week1-integration, PR #5. Lấy SHA đầy đủ tại mục “SHA nghiệm thu hiện tại” trong PR #5; không dùng bản cũ 722903e để tuyên bố đã thử OCR mới.

## Nguồn tích hợp
- Nền đã thử: 722903e87c7de8dee5cf4e1923cc80cf5e36034c.
- OCR mới: 1174cc145294f2b3911a69282af80e13512a763b, từ PR #4.
- Giữ source UI và model/lưu CSV hiện có; không nối OCR vào nút chọn ảnh GUI trong lần cập nhật này.
- Giữ lịch sử hai nhánh bằng merge commit; không force-push, không merge vào main.

## Kiểm chứng độc lập
Linux, Zulu OpenJDK21.0.6, JavaFX21.0.2, Monocle21.0.2:
- 31 logic + 26 adapter + 30 dữ liệu + 43 UI + 26 hồi quy = 156 assertion PASS.
- 42 OCR + 23 layout + 30 parser từ fixture ảnh người dùng + 20 danh mục = 115 assertion PASS.
- 16 kiểm tra hợp đồng parser → adapter UI → CSV PASS.
- OcrContractCompileTest PASS.
- JVM mới đọc đúng 10 dòng / 307530.50 VND.
Tổng 287 assertion trên Linux. Manifest và log: source-sha256-20261020-ocr-refresh.txt, verification-20261020-ocr-refresh.txt.

30 kiểm tra fixture là kiểm tra parser trên text OCR đã có, không phải 30 ảnh mới hoặc lần chạy Tesseract độc lập mới. Không sử dụng log CI như bằng chứng laptop của Đại.

## Chạy trên Windows
Mỗi thành viên lấy đúng SHA nghiệm thu hiện tại đã công bố trong PR #5. Đặt JAVA_HOME và JAVAFX_LIB theo máy rồi chạy từ thư mục gốc:

```powershell
git rev-parse HEAD
.\tests\run-quyen-week1.cmd
```

Kỳ vọng: 156 kiểm tra UI/dữ liệu; 38 OCR, 23 layout, 30 fixture, 20 danh mục; 16 hợp đồng; kiểm tra model; JVM restart. Tổng 283 assertion vì bỏ 4 ca shell chỉ chạy trên Linux. Không dùng runner cũ chỉ có 210 assertion để nghiệm thu OCR mới.

Runner Windows đã bổ sung 3 lớp test mới và fixture trong bản ghép. Chưa chạy runner cập nhật trên Windows tại thời điểm bàn giao; cần xác nhận kết quả thực tế. Không tương tác với các cửa sổ test. Giữ cả thư mục build/trung-windows-* và build/quyen-contract-*; gửi environment.txt, compile-log.txt, ui-log.txt, contract-log.txt cùng SHA. Test mẫu không yêu cầu OCR ảnh thật/Tesseract cài trên máy; phần demo ảnh riêng của Đại cần Tesseract vie+eng.

Sau test, chạy run-team.cmd và kiểm tra nhanh nhập tay/lưu/mở lại, hóa đơn 3 món/2 danh mục, chặn lệch tổng, không cộng trùng. Các kết quả thủ công/Windows cũ của Quyền tại 722903e chỉ thuộc bản cũ.

## Phân công còn lại
- Trung và Đại review hợp đồng #1 và bản tích hợp #5; gửi kết luận chính thức. Review COMMENT không đồng nghĩa APPROVE.
- Quyền, Trung, Đại chạy cùng SHA nghiệm thu mới; không tự đánh dấu đạt hộ người khác.
- Đại kiểm tra bằng mắt 15 ảnh che, cập nhật manifest và demo OCR độc lập trên laptop cá nhân; giữ giới hạn dữ liệu Malaysia và VND rõ ràng.
- Với VAT/phí/giảm giá: parser giữ thành tiền món và tổng thanh toán, cảnh báo chênh lệch; dịch vụ lưu vẫn chặn khi tổng món không bằng tổng thanh toán. Chưa tự phân bổ hay tạo thêm dòng VAT; quyết định thuật toán phân bổ thuộc bước hoàn thiện tuần 2.
- Chỉ chốt v0.1 sau đủ điều kiện ROADMAP và review; chưa merge main.

## Minh chứng lịch sử
Windows máy Quyền ngày 20/10 tại 722903e: 210 assertion, model, JVM restart và checklist thủ công được Quyền xác nhận. Bộ log đó vẫn có giá trị lịch sử, chưa phải kết quả bản OCR mới.
