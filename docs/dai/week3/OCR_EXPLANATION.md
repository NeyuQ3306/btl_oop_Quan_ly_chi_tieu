# Nội dung OCR để ghép báo cáo và tập vấn đáp

Bản giải thích tuần3 dựa trên module và lượt đo `d5e7f7c`; chưa phải báo cáo Word/slide cuối.

## Luồng thực tế

ReceiptExtractor là interface đọc ảnh và trả ReceiptDraft. TesseractReceiptExtractor gọi Tesseract, chuẩn bị ảnh/đọc các lượt và dùng ReceiptTextParser tách cửa hàng, ngày, tổng và món. KeywordClassifier gợi ý danh mục. OCR không ghi CSV; UI hiển thị bản nháp để người dùng sửa/xác nhận, module lưu kiểm tra dữ liệu trước khi ghi.

Khi cấu hình RECEIPT_OCR_PYTHON, LocalReceiptOcr gọi worker Python PP-OCRv5 cục bộ. Tesseract vẫn tạo bản nháp trước. Bộ chọn chỉ xét bản bổ sung có món đủ số lượng/thành tiền, tổng món bằng tổng hóa đơn và điểm cao hơn. Đây là kiểm tra nhất quán, không chứng minh chữ hoặc giá đúng so với ảnh.

## Các câu hỏi cần giải thích

**Vì sao dùng interface?** UI dùng hợp đồng trích xuất thay vì phụ thuộc chi tiết tiến trình OCR. Có thể cung cấp engine giả lập để kiểm thử luồng lỗi; kết quả đó không được coi là độ đúng ảnh thật.

**Vì sao thiếu dữ liệu không gán 0/ngày hôm nay?** 0 là giá trị có nghĩa, khác chưa đọc được. Giữ trống và cảnh báo giúp người dùng sửa dựa trên ảnh.

**Tại sao không lưu ngay sau OCR?** Nhận dạng vẫn có lỗi. Xác nhận của người dùng và kiểm tra dữ liệu thuộc đường lưu; OCR chỉ tạo bản nháp.

**Thành tiền khác đơn giá thế nào?** lineAmountVnd là tiền cả dòng. Ví dụ SL6, đơn giá 4.400đ, thành tiền 26.400đ; không nhân 26.400đ với 6 lần nữa.

**Tổng món khớp tổng có bảo đảm đúng không?** Không. Hai lỗi có thể bù nhau; tên và danh mục có thể sai dù phép cộng đúng. Ảnh 00005659 cho thấy tổng khớp nhưng OCR ban đầu bỏ mất dòng DASANI.

**Có dùng LLM/cloud nhận ảnh không?** Không. Tesseract và PP-OCRv5 chạy cục bộ; cài đặt cần tải thư viện/model trước, inference dùng model đã chuẩn bị.

**Thiếu Python/model thì sao?** Giữ bản nháp Tesseract cùng thông báo. Timeout, giới hạn output và hủy tiến trình kiểm soát tác vụ. UI cho sửa tay; CI không chứng minh rằng mọi laptop đã nghiệm thu.

**Phân loại có học từ người dùng không?** Không. Đây là gợi ý theo từ khóa, không có bước huấn luyện trên dữ liệu người dùng. Tên viết tắt chưa biết vẫn có thể là Other. Tuần3 thêm quy tắc hẹp cho nhãn sản phẩm CP heo viết tách hoặc gọn thành SKU như `XXRedCPheo40gr`; không phân loại chỉ vì thấy chuỗi `heo`, để tránh đoán từ không liên quan. Gợi ý vẫn có thể sửa trước khi lưu.

**8/19 và 11/12 thể hiện điều gì?** Trên bộ 12 ảnh phát triển chạy Windows với OCR bổ sung ở SHA `d5e7f7c`, 8/19 món khớp đủ trường và 11/12 hóa đơn có tổng đúng. Baseline OCR bổ sung cũ là 7/19 và 11/12. Đây là +1 món đủ trường, không tăng tổng đúng; không phải tỷ lệ cho mọi hóa đơn hoặc đánh giá độc lập. Tesseract thuần ở SHA mới là 4/19 và 10/12.

**Giới hạn bố cục?** Tên và tiền có thể nằm ở dòng khác nhau, ảnh mờ/nghiêng, mã hàng/tên viết tắt làm khó. VAT, phí và giảm giá chưa được tự phân bổ an toàn; cần đối chiếu trước khi lưu. Lỗi tổng sai và dòng thừa ở 00001878 vẫn còn.

## Phần đóng góp của Đại

Module OCR/tách thông tin, gợi ý phân loại, chuẩn bị ảnh/đáp án có nguồn, công cụ đo và hồ sơ giới hạn. JavaFX/luồng sử dụng do Trung phụ trách; model/lưu CSV/tích hợp do Quyền phụ trách. Nghiệm thu máy thật là Quyền và Trung.

Khi ghép báo cáo cuối, cập nhật SHA chung và ảnh giao diện mới nhất; giữ giấy phép MIT của dự án và CC BY-NC-SA 4.0 của ReceiptVQA. Không ghi OCR đạt 100% hay nghiệm thu máy thật nếu chưa có bằng chứng.
