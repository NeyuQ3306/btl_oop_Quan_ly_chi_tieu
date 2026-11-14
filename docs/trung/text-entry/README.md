# Trung: màn hình nhập bằng câu (#24)

Bàn giao ngày 14/11/2026. Phần UI dựng trên parser thật của Đại tại
`2e2d89aa45f76c199796e7cbc8fc859b19f4fc3d`, có gốc main
`29b0289ab0b5df3304d87a32d29681a6ad7c7a03`.

## Đã triển khai

- Mục Nhập bằng câu trên menu, parser chạy nền.
- Bảng giữ đoạn nguồn, sửa ngày riêng, nội dung, VND, danh mục và tổng.
- Chọn đồng/nghìn/triệu ngay tại dòng thiếu đơn vị. Không tự đoán `50` thành 50.000.
- Cảnh báo bằng tiếng Việt, xác nhận rõ từng dòng mơ hồ trước khi cho lưu.
- Phân tích lại hỏi trước khi thay bản nháp. Lỗi parser giữ các dòng đã sửa.
- Câu hoặc ngày tham chiếu thay đổi sẽ khóa lưu đến khi phân tích lại.
- `TextEntrySaveAttempt` giữ snapshot bất biến khi lưu bắt đầu, chống nhấn lặp,
  giữ cùng ID và dữ liệu khi thử lại sau lỗi chưa biết đã ghi hay chưa.
- Nhánh thành công gọi `afterSaved`; lỗi làm mới không chuyển một lần lưu thành thất bại.
- Nút mở nhập câu từ OCR tạo cửa sổ con, giữ nguyên bản nháp OCR bên dưới.
- Có nút xem Lịch sử/Thống kê sau thao tác.

## Phần chờ, không đánh dấu nghiệm thu toàn bộ #24

**Chưa có bộ lưu nhóm #22 ở thời điểm đọc các nhánh.** Cả hai điểm vào dùng
`TextEntryPorts.pendingStorage()` có saver=null: UI hiển thị trạng thái chờ và
khóa Lưu tất cả. Tuyệt đối không dùng bộ lưu giả lập để lưu dữ liệu thật.
Không sửa CSV, không lặp `save` từng khoản vì có thể chỉ ghi nửa nhóm.

Hợp đồng UI là đề xuất chờ Quyền review, không thay model chung. Khi có #22:

```java
new TextEntryWindow(owner, new TextEntryPorts.Bindings(
    new VietnameseExpenseParser()::parse,
    snapshot -> {
        // Map snapshot -> model nhóm của Quyền rồi gọi một hàm lưu nguyên nhóm.
        // Không gọi bộ lưu từng dòng. Không sinh lại requestId.
    }, categories, refreshViews));
```

Đoạn trên mô tả điểm ghép, KHÔNG phải saver dùng được. Chỉ thay null bằng adapter
sau khi có triển khai thực. Cập nhật đồng thời MainMenuWindow và nút chuyển từ OCR.
Saver phải kiểm tra lại toàn bộ, ghi nguyên nhóm, chống trùng bền vững qua mở lại.

Sau lỗi lưu bất định, editor khóa chỉnh sửa để bảo toàn snapshot. Có thể thử lại
hoặc đóng sau cảnh báo. Chưa có lưu bản nháp qua tắt tiến trình; không cam kết phục
hồi bản nháp nếu app bị tắt cưỡng bức.

## Kiểm tra trong môi trường phát triển

OpenJDK 21, Eclipse compiler 3.38.0 target 21, JavaFX 21.0.2 Linux + Monocle:

- Biên dịch tất cả src/*.java thành công (còn cảnh báo của mã cũ).
- VietnameseExpenseParserTest: 85 checks PASS.
- TextEntryLogicTest: 33 checks PASS.
- TextEntryUiTest: 19 checks PASS, sử dụng bộ lưu giả lập trong bộ nhớ.

UI test thao tác nút thật: phân tích 3 dòng, chọn nghìn, tổng 205.000,
parser lỗi giữ bản sửa, giả lập đã ghi nhưng mất phản hồi rồi thử lại cùng ID,
không gọi refresh hai lần, khóa lưu khi thiếu adapter, giữ draft OCR khi mở cửa sổ con.
Ảnh `01`/`02` dùng fake saver để kiểm tra UI. Ảnh `03` là cấu hình app đang chờ saver.
Ảnh Linux headless không phải ảnh Windows/laptop Trung. Không dùng kết quả fake saver
làm bằng chứng CSV/lịch sử/biểu đồ/mở lại đã đạt.

Chạy trên Windows từ root repo với JDK 21 và JAVAFX_LIB như run-team.cmd:
`tools\test-trung-text-ui.cmd`. Dùng `run-team.cmd` để mở giao diện thật.

## Slide bổ sung

`Trung_Nhap_bang_cau_bo_sung_final.pptx` gồm 4 slide để ghép vào #18 sau review.
Đây là phần bổ sung, chưa thay bản slide chính và chưa kiểm tra PowerPoint trên laptop.

## PR OCR liên quan

- #20: `5584ecdcc0a62c8e82f0c9adf632e7eb35240ebf`, đường dẫn ảnh Unicode.
- #21: nhánh `fix/dai-multiline-demo`, bản đối chiếu từ bàn giao Đại
  `ad6708444ef6170d91fc4045d05a6c332b4f6fa3`, hóa đơn nhiều dòng.

Nhánh UI này không tự gộp hai PR trên. Kiểm tra trạng thái mới và ghép theo thứ tự
nhóm thống nhất trước khi nghiệm thu OCR. Không tuyên bố đã chạy MINISTOP lượt mới.
