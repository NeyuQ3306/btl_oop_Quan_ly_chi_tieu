# Đối chiếu review mới — 26/10/2026

## Nguồn đã đọc

- PR #8, nhánh tích hợp tại daed5d2256ef500e4ada8a0f153a229fb9c1df0c: REMAINING_WORK_20261026.md và REVIEW_AND_HANDOFF_20261026.md.
- PR #9 đã được Quyền APPROVE và merge vào nhánh tích hợp tại e38c8f2. Không còn chờ tích hợp PR #9; main chưa thay đổi.
- Nhánh Trung b9e66ecef41b76324c322b2f4bb8e22b23061f77: ACCEPTANCE_20261026.md, STATUS_FEEDBACK_FIX_20261026.md, diff source/test, CI 40318246622. Đã đọc cả hai log 800/2500 ms: 30 kiểm tra UI tuần 2 PASS trên nhánh Trung.
- Review Quyền ở PR #6/#7/#9 chấp thuận phạm vi tích hợp, không chứng nhận độ chính xác OCR hay nghiệm thu tuần 2.

## Bản sửa tiếp nối

Bắt đầu từ nhánh tích hợp daed5d2. Áp dụng thay đổi status của Trung b9e66ec vào ReceiptConfirmationWindow và sáu assertions tương ứng; giải quyết hai chỗ khác nhau do PR #9 đã có lọc cảnh báo theo tổng hiện tại. Giữ cả hai: cảnh báo OCR cập nhật theo tổng, status validation cũ được thay bằng lời nhắc xác nhận lại khi sửa dữ liệu. Không thay kết quả lỗi OCR/lưu, không tự lưu, không bỏ validation hoặc cơ chế retry.

Sửa thông báo Tesseract thất bại: phân biệt ảnh hỏng/định dạng không hỗ trợ với thiếu vie/eng, thông báo tiếng Việt ngắn và hướng dẫn xử lý; không đưa nguyên stderr/đường dẫn nhiều dòng vào form. Giữ mã thoát engine. Năm assertions mới kiểm tra phân loại và không lộ nguyên diagnostic.

Workflow Windows đo lại cùng 12 ảnh, bổ sung bảng trường và cảnh báo vào artifact để điều tra lỗi, giữ nguyên ảnh/đáp án/scorer. Bộ ảnh đã dùng phát triển, không phải holdout.

## Kiểm chứng cục bộ

JDK 21.0.12, JavaFX 21.0.2/Monocle headless Linux: compile toàn bộ source/tests; 34 kiểm tra UI tuần 2 PASS, gồm cả cảnh báo của Đại và status của Trung. Các suite OCR/parser/evaluator: 42 + 23 + 30 + 36 + 31 + 4 + 5 = 171 kiểm tra PASS. Không thay thế laptop Windows hoặc chứng nhận ảnh thật đạt.

## Các việc còn mở

| Nội dung | Trạng thái |
|---|---|
| PR #9 chưa vào bản chung | Quyền đã giải quyết |
| Tổng khớp nhưng status còn lỗi cũ | Trung đã sửa; bản này ghép với warning policy mới, test headless PASS; cần CI bản ghép |
| Ảnh hỏng báo lỗi dài/lẫn stderr | Bản này rút gọn và phân loại; cần Windows CI bản mới |
| OCR tên cửa hàng/tên món, thiếu/thừa dòng | Chưa đạt, không đánh dấu hoàn tất |
| Windows sai tổng 00001878/00002140 | Còn điều tra; tại dc0bab5 là 10/12 tổng, 4/19 món đủ trường |
| Ngày/cửa hàng Windows tại dc0bab5 | 10/12 và 2/12; không dùng số Linux thay thế |
| Laptop Trung | Hồ sơ mới ghi 424 kiểm tra PASS trên e38c8f2; tài liệu status bổ sung xác nhận restart, Scale 125%/1920×1080. Batch mới và giữ nguyên toàn bộ draft khi hủy chưa đủ minh chứng |
| Hai laptop cùng bản cuối và duyệt đáp án độc lập | Chưa hoàn tất; Quyền điều phối SHA và nghiệm thu |

Không tích hợp thử nghiệm OCR khác khi chưa chứng minh tốt hơn. Không sửa đáp án theo OCR, không tự cân tiền. PR tiếp nối vào nhánh Quyền; không merge main/chốt tuần 2. Hồ sơ gốc Trung vẫn ở nhánh Trung, không sao chép tài liệu có link log nhưng thiếu log.

## Kết quả vòng đồng bộ 9d58b35 và lỗi checkout phát hiện thêm

CI tích hợp 40332015022 PASS cả hai cấu hình Windows; đã đọc log 2500 ms: 435 kiểm tra có số đếm, model contract và JVM restart. Workflow riêng của Trung 40332043006 dừng trước test vì tracked files dirty. ACCEPTANCE.md trong hồ sơ máy 1 mới có CRLF, xung đột quy tắc *.md eol=lf. Tái hiện bằng Git trong repo tạm: checkout báo Markdown dirty; đặt docs/**/evidence/** -text giữ nguyên byte hồ sơ và checkout sạch. Không xóa/bỏ qua bước kiểm tra clean; thêm in danh sách file nếu còn lỗi. Thay đổi .gitattributes kích hoạt lại CI.

Đo lại 12 ảnh trên Linux bản ghép: tổng 12/12, ngày 11/12, cửa hàng 2/12, món 7/19; vẫn như dc0bab5. Thử nghiệm thêm PSM11 trên ảnh màu không tăng số món đúng và làm giảm ngày/cửa hàng: đã loại bỏ, không đưa vào source PR. Không gọi bản sửa status/thông báo là cải thiện độ chính xác OCR.
