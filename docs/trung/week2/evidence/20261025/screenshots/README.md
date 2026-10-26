# Minh chứng Trung — phiên 25/10/2026
Bổ sung vào repo ngày 26/10. Bản chạy theo log phiên: 34f0088261446b8eb64501ace62e4bf2741f9584; ảnh tự thân không hiện SHA.

| Ảnh | Nội dung |
|---|---|
| [040849](040849.png) | Chuẩn bị 12 ảnh, hash khớp; không chứng minh OCR đạt |
| [041029](041029.png) | OCR sai dòng món Hako |
| [041130](041130.png) | Sửa tay khớp 15000, cảnh báo cũ còn |
| [041245](041245.png) | Lưu: 4 dòng, 675000 |
| [041348](041348.png) | Ảnh sau hướng dẫn restart: 4 dòng, 675000; cần xác nhận thao tác |
| [041524](041524.png) | Thống kê Food 660000, Education 15000 |
| [041603](041603.png) | Lọc Education: 1 dòng, 15000 |
| [041649](041649.png) | Lọc không có dữ liệu: 0 dòng, biểu đồ rỗng |

## Cập nhật 26/10
PR #9 đã tiến tới dc0bab593c629b3ad2a8c899872d8533afac1bdf, có sửa parser, cảnh báo tổng và newline đáp án. Không cần Trung viết lại các sửa này. Chưa merge vào PR #8 khi kiểm tra.
Báo cáo PR #9 Linux: tổng đúng 12/12, món đủ trường 7/19, thiếu 4 dòng; không coi là nghiệm thu Windows laptop hoặc tập ảnh độc lập.

## Còn cần Trung thực hiện trên máy
- Ghi Windows Display Scale và độ phân giải; chụp giao diện ở cấu hình thực.
- Xác nhận đóng toàn bộ app/mở lại, phiên bản chạy và dữ liệu còn nguyên.
- Trên SHA mới do Quyền thống nhất: kiểm tra quét, hủy OCR nhiều lượt, sửa lệch tổng rồi khớp, lưu và thống kê.
- Chạy batch 12 ảnh Windows trên laptop, giữ log/version/config và kết quả đầy đủ.
- Người kiểm tra độc lập đối chiếu đáp án với ảnh gốc.
Không đánh dấu các mục này PASS khi chưa có bằng chứng. Không dùng ảnh cũ để nghiệm thu code mới.
