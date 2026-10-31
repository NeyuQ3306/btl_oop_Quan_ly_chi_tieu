# Trạng thái bàn giao video — cập nhật 31/10/2026

Trung yêu cầu dùng **kịch bản + ảnh demo cuối, không cần video**. Không có MP4 và không ghi video đã hoàn thành. Kế hoạch cũ dưới đây chỉ lưu tham khảo, không còn là việc Trung đang thực hiện. Nếu nhóm có tiêu chí video bắt buộc, Quyền xác nhận thay đổi trước chốt chung. Minh chứng mới: [demo máy 2](evidence/machine2-20261031/README.md).

---

# Kịch bản video dự phòng của Trung

Đây là kế hoạch quay, **chưa có video ứng dụng thật**. Không lấy video slide hoặc ảnh CI ghép lại để gọi là demo laptop.

## Chuẩn bị
App1d35c3f, ảnh3chính+1dựphòng sẵn trên ổ đĩa; JDK/JavaFX/Tesseract/Python/model đã cài. Ghi gitSHA, môi trường, N/T ban đầu; dùng dữ liệu demo riêng. Đóng thông báo riêng tư, chỉ ghi cửa sổ app và terminal liên quan.

| Cảnh | Thao tác | Lời dẫn ngắn | Kết quả cần thấy |
| --- | --- | --- | --- |
| 1 | Menu và lịch sử baseline | Đây là dữ liệu ban đầu trước khi lưu | N dòng/T VND |
| 2 | Hako đọc → kiểm tra → lưu | OCR tạo bản nháp, cần xác nhận | +1 dòng/+15000 |
| 3 | MINISTOP sửa cửa hàng rồi lưu | Tên cửa hàng còn sai, ba món phải khớp | Lũy kế+4/+38000 |
| 4 | Co.op sửa DASANI, giữ SL6/26400 | Thành tiền cả dòng đã gồm số lượng | Lũy kế+5/+64400Food |
| 5 | Bỏ lọc lịch sử/thống kê | Cùng nguồn và bộ lọc cho cùng tổng | N+5/T+64400 |
| 6 | Đóng toàn bộ, launcher mới, mở lại | Dữ liệu đã được lưu vào CSV | Số dòng/tổng giữ nguyên |
| 7 tùy thời lượng | Mẫu95000, thử95001 rồi sửa | Chặn lệch tổng, có hai danh mục | +3/+95000, Food65000/Edu30000 |

Quay đủ thao tác thật trước khi cắt. Nếu cắt đoạn chờ OCR thì ghi rõ đã lược thời gian chờ, giữ bản gốc. Đo thời gian từ log riêng nếu cần, không lấy thời lượng video đã cắt làm thời gian OCR.

Gợi ý tên: Trung_demo_app_1d35c3f_YYYYMMDD.mp4. Ghi ngày, người chạy, SHA, baseline, kết quả thực tế và các đoạn đã cắt trong README cạnh video. Nếu video lớn, nhóm chọn nơi lưu có quyền truy cập cho reviewer và đưa liên kết; không tự tạo quyền công khai cho hóa đơn riêng.

