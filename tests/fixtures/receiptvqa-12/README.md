# ReceiptVQA-12 — bộ ảnh đánh giá của Đại

12 ảnh hóa đơn VND khác nhau, 19 dòng món; chọn và đọc trực tiếp từ ảnh trước khi chạy OCR. Không phải ảnh tạo, không phải 12 biến thể của cùng hóa đơn. Đây là tập đánh giá mới đối với parser 094f724, chưa dùng để chỉnh parser; không đổi parser sau khi xem kết quả trong lần bàn giao này.

## Nguồn và giấy phép

- ReceiptVQA / LiGT, Thanh-Phong Le, Trung Le Chi Phan, Nghia Hieu Nguyen, Kiet Van Nguyen (2025).
- Nguồn chính thức: https://github.com/phong-lt/LiGT_VQA
- DOI: https://doi.org/10.1007/s10032-025-00515-z
- Thư mục tác giả: https://drive.google.com/drive/folders/1mWTKRWm0FDmw1I200ixIjFzg3ij7wcy-
- Tệp tác giả rotated_images.zip: https://drive.google.com/file/d/1neyVdo9Lp1yTvLjqm1dG8oiszy-eE27M/view
- Giấy phép ảnh: **CC BY-NC-SA 4.0**, https://creativecommons.org/licenses/by-nc-sa/4.0/ ; dùng nghiên cứu phi thương mại, ghi công và giữ giấy phép khi phân phối lại. Đáp án bổ sung và bản tuyển chọn này cũng CC BY-NC-SA 4.0. Giấy phép MIT của mã nguồn dự án không thay thế giấy phép dữ liệu.
- Ảnh giữ nguyên byte trong bản rotated_images do tác giả cung cấp; không khẳng định đây là ảnh camera nguyên thủy chưa xử lý.
- Manifest lưu tên thành viên ZIP, vị trí byte và SHA256 ảnh/đáp án. Không chứa ảnh riêng của Đại/Trung, tài khoản hay dữ liệu ngân hàng của nhóm.

## Cách chọn và đọc đáp án

Chọn thuận tiện trong 44 ảnh đầu tiên giải nén được của ZIP, dựa trên khả năng đọc cửa hàng/ngày/tổng và tất cả món, trước khi xem OCR. Có 6 nhóm cửa hàng (Năm Oánh, VinCommerce, MINISTOP, Co.op, Hako, Phúc Long); nhiều ảnh cùng chuỗi, không đại diện thị trường. 00008788 bị loại vì ngày bị mất nét, các ảnh biên lai ngân hàng/không đủ chi tiết món không được tính. Không lựa chọn theo điểm OCR.

Đáp án do **Codex đọc ảnh**, chưa có người thứ hai duyệt độc lập. Cần Quyền/Trung xem lại ảnh và đáp án khi nghiệm thu; không ghi “đã gán nhãn bởi hai người”. Rà soát lần hai sửa dấu tên cửa hàng 00000131 thành “NĂM OÁNH”; không sửa đáp án theo đầu ra OCR.

- Giữ tên in trên ảnh, gồm tên viết tắt/không dấu; chỉ nối dòng tên món, không đưa mã vạch, đơn giá, STT vào tên.
- merchant chọn dòng tên thương hiệu/cửa hàng đọc được: VinCommerce; Saigon Co.op; PHUC LONG; không nối địa chỉ. So sánh chuỗi chính xác, chưa dùng bí danh; cách viết khác vẫn tính sai.
- Ngày ISO; tiền VND nguyên. 8,900.00 là 8900 VND; .00 không làm biến thành ngoại tệ. Số lượng theo cột SL; amountVnd là **thành tiền cả dòng**.
- Danh mục do người gán nhãn chọn theo ý nghĩa món, vì không in trên hóa đơn: đồ ăn/đồ uống Food; núm bình sữa và bàn chải Shopping. Không lấy gợi ý KeywordClassifier làm đáp án.
- 00008251: tổng phải trả 55000, không lấy khoản NOW 51700 hay hoa hồng 3300.
- 00005659: 6 chai, thành tiền 26400, không nhân 6 thêm lần nữa.
- 00002546/00005659: giá dòng đã gồm thuế; không cộng lại VAT.
- Đã kiểm tra tổng các dòng bằng tổng hóa đơn cho 12 đáp án.

## Chuẩn bị ảnh

Từ gốc repo, Python 3 chỉ dùng thư viện chuẩn:

~~~powershell
python .\tests\prepare-receiptvqa.py .\build\receiptvqa-12
~~~

Tải khoảng 20 MB đầu của ZIP công khai 4 GB; chỉ ghi 12 ảnh cần dùng sau khi kiểm tra SHA256. Nếu bố cục ZIP đổi hoặc thiếu mạng/hash khác, dừng; không dùng ảnh thay thế dưới cùng đáp án. Thư mục đầu ra phải chưa tồn tại. Có thể dùng thư mục photos trong ZIP bàn giao thay cho tải mạng.

Sau khi runner Windows biên dịch:

~~~powershell
.\tests\run-dai-windows.ps1
java -cp .\build\dai-windows\classes DaiOcrBatchReport .\build\receiptvqa-12 .\build\dai-eval-run1
~~~

Đầu ra accuracy.csv, fields.tsv, warnings.tsv, image-hashes.tsv, COMPLETE.txt. Chỉ dùng bộ có COMPLETE. Thư mục output mới cho mỗi lần chạy; không ghi đè lần cũ. Chi tiết để cục bộ vì có thể chứa nội dung ngoài trường cần đánh giá.

field_corrections là số trường cần sửa tại dòng cùng vị trí; add_rows/delete_rows đếm dòng thiếu/thừa riêng. Không gọi đây là số click tối thiểu. Số trường của món thêm mới = 4 × add_rows; không cộng trùng vào field_corrections.

Đọc kết quả và giới hạn tại docs/dai/week2/REVIEW_20261025.md. CI và lần đo Linux này không thay thế hai laptop cùng SHA. Quyền quyết định SHA bản tích hợp; Quyền/Trung chạy lại bộ ảnh trên đúng SHA đó.
