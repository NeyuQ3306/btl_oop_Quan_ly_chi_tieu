# Nội dung OCR để ghép báo cáo và tập vấn đáp

Bản nháp nội dung tuần3, dựa trên module đã tích hợp; chưa phải báo cáo Word/slide cuối.

## Luồng thực tế
ReceiptExtractor là interface đọc ảnh và trả ReceiptDraft. TesseractReceiptExtractor gọi Tesseract, chuẩn bị ảnh/đọc các lượt và dùng ReceiptTextParser tách cửa hàng, ngày, tổng và món. KeywordClassifier gợi ý danh mục. OCR không ghi CSV; UI hiển thị cho người dùng sửa và xác nhận, module lưu kiểm tra dữ liệu trước khi ghi.

Khi cấu hình RECEIPT_OCR_PYTHON, LocalReceiptOcr gọi worker Python PP-OCRv5 cục bộ. Tesseract vẫn tạo bản nháp trước. Bộ chọn chỉ xét bản bổ sung có các món đủ số lượng/thành tiền, tổng món bằng tổng hóa đơn và điểm cao hơn. Đây là kiểm tra nhất quán, không chứng minh OCR đúng chữ hay đúng giá so với ảnh.

## Các câu hỏi cần giải thích
**Vì sao dùng interface?** UI dùng hợp đồng trích xuất thay vì phụ thuộc mọi chi tiết tiến trình OCR. Có thể cung cấp engine giả lập để kiểm thử luồng lỗi; kết quả đó không được coi là độ đúng ảnh thật.

**Vì sao thiếu dữ liệu không gán0/ngày hôm nay?** 0 là giá trị có nghĩa, khác chưa đọc được. Để thiếu và cảnh báo giúp người dùng sửa theo ảnh.

**Tại sao không lưu ngay sau OCR?** Nhận dạng vẫn có lỗi. Xác nhận của người dùng và kiểm tra dữ liệu thuộc đường lưu; OCR chỉ tạo bản nháp.

**Thành tiền khác đơn giá thế nào?** lineAmountVnd là tiền cả dòng. Ví dụ SL6, đơn giá4400, thành tiền26400; không nhân26400 với6 lần nữa.

**Tổng món khớp tổng có bảo đảm đúng không?** Không. Hai lỗi có thể bù nhau; tên và danh mục có thể sai dù phép cộng đúng.

**Có dùng LLM/cloud nhận ảnh không?** Không. Tesseract và PP-OCRv5 chạy cục bộ; cài đặt cần tải thư viện/model trước, inference dùng model đã chuẩn bị.

**Thiếu Python/model thì sao?** Giữ bản nháp Tesseract cùng thông báo. Thời hạn, giới hạn output và hủy tiến trình giúp kiểm soát tác vụ. UI cho sửa tay; không suy ra rằng mọi laptop đã được nghiệm thu từ CI.

**Phân loại có học từ người dùng không?** Hiện là gợi ý theo từ khóa, không có bước huấn luyện từ dữ liệu người dùng. Tên viết tắt có thể rơi vào Other; người dùng chọn lại.

**7/19 thể hiện điều gì?** Món đúng đủ các trường được chấm trên bộ12 Windows đã dùng phát triển. Không phải tỷ lệ chính xác với mọi hóa đơn; demo4 được chọn để trình bày cả thành công và sửa lỗi.

**Giới hạn bố cục?** Tên và tiền nằm ở các dòng khác nhau, ảnh mờ/nghiêng, mã hàng và tên viết tắt gây khó. VAT/phí/giảm giá chưa được tự phân bổ an toàn; cần đối chiếu và sửa trước lưu.

## Phần đóng góp của Đại
Module OCR/tách thông tin, phân loại từ khóa, chuẩn bị ảnh/đáp án có nguồn, công cụ đo và hồ sơ giới hạn. JavaFX và luồng sử dụng do Trung phụ trách; model/lưu CSV/tích hợp do Quyền phụ trách. Kiểm thử máy thật là Quyền và Trung.

Trước khi ghép báo cáo cuối: cập nhật SHA chung và ảnh giao diện cuối; giữ nguồn MIT của dự án và CC BY-NC-SA4.0 của ReceiptVQA; không ghi OCR đạt100% hoặc nghiệm thu máy thật khi chưa có bằng chứng.
