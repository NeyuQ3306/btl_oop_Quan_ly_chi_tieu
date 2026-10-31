# Chạy thử cuối trên laptop Trung

**Đã có lượt demo máy 2 ngày 31/10/2026**, xem [biên bản và minh chứng](evidence/machine2-20261031/README.md). Checklist bên dưới giữ vai trò hướng dẫn; chỉ kết quả ghi nhận mới là đã thực hiện. Không cần lặp lại toàn bộ521checks tuần2 chỉ để chụp ảnh. Dùng bản app chung theo Quyền và giữ CSV thật nguyên vẹn.

1. Từ gốc bản demo đã cấu hình, ghi `git rev-parse HEAD`, `git status --short`, JDK/JavaFX/Tesseract/Python. App chốt1d35c3f; main docs sau đó được phép khácHEAD nếu src tương đương và nhóm xác nhận. Không tự checkout khi có thay đổi cục bộ.
2. Ghi số dòng/tổng ban đầuN/T, bộ lọc tất cả thời gian. Mở app bằng `.\run-team.cmd`; terminal đang bận thì thao tác trong app hoặc dùng tab terminal khác.
3. Với mỗi ảnh3chính, chụp form OCR trước sửa, form sau sửa; đối chiếu ảnh, lưu đúngmộtlần. Kỳ vọng tổng mức tăng5dòng64400Food. Nếu khác, ghi actual và dừng kết luận trước khi giải thích.
4. Chụp lịch sử/thống kê cùng bộ lọc, thửBỏlọc. Có thể thêm ca mẫu95000 để chứng minh2danhmục và95001bịchặn; tách dữ liệu mẫu khỏi kết quảOCR.
5. Đóng toàn bộ cửa sổ và menu; đợi launcher trả dấu nhắc; chạy lại `.\run-team.cmd`. Chụp dữ liệu vẫn nguyên.
6. Dùng form chưa lưu và ảnhhỏng dành riêng cho thử để xác nhận nhập tay vẫn được; không ghi hóa đơn thử lỗi. HủyFileChooser khácHủyOCRđangchạy.
7. Bàn giao kịch bản và ảnh cho demo trực tiếp theo quyết định Quyền ngày 31/10/2026; không yêu cầu quay/nộp video. Gửi nhómreview. Chỉ chụp cửa sổ liên quan, tránh thông tin riêng.

| Trường | Kết quả thực tế |
| --- | --- |
| Người chạy/ngày/giờ | Trung; 31/10/2026; không đo thời lượng OCR |
| HEAD và trạng thái src | 1d35c3fb6c8e01fc773db794862cba99b5daacf8; sạch trước chạy, ảnh01 |
| Môi trường/màn hình/scale | Windows; JDKpath ảnh02; chưa có log phiên bản đầy đủ/scale lượt mới |
| BaselineN/T | 3 dòng/95000 VND mẫu đã có |
| 3ảnh chính sau sửa | +5 dòng/64400 Food → 8/159400 |
| Có lưu dự phòng hay không | Không |
| Ca mẫu hai danh mục | Dùng baseline sẵn có; không lưu thêm; cuối Food129400/Edu30000 |
| Sau đóng/mở lại | 8/159400 theo thao tác người dùng và ảnh12; không có log JVM liên tục |
| Ảnh lỗi/nhập tay | Không chạy lại trong lượt cuối; không nhận thêm ca đạt |
| Ảnh/video/log | evidence/machine2-20261031: 12 ảnh + TXT + biên bản; không video |
| Quyềnreview/ngày | Chờ |

