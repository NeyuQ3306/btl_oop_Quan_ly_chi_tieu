# Bổ sung kiểm chứng sau bàn giao UI

Đã đọc PR #10 và #11, source/test/runner và log run 40368213371. Job 800 ms PASS 327 assertions (156 + 137 + 34), thêm model contract và JVM restart. Job 2500 ms dừng ở clean-checkout trước khi chạy test; không phải một ca UI thất bại. Log đầy đủ đã lưu tại evidence/20261027; source CI là merge thử 15e380cf841eb2de79a52cd1ef53bd2c7c392889, head 5efbc29 và base daed5d2.

Áp dụng đúng quy tắc bảo toàn byte evidence từ PR #10 của Đại: docs/**/evidence/** -text. Không bỏ clean-checkout guard và không sửa byte log cũ. Workflow thêm .gitattributes vào đường dẫn trigger và in file dirty khi lỗi.

Bổ sung 5 assertions quanh hủy OCR: fixture có cửa hàng/ngày/cảnh báo/ba món; snapshot toàn bộ cửa hàng, ngày, text ngày, tổng, cảnh báo và 4 ô mỗi món trước/sau hủy; không ghi CSV; sửa được tên sau hủy. Snapshot đọc TextField/ComboBox thật của TableCell, không so sánh tham chiếu Row. Engine bị interrupt rồi trả kết quả muộn: kết quả không được ghi đè draft. Dòng PASS snapshot riêng trong log. Cần CI mới xác nhận 39 checks UI; chưa gán kết quả của 34 checks cũ cho bài kiểm tra mới.

Minh chứng tự động không thay thế kiểm tra thủ công trên laptop: nhập bản nháp với cửa hàng/ngày/tổng và đủ tên/số lượng/thành tiền/danh mục; chụp trước; chọn ảnh, hủy khi OCR đang chạy; chụp sau và đối chiếu mọi trường, cảnh báo, không có giao dịch mới. Nếu OCR xong quá nhanh, không gọi đó là ca hủy OCR; dùng test engine có trì hoãn để xác nhận tự động. Không xóa dữ liệu người dùng hoặc buộc chạy lại toàn bộ benchmark ảnh thật.

PR #10 đã chứa bản sửa status tương đương; Quyền cần tránh ghép trùng và giữ bổ sung kiểm thử/minh chứng khi tích hợp. Chưa merge main, chưa chốt độ chính xác ảnh thật hoặc hai laptop trên cùng SHA cuối. Log CI được đưa vào hồ sơ, nhưng log thô trên laptop sau sửa vẫn chưa được người dùng gửi.

## Kết quả CI đã xác nhận

[Run 40369741880](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40369741880) PASS cả 800 và 2500 ms. Head 93c1596dba4703c11d71c125613bcd701900d38b; checkout merge thử e10ce8d3fa730048244bb6e0b5d03c5032be386a vào base daed5d2. Mỗi job: 156 + 137 + 39 = 332 assertions, thêm model contract/JVM restart. Có dòng PASS cancel draft snapshot: all control/item values preserved; late output ignored; no CSV. Đã đọc cả hai log, lưu nguyên văn do GitHub trả về tại evidence/20261027/ci-40369741880-800-pass.log và ci-40369741880-2500-pass.log. Đây là log CI thực tế sau bản sửa, không phải log laptop hay benchmark ảnh thật. Các đoạn 'cần CI/chưa PASS' phía trên mô tả lúc chuẩn bị thay đổi; kết quả hiện tại được thay bằng mục này.
