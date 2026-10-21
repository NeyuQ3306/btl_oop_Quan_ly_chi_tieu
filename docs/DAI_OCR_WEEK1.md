# Văn Đại — OCR tuần 1

Module `TesseractReceiptExtractor` gọi Tesseract CLI; parser bảo thủ cho tiền VND, phân tích bố cục, VAT/tiền hàng, trả cảnh báo dữ liệu thiếu, không tự ghi CSV. Giao tiếp bằng model `ReceiptDraft`/`ReceiptItemDraft` của Quyền. Xem [hợp đồng sửa review](DAI_OCR_REVIEW_FIX.md).

Máy chạy OCR thật cần JDK21, Tesseract5 và language `vie`, `eng`; kiểm tra `tesseract --version`, `tesseract --list-langs`. Nếu exe không ở PATH, dùng `TESSERACT_CMD`. Test Java: `.github/workflows/dai-ocr-test.yml`.

**Mốc hiện hành:** [DAI_WEEK1_CURRENT_STATUS.md](DAI_WEEK1_CURRENT_STATUS.md). Bộ dữ liệu hiện hành: `tests/prepare_sroie15.py` + `dai-ocr-sroie15.yml` (15 ảnh SROIE đã che, đang rà soát thủ công); [nhật ký ảnh](DAI_OCR_PRIVACY_AUDIT_20261021.md). [Báo cáo 5 ảnh SROIE](DAI_OCR_WEEK1_RESULTS.md) là snapshot lịch sử, pipeline 5 ảnh đã nghỉ để tránh trùng.

CI chạy trên GitHub Actions không chứng minh đã chạy trên laptop Đại. Cần demo một ảnh Việt Nam thật đã che thông tin và nộp log máy Đại ở cùng SHA `6337fd7` nếu nhóm giữ yêu cầu ba máy.
