# OCR nhiều món: sửa ghép dòng và hiển thị cấu hình

Cập nhật tiếp PR #21, nền f3796ead1a4dcc8231df2df9e73f562aeb3b7d92. Chưa nghiệm thu máy Trung.

## Nguyên nhân và sửa đổi

Bộ ghép dòng trước đây so khoảng cách tâm theo chiều cao nhỏ nhất: khung tên cao 30px và khung số cao 8px có thể nằm cùng hàng nhưng bị tách. Nay dùng độ chồng theo chiều dọc và trung vị hàng; loại ghép khi hai khung chiếm cùng cột để tránh nhập hai món thành một. Quy tắc chỉ dùng tọa độ, không dựa tên ảnh hay đáp án.

Khi không có RECEIPT_OCR_PYTHON hoặc đang ép TESSERACT_PSM, kết quả hiển thị cảnh báo bộ bổ sung không chạy. Không thay dữ liệu món vì cảnh báo. Dùng run-multiline-demo.cmd để yêu cầu preflight trước demo.

## Kiểm chứng và giới hạn

- 6 kiểm tra tọa độ qua, gồm trường hợp lỗi chiều cao, 3 hàng riêng, chống nhập hàng, tên xuống dòng, thứ tự cột và khung rỗng.
- 7 kiểm tra cổng số liệu demo qua.
- 245 assertions Java qua (42 + 36 + 30 + 23 + 23 + 42 + 14 + 35), gồm 4 kiểm tra cảnh báo cấu hình mới.
- LocalReceiptOcrLifecycleTest FAIL tại `overflow process terminated` trên môi trường hiện tại, lặp lại vẫn lỗi. Không sửa hoặc bỏ kiểm tra này; cần kiểm tra kết quả Windows CI ở commit mới. Các CI thành công ở commit cũ không chứng minh commit mới đạt.
- 12 ảnh ReceiptVQA đã xác minh hash. Chạy PaddleOCR 3.3.2/Paddle 3.2.2/PaddleX 3.3.13 với model đã khóa hash; cùng một đầu ra nhận dạng/tọa độ được ghép bằng thuật toán cũ và mới, rồi parser/chọn kết quả so với cùng ứng viên Tesseract 5.3.4. Khi so, bỏ cảnh báo cấu hình mới khỏi điểm ứng viên để không làm lệch phép đo.
- CSV kèm theo: mọi trường đo ở 12 ảnh không đổi. Đây là không phát hiện hồi quy trong bộ nhỏ, **không phải tăng độ chính xác ảnh thực**. MINISTOP 00002140 vẫn 3/3 món đúng; 00000131 vẫn thiếu 1 trong 4 món; 00006284 vẫn sai ngày. Các ảnh còn cần sửa tên/danh mục cũng chưa được tuyên bố đạt hoàn toàn.
- Lưu văn bản OCR cũ/mới để truy vết. Ảnh UI trước/sau của lượt trước vẫn ở evidence/multiline-20261103; không gọi chúng là ảnh chụp của commit mới.

## Việc còn cần

Cần 2–3 ảnh hóa đơn gốc đang lỗi trên máy người dùng, ảnh màn hình kết quả, SHA và log preflight. Không thể suy từ bộ demo sang những ảnh chưa được cung cấp. Trung chạy đúng nhánh PR #21, lưu minh chứng nhận dạng, sửa nhẹ, lưu/history/statistics/mở lại trên máy trình chiếu. Main chưa chứa PR #20/#21 tại thời điểm đối chiếu; không báo hoàn thành nghiệm thu.
