# Đối chiếu demo Việt Nam — đã đủ nguồn, 22/10/2026

Đã trực tiếp xem ảnh hoadon_moi.png trong Dai-demo-minhchung.zip do Quyền cung cấp và đọc environment.txt/test-results.txt. Đây là đối chiếu minh chứng laptop Đại, không phải trợ lý chạy lại Tesseract.

- ZIP SHA256: 3969200ab7fc3acab3b272d627ba72f49e0577b0da96907975872fbce851e410.
- Ảnh SHA256: cbd5ce8808ea607dc9a02fc2366323b79960160ea25a446103dee85962d00801, khớp PHOTO_SHA256 trong log.
- Log môi trường nguồn SHA256: c47c5858172ba4a32b72d17a19ea8176a4c1f2deaf977a2ab6ff09a82d276643.
- Log kết quả nguồn SHA256: 9494332f7f18c8e3a7e66ce6e5b2b48d3744294969d89daf4c906164511d2f81.
- Lần chạy 22/10/2026 15:28 +07 tại 8d107ddca22474250ed0bb0ed08358a0ec8da4ed; Windows, Temurin 21.0.12.1, Tesseract 5.5.3 có vie/eng.
- 38 + 23 + 30 + 20 + 10 = **121 assertions PASS**, thêm model contract. Sửa số 131 trong ảnh báo cáo; không cộng số này vào 283 của lần kiểm thử tích hợp tại 6337fd7.
- Ảnh nguồn còn thông tin định danh, không đưa ảnh/ZIP gốc lên Git. Bản log trong demo-details-8d107dd đã che đường dẫn máy và dòng địa chỉ bị nhận thành món; giữ hash nguồn để truy vết. Không dùng hash nguồn làm hash bản đã che.

## Trường chung

| Trường | Đọc trực tiếp trên ảnh | Java trong log | Kết quả |
|---|---|---|---|
| Tiêu đề đơn vị | Công Ty Công Nghệ Tin Học Mũi Tên Vàng | MERCHANT bị cắt và lỗi mã hóa | Không khớp đầy đủ; không xác nhận đây là tên nhà hàng thay vì đơn vị/phần mềm |
| Ngày | 04/11/2015 | 2015-11-04 | Đúng |
| Tổng VND | 435000 | null | Thiếu |
| Thuế | 0%, 0 | Không có trường riêng trong log | Chưa đánh giá parser thuế |
| Số dòng món hợp lệ | 6 | ITEMS=1, nhưng là dòng địa chỉ | **0/6 món đúng; 1 dòng giả** |
| Cảnh báo | Tổng xuất hiện rõ trên ảnh | 2 cảnh báo không xác định tổng | Có cảnh báo, chưa trích đúng tổng |

Log Java duy nhất trả quantity=1, lineAmountVnd=1, category=Other cho một dòng địa chỉ. Không gán dòng sai này cho bất kỳ món nào. Đầu ra có lỗi mã hóa; không tự sửa văn bản rồi gọi đó là đầu ra Java gốc.

## Đối chiếu từng món

Tất cả số lượng trên ảnh là 1,00, chiết khấu 0. Đơn giá bằng thành tiền.

| Món trên ảnh | SL | Thành tiền VND | Java tương ứng | Đánh giá |
|---|---:|---:|---|---|
| Lẩu thái | 1 | 130000 | Không có | Thiếu |
| Cánh gà nướng | 1 | 60000 | Không có | Thiếu |
| Bò xào củ hành | 1 | 65000 | Không có | Thiếu |
| Heo rừng nướng ngũ vị | 1 | 65000 | Không có | Thiếu |
| Càng ghẹ rang muối | 1 | 65000 | Không có | Thiếu |
| Mì xào bò | 1 | 50000 | Không có | Thiếu |
| Tổng | | **435000** | null | Thiếu |

## Kết luận tuần 1

Đủ minh chứng OCR độc lập hoạt động và danh sách lỗi theo ROADMAP; **không phải demo nhận dạng chính xác thành công**. Không còn chờ Đại gửi ảnh/log hoặc chạy lại 283 test. Nghiệm thu phần module/kiểm thử trong phạm vi tuần 1; cải thiện parser xuống dòng, loại header/địa chỉ, đọc tổng có dấu chấm cuối và sửa encoding đầu ra đưa sang tuần 2. Nối GUI và lưu đầu-cuối từ ảnh vẫn thuộc tuần 2.
