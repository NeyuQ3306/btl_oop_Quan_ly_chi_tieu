# Công việc còn lại tuần 2 — cập nhật 26/10/2026

## Bản chung
Code mới: **e38c8f2f6e2fef785ddc9b11c34f38404448b2f0** (PR #9 đã merge vào PR #8). CI tích hợp 40283994617 và 40283998943 đều PASS 800/2500 ms. PR #8 tiếp tục Draft, không merge main. Commit hồ sơ sau code này không làm thay đổi phiên bản cần chạy.

## Quyền
- Đã review PR #6/#9, tích hợp OCR mới, kiểm tra CI và công bố hồ sơ máy 1 trên SHA cũ 34f0088.
- Chạy runner trên SHA code mới một lần; kiểm tra các ca bị ảnh hưởng bên dưới, giữ log và ảnh theo SHA mới.
- Tổng hợp hồ sơ hai máy, điều phối người thứ hai duyệt đủ đáp án và kết quả ảnh mới; review cuối trước quyết định chốt tuần 2.

## Trung
- Đã có log 387 kiểm tra và 8 ảnh trên 34f0088; hồ sơ đã được APPROVE trong phạm vi bàn giao và đưa sang nhánh tích hợp.
- Bổ sung ảnh Display Scale/độ phân giải; xác nhận đóng hẳn tiến trình rồi mở lại, kèm ảnh kết quả.
- Chạy runner, luồng OCR/sửa/lưu và batch đủ 12 ảnh trên SHA mới giống Quyền; lưu COMPLETE, kết quả trước sửa, phiên bản OCR, PSM/ngôn ngữ và hash.
- Kiểm tra status lỗi lần lưu trước còn khi sửa tổng khớp; rà thông báo ảnh hỏng dài/lẫn tiếng Anh và ghi kết quả/lỗi cần sửa.

## Đại
- PR #9 đã tích hợp; bộ ảnh dùng phát triển chưa phải holdout. Windows CI hiện đúng tổng 10/12, ngày 10/12, cửa hàng 2/12, món đủ trường 4/19; Linux ghi riêng.
- Điều tra hai ca Windows còn sai tổng 00001878/00002140 và món thiếu/thừa/tên sai; đo trước/sau cùng môi trường, không đổi đáp án theo OCR.
- Phối hợp người thứ hai duyệt đầy đủ 12 ảnh/19 dòng; ghi bất đồng và cách giải quyết. Bổ sung vài ảnh rõ, hợp lệ chưa dùng chỉnh parser để đánh giá độc lập.
- Nếu sửa code tiếp, bàn giao PR/CI/hash và các ca bị ảnh hưởng; Quyền công bố SHA mới, không tự lấy kết quả cũ xác nhận bản mới.

## Các ca chạy lại trên cả hai laptop
1. Runner chung trên cùng SHA mới, lưu mã thoát và đủ thư mục evidence. Không gán log 387 cũ cho bản mới.
2. OCR Hako trước sửa; thử hủy khi đọc nhiều lượt rồi chọn lại ảnh; xác nhận dữ liệu đang nhập không bị kết quả cũ ghi đè.
3. Tổng lệch bị chặn; sửa khớp, kiểm tra cảnh báo, dòng status và hộp xác nhận; không bịa giá để cân tổng.
4. Thêm/xóa/sửa món, ca mẫu SL=0.5 và hai danh mục; xác nhận lưu, khóa lưu lặp, không nhân thành tiền hoặc thêm dòng tổng.
5. Lịch sử/thống kê đúng mức tăng; đóng toàn bộ app, mở tiến trình mới và chụp ảnh số dòng/tổng/danh mục.
6. Hủy chọn tệp, ảnh hỏng, vẫn nhập tay được; dữ liệu đã lưu không mất. Ghi Scale/độ phân giải/cỡ cửa sổ.
7. Batch Windows đủ 12 ảnh; ghi TESSERACT_PSM (trống để tự động), JDK/Tesseract/ngôn ngữ; chỉ dùng kết quả có COMPLETE.txt. So sánh riêng từng môi trường.

Không nhập lại ca cũ vào dữ liệu cá nhân để tạo ảnh; dùng dữ liệu thử có sao lưu và ghi mốc trước/sau. ZIP cũ vẫn giữ để truy vết.

## Điều kiện chốt
Hai biên bản trên cùng bản code mới, đủ log/ảnh, giải quyết lỗi ảnh hưởng dữ liệu, duyệt đáp án độc lập và kết luận phạm vi OCR trung thực. Chưa có căn cứ gọi OCR tự động chính xác trên ảnh mới. Word/slide bản cuối thực hiện sau khi chức năng và giao diện ổn định, đồng bộ ảnh bản cuối; không yêu cầu làm lại ngay tuần 2.
