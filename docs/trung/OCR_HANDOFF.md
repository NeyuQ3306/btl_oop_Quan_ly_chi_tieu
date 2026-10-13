# Bàn giao điểm nối OCR — Trung / Đại / Quyền
Ngày 13/10/2026. Trạng thái: CHỜ MODULE OCR; không phải minh chứng OCR đã chạy.

## Đầu vào cần Đại bàn giao
- Nhánh/commit và chữ ký API thực tế nhận Path, trả ReceiptDraft.
- Thư viện, phiên bản, model/ngôn ngữ, hướng dẫn cài và chạy; Quyền duyệt cấu hình build.
- Ảnh hóa đơn mẫu không có thông tin cá nhân, bố cục hỗ trợ và kết quả mong đợi.
- Quy ước exception, cảnh báo, thời gian chờ và khả năng hủy.

## Điểm nối có sẵn của Trung
`ReceiptUiPorts.Extractor.extract(Path)` trả `ReceiptEditorState`, cho phép throws Exception.
Khi API thật sẵn sàng, chuyển kết quả qua `ReceiptStorageAdapter.toEditor`. Ví dụ cách ghép, chưa phải code chạy độc lập:
```java
ReceiptUiPorts.Bindings storage = ReceiptStorageAdapter.forStorage(
        java.nio.file.Path.of("spendings.csv"), categories, refresh);
ReceiptUiPorts.Extractor extractor =
        image -> ReceiptStorageAdapter.toEditor(daiExtractor.extract(image));
ReceiptUiPorts.Bindings bindings = new ReceiptUiPorts.Bindings(
        extractor, storage.saver(), storage.categories(), storage.afterSaved());
new ReceiptConfirmationWindow(owner, bindings);
```
`daiExtractor` là instance API thật Đại bàn giao; không tạo lớp giả mang tên OCR thật.
Khi nối, cập nhật thông báo chế độ trong ReceiptConfirmationWindow hiện đang ghi "Chưa ghép OCR".

UI gọi extractor ở Task nền; chỉ tải kết quả vào form trên luồng JavaFX. OCR không ghi CSV. Lưu chỉ diễn ra sau khi người dùng sửa và xác nhận.
Không tự điền ngày/tổng thiếu, không bỏ warnings; giữ ID của ReceiptDraft khi chuyển đổi.

## Checklist kiểm thử sau khi nối
- [ ] Ảnh mẫu -> đúng cửa hàng, ngày, món, tiền, warnings.
- [ ] Thiếu tổng/ngày hoặc lệch tổng -> hiển thị thiếu/cảnh báo và yêu cầu sửa.
- [ ] Ảnh rỗng, không đọc được, trên 20 MB hoặc engine lỗi -> thông báo; giữ dữ liệu đang nhập.
- [ ] OCR chậm -> UI còn phản hồi; hủy/đóng cửa sổ không nạp kết quả muộn.
- [ ] Nhập tay hoạt động khi OCR lỗi hoặc không được cấu hình.
- [ ] OCR -> sửa -> xác nhận -> CSV -> lịch sử/thống kê -> mở lại; không cộng trùng.
- [ ] Ghi commit engine, môi trường, ảnh đầu vào, log, ảnh màn hình và người chạy thực tế.

Không tick checklist này bằng kết quả mock hay kết quả UI mẫu.
