# Bản tích hợp hai cách nhập — 14/11/2026

## Mã nguồn
- Nhánh Trung sau sửa căn ô tiền: b15e44ceff409b3e8b271d8a5ac8e8450a5c239b.
- PR #28 đã merge vào nhánh Trung: efbff0dd7a8baa4f3a3ddb42cfcf80b3569fb077, chứa parser f2dc210.
- Ghép nguyên trạng các thay đổi của PR #21 tại ad6708444ef6170d91fc4045d05a6c332b4f6fa3 (bao gồm #20).
- So sánh cây với main 29b0289: không có file bị xóa hoặc thay đổi xung đột. Giữ căn giữa ô tiền.
- Chưa merge main. Bản này dành cho chạy nghiệm thu laptop và review.

## Kết quả chạy mới trên bản ghép
Linux, Java 21, JavaFX 21.0.2 headless/Monocle.
Tesseract với eng/vie tessdata_fast đã kiểm tra SHA256 theo script dự án.
Python 3.12, paddlepaddle 3.2.2, paddleocr 3.3.2, paddlex 3.3.13; model PP-OCRv5 mobile det và latin rec được setup và kiểm tra hash bởi worker.

### Nhập câu
- Parser: 85 checks; bộ lưu nhóm: PASS.
- Parser/store: 37 checks + 7 checks JVM mới.
- Logic UI: 33; adapter/CSV: 20 kèm JVM đọc lại.
- TextEntryRealUiTest: 21 checks PASS trên menu/giao diện thật, CSV thư mục tạm.
- Nhập 3 khoản, chọn đơn vị và sửa nội dung, lưu 205.000đ; TableView lịch sử và PieChart đúng.
- CSV đọc lại ở JVM mới và thử cùng ID không tạo khoản trùng.

### OCR
- 21 unit tests Python PASS; multi-candidate 15 và noisy-header 14 checks PASS.
- TrungWeek2OcrUiTest: 60 checks PASS (engine giả lập, parser/CSV thật; không phải đo độ đúng ảnh).
- DaiMultilineUiCheck chạy ảnh thật tests/fixtures/multiline-real/00000337.jpg.
- SHA256 ảnh: 7f6ef203d34d8e6e3831dc833ec8294dcdf23d76eec12e917b4c74371307a027.
- OCR tạo 4 dòng; số lượng 1/2/1/2, thành tiền 32.000/62.000/38.000/16.000, tổng 148.000đ.
- Giao diện sửa tên cửa hàng rồi xác nhận lưu. Không sửa số lượng, tiền hoặc thêm/xóa dòng.
- Đã mở màn hình lịch sử và thống kê; lưu 4 dòng/148.000đ.
- Tiến trình Java mới đọc lại CSV do UI tạo, xác nhận 4 dòng/148.000đ; dựng lại cùng ID/nội dung rồi lưu trả false và byte CSV không thay đổi.
- Tên món và danh mục OCR vẫn có chỗ cần người dùng sửa; không tuyên bố nhận đúng toàn bộ hóa đơn. Một ảnh qua không thay thế đánh giá 17 ảnh hoặc nghiệm thu Windows.
- CSV/ảnh OCR thô của lần thử giữ ở thư mục tạm/build, không đưa lên Git.

## Chạy trên laptop Trung
Đóng app, trong bản clone đúng nhánh:
```powershell
git switch feat/trung-text-entry-ui
git pull --ff-only origin feat/trung-text-entry-ui
.\run-team.cmd
```
JDK21 và JavaFX21 như cấu hình đã chạy. OCR nhiều món cần Tesseract eng/vie và OCR bổ sung theo tools/setup-ocr-local.ps1; dùng run-multiline-demo.cmd để kiểm tra cấu hình. Không reset CSV.

Kiểm tra 2 luồng trên đúng bản vừa kéo; ghi git rev-parse HEAD, cấu hình, số dòng/tổng trước và sau, ảnh lịch sử/biểu đồ sau mở lại. Thử ảnh ANAN 4 món/148.000đ hoặc ảnh MINISTOP đã đối chiếu, sửa tên/danh mục theo ảnh gốc.
Chưa xác nhận laptop, chưa ghép slide chính, chưa diễn tập. Review và chốt main sau bước nghiệm thu.
