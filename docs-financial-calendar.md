# Lịch chi tiêu và nhật ký ảnh

Màn hình chính hiển thị lịch tháng bên cạnh các nút nhập hóa đơn, nhập bằng câu và các chức năng hiện có. Tổng chi tháng, chi hôm nay và số ngày có chi tiêu được tính trực tiếp từ `spendings.csv`, kể cả dữ liệu CSV cũ.

- Bấm ngày để xem toàn bộ khoản chi, danh mục và số tiền trong ngày.
- Chọn **Thêm ảnh và mô tả** trong cửa sổ ngày để lưu ảnh hoạt động PNG/JPEG kèm lời mô tả.
- Bấm ảnh ngay trên lịch để xem ảnh lớn và nội dung. Nếu ngày có nhiều ảnh, bấm ngày để xem toàn bộ thư viện ảnh.
- Sau khi đọc ảnh OCR và xác nhận lưu thành công, ứng dụng tự sao chép ảnh nguồn, gắn với ngày đã xác nhận và đúng mã hóa đơn. Chi tiết ảnh chỉ liệt kê các món thuộc hóa đơn này.
- Ảnh thêm thủ công có mô tả riêng; cửa sổ ảnh ghi rõ danh sách bên dưới là **Các khoản chi cùng ngày**.
- Dùng nút trước/sau, **Hôm nay** hoặc ô chọn ngày để chuyển tháng, kể cả hóa đơn cũ năm 2020.

Màu ngày: xanh dưới 100.000đ, cam từ 100.000đ đến 500.000đ, đỏ trên 500.000đ. Đây là mức màu hiển thị, không thay đổi ngưỡng cảnh báo đã cài đặt.

## Chạy trên Windows

Đóng phiên ứng dụng đang chạy, cập nhật nhánh rồi dùng launcher đã cài JDK 21, JavaFX và OCR:

```bat
git fetch origin
git switch feat/trung-financial-calendar
.\run-multiline-demo.cmd
```

Ảnh và mô tả được lưu cục bộ trong `finance-photos/`, cùng thư mục làm việc với `spendings.csv`. Sao lưu cả hai nếu chuyển máy. Ảnh đã được sao chép nên không phụ thuộc ảnh nguồn còn ở chỗ cũ. Thư mục ảnh được bỏ qua bởi Git. Các khoản cũ chưa từng lưu ảnh có thể được bổ sung ảnh thủ công.

## Kiểm chứng

Các kiểm thử phải chạy trong thư mục tạm riêng, không dùng sổ chi tiêu cá nhân:

- `CalendarPhotoStoreTest`: lưu/đọc lại ảnh, đường dẫn tiếng Việt, mô tả nhiều dòng, thử lại cùng mã hóa đơn, cạnh tranh trong một tiến trình và chỉ mục hỏng.
- `FinancialCalendarUiTest <thu-muc-anh-chup> <anh-png-hoac-jpeg>`: màn hình chính thật, tổng ngày với CSV cũ, thư viện ngày, bấm ảnh trực tiếp, chi tiết đúng hóa đơn, tháng nhuận và chuyển năm, mở lại ảnh, không sửa sổ khi xem lịch.
- `CalendarReceiptPhotoUiTest <anh-png-hoac-jpeg>`: kết quả OCR được tiêm để kiểm tra giao diện xác nhận, bộ lưu CSV thật, tự lưu ảnh, liên kết mã hóa đơn và chống lưu trùng. Không phải phép đo độ chính xác OCR trên ảnh đầu vào.
- `TextEntryRealUiTest`: nhập câu, xác nhận đơn vị, lưu thật, chống trùng, lịch sử và biểu đồ. Đã cập nhật thao tác chọn đơn vị tự động và kỳ vọng định dạng tiền theo giao diện hiện hành.

Đã biên dịch Java 21 và chạy các kiểm thử JavaFX không màn hình trên Linux. Cần mở bản này trên laptop Windows trình chiếu để xác nhận kích thước hiển thị và chọn ảnh bằng hộp thoại hệ điều hành.

## Chuyển tính năng khi đang sử dụng

- Các màn hình chính của tính năng có thanh điều hướng: Trang chủ, Hóa đơn OCR, Nhập bằng câu, Thêm khoản chi, Lịch sử, Thống kê, Danh mục, Ngưỡng cảnh báo và Cảnh báo.
- Cửa sổ tính năng không khóa Trang chủ. Có thể bấm trực tiếp menu chính hoặc dùng thanh điều hướng trong màn hình đang mở.
- Chuyển tính năng giữ cửa sổ nhập hiện có cùng nội dung đang sửa. Chọn lại một tính năng sẽ đưa cửa sổ đó lên trước, tránh mở trùng. Đóng cửa sổ nhập vẫn là thao tác đóng, không phải lưu bản nháp xuống đĩa.
- Khi quay lại, lịch, lịch sử, thống kê, danh mục và cảnh báo đọc lại dữ liệu đã lưu. Hai nút OCR và Nhập bằng câu dùng cùng màu xanh dương.
- `AppNavigationUiTest` chạy trong thư mục tạm: kiểm tra 26 điều kiện về điều hướng, cửa sổ không khóa nhau, giữ nội dung, chống mở trùng và cập nhật lịch sử/biểu đồ.
