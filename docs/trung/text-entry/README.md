# Trung: nhập bằng câu đã nối lưu CSV thật (#24)

Cập nhật 14/11/2026 sau PR #27. Ghép parser Đại #25 (`2e2d89a`),
UI Trung #26 (`18bd84e`) và dữ liệu Quyền #27 (`580878c`).

## Luồng đang hoạt động

Menu Nhập bằng câu và nút chuyển từ OCR đều dùng `TextEntryStorageAdapter.application()`.
Nhập câu → sửa ngày/nội dung/tiền/danh mục → chọn đơn vị còn thiếu → xác nhận → lưu cả nhóm
vào spendings.csv → xem Lịch sử và Thống kê. Nút lưu thật đã được nối.

`TextEntryStorageAdapter` ánh xạ snapshot UI sang `TextExpenseDraft` rồi gọi đúng một lần
`ExpenseCsvStore.saveTextBatch`. Giữ nguyên UUID qua sửa/thử lại, mỗi dòng giữ ngày riêng.
Không tự thay schema CSV. Các file dữ liệu trong PR lấy nguyên trạng từ #27.
`sharedParser()` cung cấp cầu nối sang interface TextExpenseParser, giữ các trường cần xác nhận.
Parser gốc của Đại không bị sửa.

Giao diện giữ bản nháp khi phân tích lỗi, hỏi trước khi phân tích lại, khóa lưu nếu câu/ngày
tham chiếu đã đổi. Lỗi lưu chưa chắc đã ghi: giữ nguyên snapshot để retry. Đóng cửa sổ nhập
câu chưa lưu có cảnh báo. Mở nhập câu từ OCR giữ nguyên bản nháp OCR ở cửa sổ cha.
`pendingStorage()` chỉ còn dành cho preview/test không có saver, không dùng ở điểm vào app.

## Kiểm tra đã chạy

Linux, OpenJDK 21.0.13, Eclipse compiler 3.38.0 target21, JavaFX21.0.2/Monocle:

- Biên dịch toàn bộ src/*.java thành công.
- VietnameseExpenseParserTest: 85 checks PASS.
- TextExpenseBatchTest của Quyền: PASS.
- TextEntryLogicTest: 33 checks PASS.
- TextEntryUiTest: 19 checks PASS (regression với fake saver).
- TextEntryStorageIntegrationTest: 20 checks PASS (CSV thật, tiến trình Java riêng mở lại).
- TextEntryRealUiTest: 21 checks PASS (menu thật, sửa dòng, lưu CSV, TableView lịch sử, PieChart).

Ca UI thật từ sổ trống: 3 khoản, 205.000đ, Food35.000 / Transportation50.000 / Education120.000.
Ca lưu/mở lại riêng: giữ dòng CSV cũ 1.000, thêm nhóm 205.000 và nhóm hai ngày 1.250.000,
được 6 dòng/1.456.000đ. Tiến trình Java mới thử cùng ID không tạo bản sao.
Ca lỗi ghi tạo parent path là file, sau khi sửa đường dẫn retry cùng snapshot thành công.
Số tiền còn cảnh báo bị chặn trước ghi, sổ không thay đổi. Chuỗi dấu phẩy/nháy đọc lại đúng.

Ảnh mới `evidence/04`–`07` là UI với CSV thật trong thư mục tạm, không đụng sổ cá nhân.
Ảnh `01`–`03` là lịch sử của bản chưa nối lưu, không dùng làm hiện trạng mới.

## Cách chạy và review

Trên Windows JDK21 + JavaFX21, từ root repo: `run-team.cmd`.
Bộ test: `tools\test-trung-text-ui.cmd` (tự tạo thư mục tạm cho test UI ghi thật).
PR #26 chuyển sang base main để review bản tích hợp; cần review phụ thuộc #25/#27.
Không tự merge main hoặc đóng issue #24.

4 slide bổ sung tại `Trung_Nhap_bang_cau_bo_sung_final.pptx` đã cập nhật số liệu kiểm thử,
chưa ghép vào bộ slide chính #18. Kịch bản thao tác ở DEMO_AND_ACCEPTANCE.md.

## Còn cần trên máy Trung

Chạy bản ghép trên laptop Windows, OCR ảnh MINISTOP thật với #20/#21, ghi SHA và cấu hình,
chụp các trường phải sửa và sau mở lại. Chưa ghép #20/#21 vào nhánh text-entry này.
Chưa diễn tập cùng Quyền/Đại, chưa kiểm tra PowerPoint trên laptop.
Kiểm thử Linux không thay thế nghiệm thu máy trình chiếu. Không lưu bản nháp qua tắt cưỡng bức.
