# PR #2 — bàn giao tuần 1

## Mục tiêu
Bàn giao UI/thống kê tuần 1 của Phan Trọng Trung, cập nhật rà soát ngày 18/10/2026.

## Chức năng và sửa lỗi
- UI sửa hóa đơn mẫu, nhập tay/lưu thật, cảnh báo thiếu/lệch tổng, giữ UUID khi retry; lịch sử/thống kê.
- Sửa cảnh báo hiển thị $ và nhãn Monthly sai: dùng VND và ghi rõ tổng toàn bộ lịch sử. Chưa triển khai ngân sách tháng tuần 3.
- Sửa thanh cảnh báo vượt ngưỡng không hiện đỏ; tổng và so ngưỡng ở UI dùng BigDecimal, tránh sai số 0.1 + 0.2.
- Quản lý danh mục chọn cả dòng để xóa, ghi bằng AtomicFiles và báo lỗi; giao dịch cũ giữ nguyên.
- Làm rộng bộ lọc; bổ sung test hồi quy, runner, log và 11 ảnh mới.

## Kiểm chứng ngày 18/10
Base 68f49ba + các sửa đổi trong PR; manifest SHA256 nằm tại docs/trung/source-sha256-20261018.txt.
Linux, JDK21.0.2, JavaFX21.0.2 + Monocle:
- [x] Build src/*.java (không legacy).
- [x] 31 logic + 26 adapter + 30 dữ liệu + 41 UI + 26 hồi quy = 154 assertion PASS.
- [x] JVM mới đọc 10 dòng / 307530.50 VND, không cộng trùng.
- [x] Dữ liệu giả trong thư mục riêng.
- [ ] Windows trên máy nhóm; native FileChooser và DPI thực tế.
- [ ] Review độc lập, chốt hợp đồng và merge.

Log: [verification-20261018.txt](https://github.com/NeyuQ3306/expense-tracker-oop/blob/feat/trung-week1-ui/docs/trung/verification-20261018.txt).
[Biên bản nghiệm thu kỹ thuật](https://github.com/NeyuQ3306/expense-tracker-oop/blob/feat/trung-week1-ui/docs/trung/ACCEPTANCE_WEEK1.md).
Runner Linux: tests/run-trung-headless.sh. Windows: tests/run-trung-tests.ps1 và tests/run-trung-week1-ui.ps1 (script đã cập nhật, chưa chạy Windows).

## Ảnh giao diện
11 ảnh mới tại docs/trung/screenshots/20261018/.
![Cảnh báo VND](https://github.com/NeyuQ3306/expense-tracker-oop/blob/feat/trung-week1-ui/docs/trung/screenshots/20261018/11-alert-vnd-over-limit.png?raw=true)
![Thống kê](https://github.com/NeyuQ3306/expense-tracker-oop/blob/feat/trung-week1-ui/docs/trung/screenshots/20261018/09-report-real.png?raw=true)
Ảnh 09 chụp trước món tặng 0 VND: 9 dòng; test cuối 10 dòng, cùng tổng.

## Phụ thuộc và giới hạn
Phụ thuộc PR dữ liệu #1, commit 3886a162. Diff vào main hiện chứa commit dữ liệu của Quyền; không nhận phần đó là code Trung.
Review/merge #1 trước; sau đó cập nhật nhánh UI theo main, kiểm tra diff và chạy lại test. Không tự merge PR này.
Đại đã có feat/dai-ocr ở 8b3fc4c nhưng mới mock, chưa engine thật. Model mutable/String/int/không UUID khác hợp đồng Quyền; không chép đè model. Xem docs/trung/OCR_HANDOFF.md.
Theo ROADMAP, UI mẫu là tuần 1, nối OCR thật là tuần 2. Nghiệm thu v0.1 toàn nhóm còn cần 3 máy chạy, review và OCR demo độc lập.
Native FileChooser, DPI Windows và nhiều tiến trình cùng ghi CSV chưa kiểm chứng. Compiler còn cảnh báo deprecated API.

## Review
Chưa có review độc lập tại lúc kiểm tra 18/10. Quyền điều phối dữ liệu/tích hợp; cần thành viên khác review theo CONTRIBUTING. Giữ Draft cho tới khi hoàn thành điều kiện nghiệm thu.
