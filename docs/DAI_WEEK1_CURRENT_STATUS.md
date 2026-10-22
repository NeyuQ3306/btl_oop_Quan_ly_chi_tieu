# Văn Đại — hoàn thành bàn giao tuần 1, 22/10/2026

Đã đủ code, log laptop, bộ ảnh/manifest và đối chiếu demo. [Đối chiếu cuối](dai/evidence/week1-20261022/DOI_CHIEU_ANH_DEMO.md).

- SHA chung 6337fd7: 283 assertions PASS, model contract và JVM restart; log gốc đã lưu trong hồ sơ 22/10.
- Demo mới trên laptop tại 8d107dd: 121 assertions PASS + model contract; Tesseract vie/eng. Không gọi là 131 hoặc lần chạy lại 283.
- Ảnh nguồn và hash trùng log. Ngày đúng, tổng null; **không nhận đúng món nào trong 6 món, có một dòng địa chỉ bị nhận thành món giá 1đ**. Đầu ra merchant bị cắt/lỗi mã hóa. Đây là hạn chế được ghi nhận, không đánh dấu OCR chính xác PASS.
- SROIE15 mới: nhật ký rà 15/15 ảnh, manifest; OCR thô 8/15 ngày, 11/15 tổng RM, không suy sang VND.
- Ảnh/ZIP gốc giữ ngoài Git. Log mới trong hồ sơ đã lược đường dẫn máy và địa chỉ; giữ hash nguồn riêng.
- Không cần Đại chạy lại test hoặc gửi thêm nguồn để hoàn tất đối chiếu tuần 1.

Quyền điều phối tích hợp qua PR #5. Source ứng dụng giữ nguyên so với 6337fd7; ghép bổ sung công cụ kiểm thử/minh chứng. Cải thiện parser, encoding và OCR → GUI → sửa → lưu thuộc tuần 2. Chốt tích hợp sau khi CI mới đạt; không ký thay các reviewer.
