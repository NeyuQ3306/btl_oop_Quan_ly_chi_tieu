# Báo cáo tuần 1 — Phan Trọng Trung

Cập nhật ngày 13/10/2026. Vai trò: giao diện JavaFX và thống kê. Nguồn nền finance-tracker của Amarjeet06, commit gốc 6805e9e0cffc86e9d915d818d7af9268e48da7b0; LICENSE MIT và README gốc được giữ.

## Chức năng thực hiện

Màn hình xác nhận hóa đơn cho sửa cửa hàng/ngày, tên món, số lượng thập phân, thành tiền nguyên VND và danh mục; thêm/xóa món, hiển thị cảnh báo và tổng phân bổ. Bản mẫu ReceiptSamples của Quyền có 3 món/2 danh mục, tổng 200.000 VND. Tách màn xem mẫu không lưu và màn nhập hóa đơn lưu thật.

Nhập tay giữ nguyên ghi chú tiếng Việt/phẩy/nháy/xuống dòng; từ chối NaN/Infinity/số âm. Task thực hiện ghi dữ liệu ngoài luồng giao diện và khóa nút trong lúc lưu. Lịch sử có bộ lọc ngày/danh mục/từ khóa, tổng và xuất TXT UTF-8; thống kê dùng cùng phép lọc và tổng BigDecimal, biểu đồ tròn theo danh mục. Các màn danh mục/mục tiêu/cảnh báo hiển thị lỗi đọc ghi từ tầng dữ liệu mới.

## Luồng click → lưu → hiển thị

1. Nhấn lưu ở ReceiptConfirmationWindow: lấy giá trị mới nhất ở các ô, kiểm tra ngày, tiền, danh mục, tổng, xác nhận cảnh báo.
2. ReceiptSaveAttempt giữ một snapshot có UUID; UI khóa khi gửi. ReceiptStorageAdapter chuyển snapshot sang ReceiptDraft/ReceiptItemDraft, giữ nguyên ID và giá trị thiếu.
3. Task gọi ReceiptService.saveConfirmed. Tầng dữ liệu của Quyền kiểm tra và ghi từng món qua ExpenseCsvStore/AtomicFiles. Không ghi thêm một khoản tổng hóa đơn.
4. UI chỉ báo thành công khi dịch vụ trả về. Khi kết quả chưa chắc chắn, thử lại cùng snapshot/ID để dịch vụ chống trùng; không tạo ID mới mỗi lần bấm lưu.
5. Mở lịch sử hoặc bấm làm mới: CSVReader → ExpenseViewSupport → bộ lọc → bảng/tổng/biểu đồ. Kiểm thử JVM mới xác nhận dữ liệu còn sau khi app thoát.

## Thiết kế OOP

```mermaid
classDiagram
    ReceiptConfirmationWindow --> ReceiptEditorState : sửa và xác nhận
    ReceiptConfirmationWindow --> ReceiptSaveAttempt : quản lý lần lưu
    ReceiptConfirmationWindow --> ReceiptUiPorts : gọi callback
    ReceiptStorageAdapter --> ReceiptUiPorts : cung cấp saver
    ReceiptStorageAdapter --> ReceiptDraft : chuyển dữ liệu
    ReceiptStorageAdapter --> ReceiptService : gọi lưu
    ReceiptDraft *-- ReceiptItemDraft
    ReceiptService --> ExpenseCsvStore
    TransactionHistory --> ExpenseViewSupport
    FinancialReport --> ExpenseViewSupport
```

ReceiptEditorState là snapshot bất biến riêng của UI; ReceiptDraft là hợp đồng chung của Quyền. ReceiptUiPorts tách cửa sổ khỏi triển khai OCR/lưu cụ thể, giúp kiểm thử bằng callback giả và ghép dịch vụ thật mà không đặt ghi CSV trong cửa sổ. ExpenseViewSupport gom phép lọc/tổng để lịch sử và biểu đồ nhất quán. Không kế thừa tùy tiện chỉ để có đủ hình thức OOP.

## Ranh giới trách nhiệm

Trung sửa cửa sổ UI, thêm adapter, snapshot/ports/lifecycle lưu và lớp thống kê/bộ lọc; viết test và tài liệu riêng. Quyền sở hữu ReceiptDraft, ReceiptItemDraft, ReceiptSamples, ReceiptService, ExpenseCsvStore, CsvCodec, AtomicFiles, Writing, CSVReader và DataLayerTest: bản ghép lấy nguyên byte từ commit 3886a1629f7276fc7ce0cfcef1672df147d174ea. Đại phụ trách OCR/classifier, chưa có trong bản đã đọc. Không sửa legacy, LICENSE, README gốc, categories.txt hoặc script chạy chung.

## Kết quả và giới hạn

Build Java21 đạt; 128 assertion qua 4 bộ kiểm thử (31+26+30+41), thêm phép kiểm tra đọc lại sau khi thoát JVM. Ảnh JavaFX thật trong screenshots. Đây là kiểm thử Linux headless, không chứng minh native FileChooser hoặc bố cục Windows đã đạt. Chưa có review người khác hay merge; không ghi thành đã nghiệm thu nhóm. Báo cáo Markdown này là bản hiện hành trên nhánh.

Hợp đồng dữ liệu đang là nhánh nháp, cần các thành viên duyệt trước merge. Số 0 hợp lệ theo ReceiptService hiện tại; ô thiếu vẫn không hợp lệ. Lưu chống trùng dựa trên UUID và snapshot trong dịch vụ, không phải khóa nút đơn thuần. Backend hiện khóa trong một JVM; chạy nhiều tiến trình ghi chung file chưa được bảo đảm. OCR thật, phân loại tự động và nâng cấp ngân sách tuần 3 chưa triển khai trong phần này.

## Bổ sung bàn giao ngày 13/10
Đã có tests/docs và 9 ảnh trên GitHub. Đã chạy lại 128 assertion và kiểm tra JVM mới bằng JDK21.0.2 trên source commit 5b77c225.
Log mới: [verification-20261013.txt](verification-20261013.txt).
Đã bổ sung runner Linux, checklist Windows và hướng dẫn nối OCR; xem TRUNG_README.md ở gốc repo.
PR cần giữ Draft trong khi chờ PR dữ liệu #1, nghiệm thu Windows và review độc lập. OCR thật vẫn chờ Đại; không coi mock/mẫu UI là kết quả OCR.

## Rà soát ngày 18/10/2026
Đã sửa cảnh báo VND/toàn bộ lịch sử, màu vượt ngưỡng, cộng tiền BigDecimal; xóa danh mục bằng chọn dòng và ghi an toàn; làm rộng bộ lọc.
154 assertion PASS trên Linux và kiểm tra JVM mới đạt. Xem ACCEPTANCE_WEEK1.md cho phạm vi nghiệm thu.
Đại đã có nhánh feat/dai-ocr nhưng mới mock, model chưa tương thích Quyền. Các mô tả "chưa có nhánh OCR" phía trên là trạng thái lịch sử 13/10.
