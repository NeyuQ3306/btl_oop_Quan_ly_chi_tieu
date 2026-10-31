# Đại cập nhật báo cáo theo review ngày 31/10/2026

## Hai yêu cầu đã xử lý

1. Sửa mục 4.1 và Phụ lục A3 trong Word/PDF/Markdown: tách rõ ba ảnh chính với trường hợp lưu thêm ảnh dự phòng. Câu sửa hai tên MINISTOP chỉ áp dụng khi dùng cả bốn ảnh.
2. Đồng bộ nhánh PR #16 với main `d2abaca18bfb78440e4de9647186ec2b75dac9a3` sau PR #17. Giữ hồ sơ chốt app, phân công và minh chứng của Quyền; giữ bàn giao OCR cũ tại [OCR_HANDOFF_HISTORY.md](OCR_HANDOFF_HISTORY.md).

SHA ứng dụng vẫn là `1d35c3fb6c8e01fc773db794862cba99b5daacf8`. Main d2abaca cập nhật hồ sơ sau chốt app; không gắn số đo OCR vào một lượt chạy mới. Nguồn: [biên bản chốt app](../../quyen/week3/APP_FREEZE_20261029.md), [CSV](evidence/final-20261030/dai-real-local/accuracy.csv), [chi tiết trường](evidence/final-20261030/dai-real-local/fields.tsv).

## Kịch bản chính và dự phòng

Dùng bản sao ứng dụng và CSV thử riêng. Ghi SHA, môi trường, số dòng và tổng baseline. Chuẩn bị OCR bổ sung theo hướng dẫn repo; nếu chỉ có Tesseract, không dùng số đo dưới đây làm đầu ra bắt buộc.

| Vai trò | Ảnh | Sửa theo lượt CI đã lưu | Số dòng sau xác nhận | Tiền tăng |
| --- | --- | --- | --- | --- |
| Chính 1 | 00003116 Hako | Không có trường sai trong phép đo; vẫn kiểm tra cảnh báo | 1 | 15000 VND |
| Chính 2 | 00002140 MINISTOP | Cửa hàng; CP heo đã là Food | 3 | 23000 VND |
| Chính 3 | 00005659 Co.op | Tên DASANI; đã có SL6, thành tiền26400, không thêm dòng | 1 | 26400 VND |
| Dự phòng | 00002906 MINISTOP | Cửa hàng | 1 | 26000 VND |

Sau **ba ảnh chính**, tăng **5 dòng/64400 VND Food** so với baseline. Kiểm tra lịch sử/thống kê với cùng bộ lọc, đóng toàn bộ ứng dụng rồi mở lại; dữ liệu phải còn mà không nhập lại ảnh.

Ảnh dự phòng **không bắt buộc chạy**. Nếu chạy mở rộng và lưu thêm 00002906 sau ba ảnh chính, tăng thêm **1 dòng/26000 VND**; cộng dồn cả bốn là **6 dòng/90400 VND Food**. Nếu dùng dự phòng thay một ảnh chính, tính lại số dòng và tiền theo các ảnh thực lưu, không dùng hai tổng trên. Nhập lại cùng ảnh với ID mới có thể tạo giao dịch trùng.

Nếu CSV có sẵn dữ liệu, các số trên là **mức tăng**, không phải tổng tuyệt đối. Bộ lọc phải bao gồm ngày các hóa đơn (11/10/2022, 09/05/2023, 07/01/2023; dự phòng 26/12/2022). Số lượng DASANI 6 nằm trong một dòng, không phải sáu dòng chi tiêu. Đối chiếu ảnh gốc, ghi mọi sai khác thực tế trước khi xác nhận.

## Độ đúng OCR trước sửa

| Tập | Món đủ trường | Tổng/ngày | Cửa hàng | Sửa trường | Thêm/xóa dòng |
| --- | --- | --- | --- | --- | --- |
| Ba ảnh chính, tổng hợp từ CSV bốn ảnh | 4/5 | 3/3 | 2/3 | 2 | 0/0 |
| Cả bốn ảnh trong phép đo CI | 5/6 | 4/4 | 2/4 | 3 | 0/0 |

Hàng ba ảnh là tổng hợp các dòng tương ứng trong CSV hiện có, không phải một phép đo mới. Hai trường cần sửa ở ba ảnh chính là cửa hàng 00002140 và tên DASANI; trường thứ ba của bộ bốn là cửa hàng 00002906. Tiền sau sửa/lưu không phải thước đo độ đúng OCR. Bộ 12 ảnh phát triển vẫn đạt 8/19 món; không so trực tiếp với 4/5 hay 5/6.

## Phạm vi hoàn tất

Báo cáo 1.2 giữ phần kỹ thuật ba tuần, nguồn số liệu và ảnh CI đã ghi rõ điều kiện; cập nhật đồng nhất Word/PDF/Markdown. Đây là chỉnh sửa tài liệu dựa trên minh chứng hiện có, không báo đã chạy lại OCR hoặc nghiệm thu laptop. Trung tiếp tục slide/video và ảnh demo cuối; Quyền/Trung chạy demo ngắn trên bản chốt; cả nhóm diễn tập, Quyền review và chốt bộ nộp. Không làm lại toàn bộ nghiệm thu tuần 2.
