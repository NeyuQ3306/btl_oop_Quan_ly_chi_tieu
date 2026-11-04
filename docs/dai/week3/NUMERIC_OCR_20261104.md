# Đọc lại ô số tiền từ ảnh — bản đang kiểm chứng

Bổ sung ứng viên OCR thứ hai: phát hiện chữ ở độ phân giải cao hơn, đọc lại các ô số sai định dạng từ chính vùng ảnh bằng Tesseract eng với nhiều cách xử lý. Chỉ nhận khi ít nhất hai lượt đọc thống nhất và không hòa phiếu; số hợp lệ, số âm, ngày/số điện thoại không được sửa bằng bước này. Không dùng nhãn/đáp án hoặc tên ảnh trong mã chạy.

Giới hạn 24 ô, ngân sách đọc số 18 giây, mỗi tiến trình tối đa 2 giây, giữ thời hạn worker 90 giây. Ứng viên ban đầu được giữ. Java kiểm tra giao thức V1/V2, base64/UTF-8, kiểm tra cân tổng và so điểm trước khi thêm cảnh báo; hòa điểm giữ ứng viên trước. Parser không coi dòng Tổng số lượng bị mất chữ là món.

Checkpoint: 282 assertions Java và 15 kiểm tra Python (8 đọc số +7 cổng số liệu) qua. Lượt native 17 ảnh đang chạy; chưa công bố tăng độ chính xác, chưa xác nhận laptop Trung. Không merge/chốt nghiệm thu theo checkpoint này. Phần minh chứng và số liệu sẽ được cập nhật sau khi đo hoàn tất.
