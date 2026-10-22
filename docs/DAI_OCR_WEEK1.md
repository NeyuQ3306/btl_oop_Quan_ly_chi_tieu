# Văn Đại — OCR tuần 1

## Trạng thái đã đối chiếu ngày 22/10/2026

Code OCR đã bàn giao, khớp code OCR trong PR #5. Đã có log laptop tại SHA chung 6337fd7, 283 assertions + model contract + restart; bộ SROIE15 mới đã có nhật ký rà soát. Xem [review tuần 1](dai/evidence/week1-20261022/REVIEW.md) và [log đầy đủ](dai/evidence/week1-20261022/README.md).

Còn thiếu ảnh gốc/chi tiết Java để chốt bảng đúng-sai cửa hàng và từng món của demo 04/11/2015, 435000 VND. Không tuyên bố OCR hoàn hảo hoặc nghiệm thu toàn nhóm.

## Module và cấu hình

TesseractReceiptExtractor gọi CLI vie+eng, PSM 4; ReceiptTextParser trả ReceiptDraft theo hợp đồng UUID/LocalDate/Long nullable/BigDecimal. OCR không ghi CSV hoặc cập nhật JavaFX trực tiếp. KeywordClassifier chỉ gợi ý danh mục. Máy cần JDK21, Tesseract5 và vie/eng.traineddata. Biến cấu hình đúng: TESSERACT_CMD (không phải TESSERACT_EXE của gói ZIP rời trước đây).

[Hướng dẫn kiểm thử và xuất chi tiết demo](DAI_OCR_PHOTOSET_WINDOWS.md). CI không thay log laptop. Bộ 5 ảnh cũ đã nghỉ; bộ hiện hành là SROIE15 Malaysia/RM, không dùng làm độ chính xác VND. OCR → chọn ảnh GUI → sửa → lưu đầu-cuối thuộc tuần 2 theo ROADMAP.
