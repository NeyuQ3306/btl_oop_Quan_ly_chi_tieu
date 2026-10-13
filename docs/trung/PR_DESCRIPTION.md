# feat(ui): bàn giao UI/thống kê tuần 1

## Mục tiêu / Issue
Hoàn thiện bàn giao UI/thống kê tuần 1 của Phan Trọng Trung: UI mẫu cần nối tầng lưu thật, có test tái hiện và minh chứng để nhóm review.

## File hoặc module thay đổi
- Màn xác nhận hóa đơn sửa từng món, kiểm tra thiếu/0/lệch tổng, snapshot/UUID khi retry; adapter nối ReceiptService.
- Nhập tay giữ Unicode/phẩy/nháy/xuống dòng; lịch sử/thống kê dùng chung bộ lọc và tổng.
- Test logic, tích hợp, JavaFX UI, đọc lại bằng JVM mới; runner PowerShell và Linux headless.
- TRUNG_README.md, docs/trung: báo cáo, demo, log mới 13/10, 9 ảnh 08/10, checklist Windows và bàn giao OCR.

## Phụ thuộc / thứ tự merge
Phụ thuộc PR #1 (feat/quyen-week1-data, 3886a1629f7276fc7ce0cfcef1672df147d174ea), hiện vẫn Draft.
Do base là main, diff hiện bao gồm cả commit dữ liệu của Quyền; các file đó không phải phần Trung viết lại.
Review và merge #1 trước; sau đó cập nhật nhánh này theo main, kiểm tra diff và chạy lại test. Không merge PR này trước khi hoàn thành các bước đó.

## Cách kiểm tra và kết quả
Ngày 13/10: đối chiếu source/tests/categories từng byte với GitHub 5b77c225; chạy Linux OpenJDK21.0.2 + JavaFX21.0.2 + Monocle.
- [x] Biên dịch src/*.java, loại legacy.
- [x] 31 logic + 26 adapter + 30 dữ liệu + 41 UI = 128 assertion PASS.
- [x] JVM mới đọc 10 dòng, tổng 307530.50 VND; không cộng trùng.
- [x] Dữ liệu thử giả và tách riêng; không đưa dữ liệu người dùng vào PR.
- [ ] Chạy/ nghiệm thu Windows và native FileChooser.
- [ ] Hợp đồng dữ liệu được các thành viên review.
Runner: tests/run-trung-headless.sh; Windows: tests/run-trung-tests.ps1 và tests/run-trung-week1-ui.ps1.
Log: docs/trung/verification-20261013.txt. Phạm vi: docs/trung/TEST_RESULTS.md.

## Ảnh giao diện
9 ảnh trong docs/trung/screenshots/ (lần 08/10); lần chạy 13/10 sinh lại 9 ảnh cục bộ.
Ảnh 09 có 9 dòng trước khi thêm món tặng 0 VND; kiểm tra cuối là 10 dòng, cùng tổng.
![Lịch sử sau lưu thật](https://github.com/NeyuQ3306/expense-tracker-oop/blob/feat/trung-week1-ui/docs/trung/screenshots/08-history-real.png?raw=true)
![Thống kê sau lưu thật](https://github.com/NeyuQ3306/expense-tracker-oop/blob/feat/trung-week1-ui/docs/trung/screenshots/09-report-real.png?raw=true)

## Hạn chế / việc còn lại
- Chưa có nhánh/module OCR của Đại trên repo tại lúc kiểm tra 13/10. Extractor chưa nối; UI nhập tay/lưu hoạt động. Điểm nối và checklist: docs/trung/OCR_HANDOFF.md.
- Chưa chạy Windows; phiếu ghi log và nghiệm thu: docs/trung/WINDOWS_ACCEPTANCE.md.
- Một số nhãn bộ lọc rút gọn trên ảnh headless; cần nghiệm thu bố cục/DPI máy thật.
- Chưa kiểm thử nhiều tiến trình cùng ghi CSV. Có cảnh báo deprecated API khi biên dịch.
- Chưa review độc lập hoặc merge. Đây là PR Draft bàn giao tuần 1, không phải tuyên bố OCR hoàn tất.

## Người review
Cần một thành viên khác review theo CONTRIBUTING; Quyền điều phối tầng dữ liệu/tích hợp, Đại đối chiếu điểm nối OCR. Chưa có xác nhận review.
