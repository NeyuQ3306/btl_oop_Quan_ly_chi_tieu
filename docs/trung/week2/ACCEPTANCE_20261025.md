# Trung — nghiệm thu máy 2, 25/10/2026

Mã nguồn được kiểm thử: `34f0088261446b8eb64501ace62e4bf2741f9584` (bản tích hợp). Commit tài liệu này không phải SHA chạy test.

## Kiểm thử tự động
[Minh chứng log](evidence/20261025/logs/): Windows 10.0.26300.9711, Temurin/Javac 21.0.12, JavaFX 21.0.12+2.
- Week1: 156 assertions và đọc lại CSV bằng JVM mới.
- Contract: 137 assertions và model contract.
- Week2 integration: 70 assertions, native Tesseract với ảnh tổng hợp, JVM mới đọc 2 dòng/70000 VND.
- UI week2: 24 checks với injected engine, parser và CSV thật.
Tổng 387 checks/assertions định lượng PASS. Không suy diễn thành độ chính xác ảnh hóa đơn thực tế.

## Kiểm tra thủ công đã quan sát qua ảnh người dùng
- Chặn tổng hóa đơn 70001 khi tổng món 70000.
- Lưu 2 món 55000 Food và 15000 Education; số lượng 0.5 không nhân lại thành tiền.
- Ảnh JPG giả gây lỗi OCR, form vẫn sửa được.
- ReceiptVQA 00003116.jpg: OCR trả merchant Hako Food & Drink, ngày 11/10/2022, tổng 15000 nhưng sai món thành SPT: / 84913913561 / Other.
- Người dùng sửa thành Bánh tráng trộn, quantity 1, amount 15000, Food; UI báo khớp tổng.
- Lưu thêm đúng một dòng: từ 3 dòng/660000 thành 4 dòng/675000; ngày lưu 2022-10-11.
- Ảnh gửi sau hướng dẫn khởi động lại vẫn có 4 dòng/675000. Ảnh tĩnh không tự chứng minh thao tác kết thúc tiến trình; cần người chạy xác nhận restart.
- Báo cáo: Food 660000, Education 15000, tổng 675000, 4 giao dịch.
- Lọc Education: 1 giao dịch/15000, biểu đồ chỉ một danh mục.
- Tìm KHONG_CO_DU_LIEU_123: 0 giao dịch/0 VND, biểu đồ cũ được xóa.

Đã bổ sung [8 ảnh PNG và mục lục](evidence/20261025/screenshots/README.md) ngày 26/10. Đây là ảnh phiên kiểm tra 25/10, không phải nghiệm thu bản OCR mới.

## Vấn đề còn mở / bàn giao
- Đại: sửa trích xuất dòng món của 00003116.jpg; kiểm tra raw OCR, lọc metadata/số điện thoại khỏi dòng hàng; đo lại bộ ảnh thực tế. Chưa có kết quả batch Windows 12 ảnh trong hồ sơ này.
- Trung: cảnh báo OCR cũ còn ghi lệch tổng sau khi người dùng sửa khớp; nên phân biệt cảnh báo lúc quét với kiểm tra hiện tại. Không ghi nhận là đã sửa.
- Quyền: đối chiếu nghiệm thu máy 1 trên cùng SHA và quyết định tích hợp/review; tài liệu này không tự approve hoặc merge.
- Cần xác nhận thao tác restart, DPI và đối chiếu độc lập đáp án với ảnh gốc trước khi chốt nghiệm thu đầy đủ.

## Chuẩn bị ReceiptVQA
12 file đáp án checkout Windows có CRLF: raw hash sai nhưng chuẩn hóa CRLF -> LF khớp toàn bộ manifest. Đã kiểm tra tất cả hash trước khi ghi LF; không đổi manifest hay bỏ kiểm tra.
Lệnh prepare sau đó báo PREPARED_IMAGES=12; all image and answer hashes verified; no OCR PASS implied.
Đáp án 00003116 là bản chép đang chờ peer review, không phải ground truth đã được nhóm phê duyệt.

## Kết luận
Các ca UI/lưu/thống kê nêu trên đạt với dữ liệu đã sửa thủ công. Kiểm thử tự động PASS. Chưa chốt toàn bộ tuần 2 hoặc độ chính xác OCR thực tế.
