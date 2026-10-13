# feat(ui): hoàn thiện UI và thống kê tuần 1

## Vấn đề

UI bản mẫu chưa nối dịch vụ lưu hóa đơn mới; ghi chú nhập tay bị thay ký tự; lỗi IO mới của tầng dữ liệu cần được hiển thị và tránh báo lưu thất bại sau khi đã ghi thành công.

## Thay đổi

Thêm ReceiptStorageAdapter giữ UUID và giá trị thiếu; mở màn nhập hóa đơn lưu thật và màn mẫu chung chỉ xem. Hoàn thiện sửa từng món/xác nhận/tổng, tiền 0 khác thiếu, khóa lưu và retry cùng snapshot. Nhập tay giữ nguyên ghi chú, chạy lưu nền; lịch sử/thống kê chung bộ lọc/tổng và thông báo lỗi dữ liệu. Không thay source dữ liệu của Quyền hoặc OCR của Đại.

## Phụ thuộc

Dựa trên Quyền 3886a1629f7276fc7ce0cfcef1672df147d174ea. Đây là nội dung PR dự thảo, chưa đăng. Phối hợp merge dữ liệu trước, cập nhật main và kiểm tra diff chỉ còn phần Trung. Cần Quyền/Đại review hợp đồng/adapter và một review độc lập theo CONTRIBUTING.

## Kiểm thử

Java21 build đạt; logic31, adapter26, data30, UI41; một JVM mới đọc lại 10 dòng/307530.50 VND. Ảnh trong docs/trung/screenshots; chi tiết TEST_RESULTS.md. Chưa chạy Windows; chưa OCR thật, chưa review/merge.
