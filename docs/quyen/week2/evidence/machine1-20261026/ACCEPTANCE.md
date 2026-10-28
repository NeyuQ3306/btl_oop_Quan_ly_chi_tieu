# Biên bản nghiệm thu máy 1 — Minh Quyền
Ngày: 26/10/2026, giờ Việt Nam
SHA: 34f0088261446b8eb64501ace62e4bf2741f9584

## Môi trường
- Windows 11 Home, build 22631.
- Màn hình 2560 x 1600, Scale 150%.
- JDK 21.0.11; JavaFX SDK 21.0.12 Windows x64.
- Tesseract 5.5.3.20260724; có eng, vie, osd.

## Kết quả
- Runner tự động: 387 kiểm tra PASS, exit code 0.
- Ban đầu: 9 giao dịch, tổng 200000 VND.
- Ảnh thật 00003116: đã đối chiếu ảnh với đáp án.
- OCR nhận đúng cửa hàng/ngày/tổng; nhận số điện thoại thành món và bỏ sót món thật.
- Tổng lệch bị chặn lưu.
- Thêm món đúng, xóa dòng sai, lưu 15000 VND thành công.
- Sau lưu và mở lại: 10 giao dịch, tổng 215000 VND.
- Hủy chọn ảnh và chọn ảnh hỏng: vẫn nhập thủ công được; không lưu dữ liệu thử.
- Ca mẫu: SL 0.5, thành tiền 55000 + món 15000; tổng 70000, không nhân lại SL.
- Lưu thành công, nút lưu khóa trong cùng yêu cầu.
- Sau ca mẫu: 12 giao dịch, tổng 285000 VND; ảnh lịch sử/thống kê kèm theo.
- Sau mở lại lần cuối: Quyền xác nhận đúng kỳ vọng trong chat; chưa có ảnh riêng lần này.
- Tổng danh mục cuối: Food 165000; Education 45000; Bills 50000; Other 25000.
- Tên món có tiếng Việt, dấu phẩy, dấu nháy được giữ đúng.

## Batch OCR 12 ảnh
- Exit code 0, có COMPLETE.txt.
- Đúng cửa hàng 3/12; ngày 8/12; tổng 4/12; món đủ trường 0/19.
- Chỉ ảnh 00003116 đã được đối chiếu trong buổi này.
- Chưa duyệt độc lập toàn bộ đáp án; không kết luận OCR đạt.

## Vấn đề còn lại
- Cảnh báo lệch tổng cũ còn sau sửa khớp, kể cả hộp xác nhận.
- Thông báo ảnh hỏng dài, lẫn tiếng Anh và gợi ý nguyên nhân chưa sát.
- Git checkout đổi đáp án LF sang CRLF làm sai hash.
  Đã khôi phục 12 tệp đúng byte HEAD; xác minh bằng Python.
  Git cuối buổi vẫn báo M ở 12 tệp; không ghi working tree sạch.
- OCR ảnh thật cần cải thiện.

## Kết luận
Các ca thao tác và lưu dữ liệu đã thử chạy đúng.
Chưa chốt toàn bộ tuần 2; chờ review hồ sơ, đối chiếu máy 2 và xử lý vấn đề còn lại.
Word/slide cuối để sau khi app hoàn thiện.
