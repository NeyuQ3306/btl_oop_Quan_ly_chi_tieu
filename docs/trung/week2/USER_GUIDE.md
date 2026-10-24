# Hướng dẫn sử dụng hóa đơn và thống kê — phần Trung

1. Khởi chạy bằng run-team.cmd tại gốc dự án với JDK21, JavaFX21 và Tesseract vie/eng đã cấu hình.
2. Mở Hóa đơn, chọn PNG/JPG/JPEG (tối đa 20 MB). Trong lúc đọc, nút Hủy đọc ảnh xuất hiện; sau khi kết thúc nút ẩn.
3. Đối chiếu ảnh gốc: tên cửa hàng, ngày mua, tổng và từng món. Sửa sai, thêm món thiếu, xóa dòng thừa, chọn danh mục.
4. Ô Thành tiền là tiền cả dòng đã gồm số lượng. Ví dụ 2 phần × 295000 = 590000: SL 2, Thành tiền 590000. Không nhập đơn giá vào ô này.
5. Tổng các dòng phải khớp tổng hóa đơn; điền đủ trường bắt buộc rồi Xác nhận và lưu. Không thêm tổng bill thành một món.
6. Mở Lịch sử, dùng Bỏ lọc hoặc khoảng ngày của hóa đơn. Hóa đơn năm 2022 sẽ không xuất hiện khi lọc tháng hiện tại.
7. Mở báo cáo với cùng bộ lọc để đối chiếu tổng và danh mục.
8. Đóng toàn bộ app, chạy lại run-team.cmd và kiểm tra lịch sử; không nhập/lưu lại cùng hóa đơn để kiểm tra restart.

## Khi đọc sai hoặc không đọc được

OCR không tự lưu. Lỗi/thiếu Tesseract hoặc hủy: kiểm tra bản đang nhập, tiếp tục nhập tay. Nếu OCR trả kết quả thiếu một phần, đối chiếu lại toàn bộ form. Không tự bịa giá trị để làm khớp tổng. Hóa đơn giảm giá/VAT chưa có quy tắc phân bổ đã thống nhất cần ghi rõ giới hạn.

## Ví dụ đã thử

Xem [biên bản 24/10](evidence/windows-20261024/README.md): hóa đơn 590000 VND, OCR bỏ sót ngày/tổng/món; sau sửa tay lịch sử và thống kê đúng, mở lại giữ 1 giao dịch.

## Chuẩn bị minh chứng cho người review

Ghi commit bằng git rev-parse HEAD, working tree bằng git status --short; lưu phiên bản Java/JavaFX/Tesseract. Chụp trước sửa, sau sửa trước lưu, lịch sử, báo cáo và kết quả sau restart. Ghi rõ sửa tay và kết quả thất bại, không dùng dữ liệu mẫu thay cho độ đúng OCR.
