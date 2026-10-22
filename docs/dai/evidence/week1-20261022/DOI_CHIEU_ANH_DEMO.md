# Đối chiếu ảnh demo Việt Nam — chưa đủ ảnh gốc để chốt

Nguồn: test-results.txt gốc tại SHA 6337fd7; ảnh chụp màn hình image(20261021-070337).png và image(20261021-071503).png người dùng gửi ngày 21/10. Đã xem trực tiếp ảnh 070337. Lệnh trong ảnh chạy Tesseract vie+eng --psm 6 trên private-photos/hoadon_moi.png. Extractor Java dùng cấu hình riêng; không coi đầu ra PSM 6 là ReceiptDraft hay kết quả của cùng một lần chạy.

## Trường chung

| Trường | Giá trị tham chiếu đã ghi trong hồ sơ | Java thực tế trong log | Đánh giá |
| --- | --- | --- | --- |
| Cửa hàng | Chưa có ảnh gốc để xác minh | Không được ghi | Chưa đánh giá |
| Ngày | 2015-11-04 | 2015-11-04 | Khớp hồ sơ; chưa tái đối chiếu ảnh gốc |
| Tổng VND | 435000 | null | Thiếu |
| Số món | 6 | 1 | Thiếu 5 dòng về số lượng; chưa xác định dòng nào được nhận |
| Cảnh báo | Không áp ngưỡng | 2, không ghi nội dung | Chỉ xác nhận được số lượng |

Đầu OCR thô trong ảnh 070337 có chuỗi “Công Ty Công Nghệ Tin Học Mũi” và dòng “Tên Vàng”, kèm ký tự rác. Đây có thể là tiêu đề đơn vị/phần mềm; không tự coi đó là tên nhà hàng chính xác. Không đưa địa chỉ, điện thoại hoặc mã chứng từ vào bảng bàn giao.

## Sáu dòng món nhìn thấy trong OCR thô

Các chuỗi dưới đây chép từ ảnh màn hình, giữ cả lỗi. Chúng không phải đáp án chuẩn; không dùng để tự suy ra đơn giá, số lượng hay tên đúng.

| Dòng | Tên OCR thô PSM 6 | Chuỗi số OCR thô | Tên/SL/thành tiền đúng từ ảnh gốc | Giá trị Java tương ứng | Đánh giá |
| --- | --- | --- | --- | --- | --- |
| 1 | Lẩu thái | 1/00 130.000 0 130000 | Chưa xác minh | Log không ghi chi tiết | Chưa đánh giá |
| 2 | Cánh gà nướng, | 400 60.000 0 80000 | Chưa xác minh | Log không ghi chi tiết | Chưa đánh giá |
| 3 | Bò xào củ hành | 1,00 65.000 0.....65000 | Chưa xác minh | Log không ghi chi tiết | Chưa đánh giá |
| 4 | Heo rừng nướng ngũ vị | 4,00, 65.000 0...65000 | Chưa xác minh | Log không ghi chi tiết | Chưa đánh giá |
| 5 | Càng ghe rang mudi | 4,00 65,000 0... 85.000 | Chưa xác minh | Log không ghi chi tiết | Chưa đánh giá |
| 6 | Mixao bò | 4,00... 50.000. 0......50000 | Chưa xác minh | Log không ghi chi tiết | Chưa đánh giá |

OCR thô còn có “Tổng cộng. 435.000.” và “Thuế GTGT 0% 0”. Việc xuất hiện tổng trong PSM 6 không chứng minh extractor Java đã nhận tổng: log Java thực tế vẫn null. Không lấy các số bị OCR sai để tính ngược và điền đáp án.

## Dữ liệu còn cần

Ảnh hóa đơn gốc hoadon_moi.png hoặc ảnh chụp rõ toàn bộ hóa đơn, cùng kết quả merchant/name/quantity/lineAmountVnd nếu đã lưu. Khi đủ nguồn, điền từng ô chuẩn và đánh dấu đúng/sai/thiếu. OCR sai vẫn được ghi trung thực trong báo cáo tuần 1; không cần sửa parser tuần 2 để làm đẹp kết quả tuần 1.
