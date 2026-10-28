# Cải thiện độ chính xác OCR — 26/10/2026

Bản tiếp theo của PR #9, dựa trên c33213adffcf093fede9c201b998f22ea42e58e4. Mục tiêu là sửa chất lượng nhận diện thực tế theo phản hồi 1/19 dòng món, 4/12 tổng tiền.

## Thay đổi

- Tự động thử ảnh gốc PSM 4, ảnh chuẩn hóa PSM 6 và ảnh gốc PSM 6. Chọn bản nháp theo mức đầy đủ dữ liệu và phép cộng tiền món; không truy cập đáp án, tên file ảnh hay danh sách sản phẩm mẫu.
- Xử lý ảnh hoàn toàn cục bộ bằng Java: tìm vùng giấy, chuẩn hóa độ sáng, chỉnh nghiêng nhỏ và thêm viền. Không sửa ảnh người dùng. File tạm được xóa sau khi OCR, có giới hạn kích thước và hỗ trợ hủy.
- Dùng tọa độ dòng/độ tin cậy TSV để lọc nhiễu ngắn ở rìa dòng; giữ chữ số và ký hiệu tiền tệ.
- Đọc bảng có đơn giá trước số lượng, mã vạch/tên món trên dòng riêng, tiền nguyên VND in dạng 12,800.00, dòng VAT kèm số lượng và tên món có topping xuống dòng. Không dùng tổng giảm giá hoặc tổng số lượng làm tổng thanh toán.
- Ưu tiên ngày có nhãn/thời gian thay vì chuỗi giống ngày trong địa chỉ. Thêm từ khóa danh mục chung cho đồ uống, bánh kẹp, kẹo, trái cây và đồ vệ sinh cá nhân.
- Nếu suy số lượng 1 từ nét dọc OCR và đơn giá bằng thành tiền, hoặc dùng cộng tiền hàng thay tổng chưa có VAT, phải hiện cảnh báo để người dùng xác nhận. Khi các lượt OCR đọc tổng khác nhau cũng hiện cảnh báo. Không tự lưu hóa đơn.

## Kết quả Linux, giữ nguyên cách chấm và đáp án

Cùng 12 ảnh / 19 dòng món ReceiptVQA, Tesseract 5.3.4 vie+eng đang có, JDK 21.0.12. Không cần cài mô hình mới, Python hoặc OpenCV để chạy ứng dụng.

| Chỉ số | PR #9 trước lần này | Sau sửa |
|---|---:|---:|
| Tổng tiền đúng | 4/12 | 12/12 |
| Dòng món khớp đầy đủ tên + số lượng + tiền + danh mục | 1/19 | 7/19 |
| Ngày đúng | 8/12 | 11/12 |
| Tên cửa hàng đúng nguyên văn | 3/12 | 2/12 |
| Trường phải sửa | 49 | 32 |
| Dòng còn thiếu phải thêm | 9 | 4 |
| Dòng thừa phải xóa | 2 | 0 |

Bộ này đã dùng phát triển nên không phải tập kiểm chứng độc lập. Không đổi đáp án, không bỏ ảnh khó, không chấm gần đúng để tăng điểm. Tên cửa hàng giảm một ca và nhiều tên món còn sai dấu/chữ; 12/12 tổng tiền trên bộ này KHÔNG bảo đảm đúng trên ảnh mới. Cần bổ sung tập ảnh chưa dùng chỉnh mã và người kiểm tra đáp án độc lập trước khi kết luận chất lượng triển khai.

## Kiểm thử và tái lập

Thêm ReceiptOcrAccuracyTest với 26 kiểm tra: đảo cột, barcode/VAT, tiền lẻ không hợp lệ, ngoại tệ, ngày, topping, cảnh báo suy luận, xử lý ảnh giữ nguyên bản gốc và hủy. Các bộ parser cũ tiếp tục PASS. Kiểm thử JavaFX headless của Trung PASS, gồm 28 kiểm tra UI tuần 2.

Windows: tests/run-quyen-week2.cmd chạy cả bộ kiểm thử mới. Workflow dai-review-fixes.yml chạy ở hai độ trễ lưu 800/2500 ms và đo lại đúng 12 ảnh ở job 800. Xem kết quả CI và bảng Windows cập nhật trong mô tả PR #9; không lấy số Linux thay cho Windows.

Chạy bộ đo từ thư mục repo sau khi biên dịch:

~~~text
java -cp build/classes DaiOcrBatchReport <thu-muc-12-anh-va-dap-an> <thu-muc-ket-qua-moi>
~~~

Để dùng chế độ tự động, bỏ biến TESSERACT_PSM. Nếu đặt TESSERACT_PSM=4/6/11 thì ứng dụng giữ chế độ một lượt do người dùng yêu cầu. TESSERACT_CMD vẫn trỏ tới tesseract.exe đã cài. Mỗi lượt có giới hạn 20 giây; tối đa ba lượt cộng thời gian chuẩn hóa ảnh, vì vậy sẽ chậm hơn bản một lượt. Các constructor cấu hình dùng trong kiểm thử vẫn chạy một lượt.

Bằng chứng Linux: evidence/accuracy-20261026. PR #9 vẫn vào nhánh tích hợp của Quyền. Chưa thay thế yêu cầu thử DPI/restart/screenshot trên hai laptop thật, kiểm tra đáp án độc lập và chốt commit tích hợp chung.
