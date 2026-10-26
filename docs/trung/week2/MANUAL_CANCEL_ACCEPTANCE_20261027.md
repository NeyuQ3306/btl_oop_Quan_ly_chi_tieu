# Minh chứng thủ công giữ bản nháp sau hủy đọc ảnh

Người kiểm tra: Phan Trọng Trung, laptop Windows, ngày hiển thị 27/10/2026. Ba ảnh gốc người dùng gửi theo hướng dẫn kiểm tra hủy OCR; không chỉnh sửa nội dung ảnh.

| Trường | Trước hủy | Sau hủy |
|---|---|---|
| Cửa hàng | TRUNG TEST HUY OCR | TRUNG TEST HUY OCR |
| Ngày | 27/10/2026 | 27/10/2026 |
| Tổng hóa đơn / tổng món | 95000 / 95000 | 95000 / 95000 |
| Món 1 | Sữa, hộp "ít đường"; số lượng 2; thành tiền 40000; Ăn uống | Giữ nguyên |
| Món 2 | Bánh mì; số lượng 1; thành tiền 25000; Ăn uống | Giữ nguyên |
| Món 3 | Vở học; số lượng 3; thành tiền 30000; Học tập | Giữ nguyên |
| Cảnh báo | Dữ liệu mẫu: 3 món, 2 danh mục. Thành tiền đã gồm số lượng. | Giữ nguyên |
| Status sau hủy | — | Đã hủy đọc ảnh. Có thể nhập tay; dữ liệu cũ được giữ lại. |

Ảnh thứ ba: cửa hàng đổi thành `TRUNG TEST HUY OCR OK`, ngày/tổng/món/cảnh báo vẫn nguyên, xác nhận form tiếp tục cho phép sửa sau hủy.

- [Trước hủy — nguồn image(20261026-174120).png](evidence/20261027/cancel-draft-before.png)
- [Sau hủy — nguồn image(20261026-174137).png](evidence/20261027/cancel-draft-after.png)
- [Sửa tiếp — nguồn image(20261026-174155).png](evidence/20261027/cancel-draft-editable.png)

## Kết luận và phạm vi

Đạt đối chiếu thủ công giữ toàn bộ dữ liệu hiển thị trong bản nháp sau thao tác hủy, và sửa tiếp được. Ba ảnh không hiển thị source SHA, thời điểm nhấn nút khi engine đang chạy, hoặc nội dung CSV; không dùng chúng để khẳng định riêng các điều đó. Phiên bản máy gần nhất đã xác nhận trước chuỗi thao tác là 8383517; không gán ảnh cho head CI 93c1596.

Tính chất interrupt engine, bỏ qua kết quả trả muộn, giữ snapshot tất cả control/ô món và không tự ghi CSV đã được kiểm thử tự động trên source 93c1596: CI run [40369741880](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40369741880), PASS cả 800/2500 ms, 39 UI checks trong tổng 332 assertions mỗi job. Log được lưu tại [hồ sơ bổ sung](REMAINING_FIXES_20261027.md).

Minh chứng thủ công mới bổ sung cho hồ sơ 13 ảnh trước đó, không phải đánh giá độ chính xác ảnh hóa đơn thật. Phần UI/thống kê của Trung được bàn giao với source, test, log CI và ảnh; chờ Quyền review/tích hợp. Không tuyên bố toàn nhóm đã nghiệm thu hay PR đã merge. Không yêu cầu lưu thêm hóa đơn mẫu.
