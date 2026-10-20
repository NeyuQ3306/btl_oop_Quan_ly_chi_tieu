# Việc còn lại tuần 1 — cập nhật 20/10/2026

## Phần Trung đã hoàn thành
UI sửa hóa đơn mẫu tối thiểu 3 món/2 danh mục; nhập tay và lưu qua ReceiptService; giữ UUID khi retry; lịch sử/thống kê chỉ cộng từng món; lỗi lưu/đọc có thông báo; test, tài liệu và PR #2.
Đã có minh chứng Windows 19/10. Bổ sung runner chạy toàn bộ 156 assertion trong một lần, log môi trường/commit/biên dịch và dữ liệu riêng; xem [phiếu Windows](WINDOWS_ACCEPTANCE.md).

## Đối chiếu hợp đồng dữ liệu đang sử dụng
UI dùng UUID giữ nguyên qua ReceiptStorageAdapter/ReceiptSaveAttempt, LocalDate, Long nullable và BigDecimal quantity; không biến tiền thiếu thành 0. lineAmountVnd là thành tiền cả dòng. Chỉ gọi saver sau xác nhận; lưu mới true, lưu lặp false; IOException/validation giữ form để sửa.
Các lớp dữ liệu đọc trong lần đối chiếu: ReceiptDraft, ReceiptItemDraft, ReceiptService, ExpenseCsvStore, tài liệu WEEK1_DATA_CONTRACT. Bộ integration hiện có 26 kiểm tra bao phủ chuyển đổi, ID/null, lưu thật, mở lại, idempotency và CSV lỗi.
Đây là ghi nhận tương thích từ phía UI, chưa phải review toàn bộ PR #1 hoặc phê duyệt thay thành viên. Không sửa model/schema của Quyền trong lần cập nhật này.

## Trình tự hoàn thành
1. Trung/Đại review PR #1 tại đúng head 3886a162; thống nhất hợp đồng với Quyền và ghi review thực tế.
2. Cả ba chọn cùng SHA đầy đủ của nhánh UI sau cập nhật này, chạy một lệnh theo WINDOWS_ACCEPTANCE.md; cung cấp log riêng từng máy. Không gộp bằng chứng khác commit thành “ba máy cùng phiên bản”.
3. Quyền/Đại review PR #2. Quyền điều phối merge #1 trước; cập nhật nhánh UI theo main và chạy lại rồi mới xét #2.
4. Đại sửa hai model OCR theo hợp đồng và demo engine thật ít nhất 5 ảnh rõ, kèm đầu ra/lỗi. PR #3 head 8b3fc4c hiện chỉ mock/phân loại, chưa ghép trực tiếp.
5. Xác nhận FileChooser xuất TXT và DPI bằng thao tác trên máy thật.

Không đánh dấu các mục cần người/máy khác là đã đạt. Không tự merge hay tự approve PR của Trung.
