# Sửa nhãn biểu đồ báo cáo — 23/10/2026

Quyền cung cấp ảnh sau khi đóng/mở app tại 1c8a422: lịch sử vẫn 9 giao dịch, tổng 200000 VND. Báo cáo cùng tổng và phân loại Food 95000, Education 30000, Bills 50000, Other 25000. Phần lưu/mở lại và thống kê số tiền khớp dữ liệu; không gọi ảnh tổng hợp là nghiệm thu chất lượng ảnh thật.

Ảnh báo cáo có nhãn quanh lát cắt bị chồng ở góc trái phía trên. FinancialReport bật nhãn quanh lát cắt đồng thời có chú giải và TextArea chi tiết. Tắt nhãn quanh lát cắt để bỏ phần trùng lặp khó đọc; giữ tiêu đề, chú giải màu, biểu đồ và bảng số tiền chính xác. Không thay bộ lọc, phép tính, dữ liệu CSV hoặc luồng OCR.

Kiểm chứng: bộ TrungWeek1UiTest đang mở FinancialReport thật, kiểm tra số tiền các danh mục và chụp 04-report-october.png / 09-report-real.png. Workflow tích hợp giữ thêm các PNG sẵn có trong artifact để xem kết quả. Kết quả CI của commit sửa được cập nhật tại PR #8; không gán kết quả 363 PASS của 1c8a422 cho commit sửa trước khi CI chạy xong.

Sau khi có bản sửa: Quyền chỉ cần đóng app, chuyển đúng SHA mới, mở lại và kiểm tra màn hình báo cáo ở kích thước hiện tại/thu nhỏ. Không cần tạo/lưu thêm hóa đơn hoặc chạy lại toàn bộ test laptop chỉ để kiểm tra chữ. Giữ nguyên minh chứng laptop 363 PASS và thử thủ công dữ liệu tại 1c8a422.

Giới hạn: đây là sửa cách hiển thị nhãn. Việc chọn ảnh thật, thêm/xóa món và nghiệm thu bản tuần 2 trên hai máy vẫn cần ghi riêng.
