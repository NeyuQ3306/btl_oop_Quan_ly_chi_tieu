# Giao diện tiếng Việt — 23/10/2026

Tên ứng dụng: **Quản lý chi tiêu**. Việt hóa menu chính, nhập khoản chi, quản lý/thêm danh mục, đặt ngưỡng, cảnh báo và các nút xác nhận/hủy. Dùng ngôn ngữ vi-VN cho lịch ngày; giữ đơn vị VND.

Danh mục chuẩn hiển thị: Food → Ăn uống; Transportation → Đi lại; Entertainment → Giải trí; Shopping → Mua sắm; Bills → Hóa đơn sinh hoạt; Healthcare → Sức khỏe; Education → Học tập; Other → Khác. Áp dụng ở danh sách chọn, form hóa đơn, lịch sử/xuất kết quả, chú giải/bảng báo cáo và hộp xác nhận lưu. Danh mục do người dùng tự đặt giữ nguyên tên.

**Không đổi khóa danh mục hoặc di trú dữ liệu.** Chọn Ăn uống vẫn lưu khóa Food tương thích lịch sử/OCR; lọc vẫn so khóa chính xác và tìm kiếm thêm tên tiếng Việt hiển thị. categories.txt và schema CSV không sửa. Không tự dịch tên món, cửa hàng hoặc ghi chú do người dùng nhập/OCR trích xuất.

Bộ kiểm thử hồi quy giữ các kỳ vọng dữ liệu Food/Education; chỉ sửa các kỳ vọng chữ hiển thị/tên cửa sổ đã Việt hóa. VietnameseUiTest dùng điều khiển thật để kiểm tra menu, hiển thị danh mục Việt nhưng giữ khóa cũ, tìm kiếm Việt và kết quả nút xác nhận. CI lưu ảnh menu-tieng-viet.png cùng ảnh báo cáo/lịch sử sẵn có. Kết quả chạy đúng commit được cập nhật ở PR #8.

Phần giao diện này không chốt nghiệm thu ảnh thật/hai máy của tuần 2. Hộp chọn tệp thuộc Windows có thể theo ngôn ngữ hệ điều hành. Nhãn riêng do người dùng đặt và văn bản hóa đơn giữ nguyên để tránh làm sai chứng từ.
