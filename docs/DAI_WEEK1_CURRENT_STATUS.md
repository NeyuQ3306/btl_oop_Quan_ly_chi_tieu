# Văn Đại — nghiệm thu OCR tuần 1 (cập nhật 22/10/2026)

Đã bàn giao mã OCR và minh chứng laptop. Đã bổ sung [đầy đủ log gốc và ghi chú che đường dẫn](dai/evidence/week1-20261022/README.md). Chưa chốt nghiệm thu toàn nhóm.

## Đã xác minh

- Hai bộ log môi trường/biên dịch/UI/contract từ ZIP Đại đã gửi, SHA 6337fd7272bcc9ff202ec7e1a8c4f32cc39314f1: 156 + 127 = 283 assertions PASS, thêm model contract và JVM restart. Hash log kết quả khớp hồ sơ 21/10. Đây là đối chiếu lần chạy cũ, không phải chạy mới.
- Demo laptop Tesseract vie+eng: ngày 2015-11-04, total null, 1 món, 2 cảnh báo. Chạy thành công không chứng minh nhận dạng chính xác.
- [Hồ sơ SROIE15 mới](dai/evidence/week1-20261021/README.md): đã báo cáo rà soát 15/15 ảnh và hash; OCR thô 8/15 ngày, 11/15 tổng RM. Không dùng số 13/15 ngày của artifact cũ; không suy thành độ chính xác VND.

## Còn thiếu

[Bảng đối chiếu demo](dai/evidence/week1-20261022/DOI_CHIEU_ANH_DEMO.md) đã có sáu dòng OCR thô phục hồi từ screenshot, nhưng còn thiếu ảnh hoadon_moi.png để xác minh merchant/từng món và đầu ra ReceiptDraft chi tiết. Không lấy OCR thô làm đáp án chuẩn. Không cần chạy lại 283 test khi đã có log gốc.

## Tích hợp

PR #4 giữ Draft; Quyền điều phối ghép vào PR #5 và nghiệm thu sau khi đủ minh chứng. Bổ sung này không sửa mã ứng dụng hoặc tests, không tự merge main. Cải thiện parser và nối OCR vào GUI theo kế hoạch tuần 2. Các báo cáo cũ giữ làm lịch sử, không dùng phần tiến độ cũ để yêu cầu Đại làm lại việc đã có bằng chứng.

## Review bổ sung ngày 22/10

[Review code, CI, log và điều kiện nghiệm thu](dai/evidence/week1-20261022/REVIEW.md). Đã bổ sung cách xuất chi tiết merchant/từng món bằng tùy chọn -IncludeDetails, giữ nguyên log mặc định. Đây là công cụ cho lần demo mới, không phải bằng chứng ảnh đã được đối chiếu. Xem [cách chạy](DAI_OCR_PHOTOSET_WINDOWS.md).
