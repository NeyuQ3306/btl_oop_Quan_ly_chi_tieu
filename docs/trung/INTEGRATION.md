# Tích hợp hiện tại

Phụ thuộc cố định: nhánh Quyền `feat/quyen-week1-data`, commit `3886a1629f7276fc7ce0cfcef1672df147d174ea`, chưa merge tại lúc đọc 08/10/2026. Main tại `a7046b9e8c32a89b121e2b3372184f728f249a9a` chưa có những lớp này. Không áp dụng patch UI lên main cũ rồi kỳ vọng build được.

ReceiptStorageAdapter.toEditor giữ receiptId, nullable total/lineAmount và warnings từ ReceiptDraft. Chiều toDraft không đổi field/model/schema. MainMenuWindow dùng forStorage(Path.of("spendings.csv"), categories, callback) để cung cấp saver thật. Constructor ReceiptConfirmationWindow(owner, bindings, initialDraft) nhận snapshot ban đầu để hiển thị mẫu chung. Dịch vụ trả false khi bản giống đã lưu: adapter coi đó là thành công, không ghi lại.

ReceiptSaveAttempt giữ snapshot khi chưa chắc kết quả lưu, retry dùng cùng UUID. Sau khi thành công không cho bấm lưu thêm; tạo hóa đơn mới là hành động riêng. Thành tiền đã gồm số lượng; 0 khác null. Tổng/line không âm, tổng khớp và không vượt giới hạn dịch vụ 9007199254740991 VND.

OCR: extractor hiện null nên nút chọn ảnh khóa. Khi Đại có API extract(imagePath) trả ReceiptDraft, thêm adapter chuyển kết quả bằng toEditor, truyền extractor qua ReceiptUiPorts; không ghi file từ OCR. Task nền và luồng cảnh báo đã có nhưng chưa được xác minh với engine OCR thật. Không tự thêm Tesseract/JAR hay đổi build chung.

Các file dữ liệu Quyền được nhập nguyên bản, không tính là code Trung. Hợp đồng vẫn cần cả nhóm review. Chưa push, đăng issue, mở PR hay trao đổi thay mặt Trung.
