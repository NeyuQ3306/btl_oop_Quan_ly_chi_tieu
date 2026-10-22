# Demo tuần 1 (khoảng 5 phút)

Dùng thư mục thử nghiệm riêng. Chạy từ gốc bằng run-team.cmd.

1. Mở “Mẫu Quyền (không lưu)”: chỉ ra 3 món, 2 danh mục, 200.000 VND. Sửa cửa hàng/ngày/tên món, thêm rồi xóa một món. Đổi tổng thành 200001, xác nhận: phải bị chặn. Trả về 200000. Nói rõ đây là mẫu chưa lưu, không phải OCR.
2. Mở “Hóa đơn (nhập tay/lưu)”, nạp mẫu UI 95.000, sửa thông tin, xác nhận lưu. Đóng và mở lịch sử: 3 khoản theo món, không có dòng tổng 95.000 thứ tư. Mở báo cáo xem Food 65.000/Education 30.000 nếu thư mục ban đầu sạch.
3. Nhập khoản tay với ghi chú `Cà phê, "ít đá"` và dòng mới; nhập NaN trước để thấy lỗi rồi nhập tiền hợp lệ và lưu. Lịch sử phải giữ nội dung.
4. Thử khoảng ngày/danh mục/từ khóa, bấm làm mới; tổng bảng và thống kê phải cùng dữ liệu lọc. Đóng hẳn app rồi chạy lại để kiểm tra dữ liệu còn.
5. Trình bày sơ đồ trong REPORT.md: UI → adapter → ReceiptService → CSV → bộ lọc → bảng/biểu đồ. Chỉ ra phần Quyền và Đại phụ trách; OCR chưa ghép.

Sau khi chạy Windows, ghi ngày/máy/JDK/kết quả và lỗi nếu có vào TEST_RESULTS.md; không ghi “đạt” trước khi thực hiện.
