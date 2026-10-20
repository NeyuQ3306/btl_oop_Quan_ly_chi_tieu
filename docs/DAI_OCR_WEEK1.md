# Văn Đại — OCR tuần 1

Chạy Tesseract CLI thực, parser bảo thủ cho tiền VND, cảnh báo dữ liệu thiếu, không ghi CSV. Hợp đồng model **theo PR #1 của Quyền**, chi tiết tại [DAI_OCR_REVIEW_FIX.md](DAI_OCR_REVIEW_FIX.md).

Máy chạy cần JDK 21, Tesseract 5.x, gói ngôn ngữ `vie` và `eng`. Thử `tesseract --version` và `tesseract --list-langs`; biến `TESSERACT_CMD` là đường dẫn đến executable nếu không ở PATH.

Bộ test Java: xem `.github/workflows/dai-ocr-test.yml`. Benchmark hóa đơn Malaysia: xem `.github/workflows/dai-ocr-benchmark.yml` và báo cáo `docs/DAI_OCR_WEEK1_RESULTS.md`. Tất cả hóa đơn OCR có thể phải sửa tay trước khi lưu.

Chưa xác nhận trên máy Windows của Đại và chưa có bộ 5 hóa đơn Việt Nam đã ẩn dữ liệu cá nhân.
