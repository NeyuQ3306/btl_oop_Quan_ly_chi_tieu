# Sửa thông báo validation cũ

Ảnh kiểm thử laptop 2 trên e38c8f2 ngày 26/10: sửa tổng 70001 thành 70000 làm dòng tổng báo khớp nhưng status vẫn báo khác tổng.

Thay đổi: theo dõi thông báo validation của lần xác nhận trước. Khi sửa tổng, cửa hàng, ngày, tên món, số lượng, thành tiền, danh mục hoặc thêm/xóa món, thay thông báo cũ bằng lời nhắc xác nhận lại. Lần lưu tiếp vẫn validate đầy đủ. Không xóa cảnh báo OCR hay kết quả lưu; giữ cơ chế khóa và retry cùng yêu cầu.

Bổ sung 6 assertions trong TrungWeek2OcrUiTest: xóa status lỗi sau sửa, không tự ghi CSV, validate lại nếu vẫn sai, sửa cửa hàng cũng xóa status validation, không bỏ qua validation, giữ thông tin lỗi OCR khi sửa.

Đã rà soát diff. Môi trường biên tập chỉ có JDK 17 và không có JavaFX nên chưa chạy test JavaFX tại đây; cần CI JDK21/JavaFX21 hoặc tests/run-trung-week2.cmd. 424 PASS trước đó thuộc source e38c8f2, không phải kết quả của bản sửa này.

Kiểm tra lại: nhập tổng lệch, xác nhận thấy lỗi; sửa tổng đúng, status cũ phải hết trước khi bấm lưu; lưu thành công và lịch sử không trùng. Không cần chạy lại toàn bộ lượt kiểm thử thủ công đã hoàn tất.

Người dùng đã xác nhận đóng toàn bộ app và chạy lại run-team.cmd; ảnh 114654 giữ đúng 2 giao dịch / 70000 VND. Các ảnh 26/10 cũng xác nhận hiển thị 1920x1080 Scale125%, reset form, lịch sử, thống kê 55000 Ăn uống + 15000 Học tập, lọc Học tập và kết quả rỗng. Ảnh hủy OCR có thông báo đã hủy và sửa được tên; việc giữ ngày/cảnh báo từ bản trước chưa được người dùng giải thích, không kết luận đầy đủ về giữ nguyên draft từ ảnh đó.
