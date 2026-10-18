# Tích hợp hiện tại — cập nhật 18/10/2026

Source, tests, tài liệu và 9 ảnh của Trung đã có trên nhánh `feat/trung-week1-ui`; lần upload tests/docs là commit `5b77c225db3f03ea6f2e7cd11b93fe415dd8a6ba`.

## Phụ thuộc và thứ tự merge
Nhánh Trung dựa trên `feat/quyen-week1-data`, commit `3886a1629f7276fc7ce0cfcef1672df147d174ea`.
PR dữ liệu [#1](https://github.com/NeyuQ3306/expense-tracker-oop/pull/1) vẫn Draft tại thời điểm kiểm tra.
Main hiện tại `d473e780211f045fa79308f9cc701db192770350`; không coi tầng dữ liệu đã merge.
PR UI vào main hiện bao gồm cả commit phụ thuộc của Quyền. Review dữ liệu ở #1 trước; sau khi #1 merge, cập nhật nhánh UI theo main, kiểm tra diff và chạy lại test. Nếu squash tạo conflict, đối chiếu cùng Quyền; không force-push hay chọn toàn bộ ours/theirs.

## Adapter lưu dữ liệu
ReceiptStorageAdapter.toEditor giữ receiptId, nullable total/lineAmount và warnings từ ReceiptDraft. toDraft giữ nguyên hợp đồng/model/schema.
MainMenuWindow dùng forStorage(Path.of("spendings.csv"), categories, callback) để cung cấp saver thật.
Constructor ReceiptConfirmationWindow(owner, bindings, initialDraft) nhận snapshot mẫu.
Dịch vụ trả false khi bản giống đã lưu: adapter coi đó là thành công, không ghi lại.

ReceiptSaveAttempt giữ snapshot khi chưa chắc kết quả lưu, retry dùng cùng UUID. Sau thành công khóa lưu; tạo hóa đơn mới là hành động riêng.
Thành tiền đã gồm số lượng; 0 khác null. Tổng/line không âm, tổng khớp và không vượt giới hạn dịch vụ 9007199254740991 VND.

## OCR
Đã có nhánh feat/dai-ocr tại 8b3fc4c96378d2fb19b3048d0ab6ef8f77ba4df9 (kiểm tra 18/10), mới có MockReceiptExtractor, chưa có engine OCR thật. Model của nhánh này chưa tương thích hợp đồng Quyền; không chép đè ReceiptDraft/ReceiptItemDraft. Extractor hiện null; chọn ảnh chỉ thông báo chưa ghép, vẫn nhập tay được.
UI đã có Task nền, cảnh báo, lỗi và hủy. Chưa xác minh với engine thật.
Xem [OCR_HANDOFF.md](OCR_HANDOFF.md) để ghép khi Đại bàn giao API và Quyền thống nhất build.
Các file dữ liệu của Quyền được giữ nguyên; hợp đồng cần review chéo trước merge.
