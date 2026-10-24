# Nội dung slide và lời trình bày — Phan Trọng Trung

Bản nội dung để ghép vào slide chung; không phải file PowerPoint. Thời lượng phần Trung khoảng 5 phút.

## Slide 1 — Phạm vi UI/thống kê (40 giây)

- Form xác nhận hóa đơn, lịch sử chi tiêu và thống kê.
- Kết nối engine OCR của Đại với dịch vụ lưu của Quyền.
- Người dùng kiểm tra và xác nhận trước khi ghi dữ liệu.

Lời nói: “Phần em nhận dữ liệu OCR để hiển thị và chỉnh sửa. OCR chỉ gợi ý; người dùng xác nhận thì hệ thống mới lưu.”

## Slide 2 — Luồng người dùng (60 giây)

Chọn ảnh → đọc nền → kiểm tra/sửa/thêm/xóa món → xác nhận → lịch sử/thống kê.
Hủy đọc ảnh khi tác vụ đang chạy; lỗi đọc vẫn cho nhập tay.

Ảnh: [OCR trước sửa](evidence/windows-20261024/ocr-before-correction.png).
Lời nói: “Ảnh này OCR nhận sai cửa hàng và thiếu ngày, tiền, món. Em giữ nguyên minh chứng lỗi và sửa theo ảnh gốc, không báo đây là lần quét chính xác.”

## Slide 3 — Thiết kế OOP (60 giây)

- ReceiptOcrBindings ghép engine và các cổng UI/lưu.
- ReceiptUiPorts, ReceiptExtractor dùng interface để tách phụ thuộc; test thay engine bằng implementation kiểm soát được.
- ReceiptEditorState tách trạng thái/kiểm tra dữ liệu.
- ReceiptStorageAdapter nối giao diện với dịch vụ lưu.
- JavaFX Task chạy OCR nền để giao diện tiếp tục phản hồi.

Lời nói: “Form làm việc qua hợp đồng thay vì tự thực hiện OCR và ghi CSV. Nhờ vậy có thể kiểm thử thành công, lỗi và hủy độc lập.”

## Slide 4 — Minh chứng hóa đơn thật sau sửa tay (80 giây)

- Hóa đơn ngày 16/03/2022: 2 phần phở × 295000 = 590000 VND.
- Sau sửa tay: 1 giao dịch, danh mục Ăn uống, 590000 VND.
- Lịch sử và báo cáo khớp; người thao tác xác nhận đã đóng/mở lại, ảnh vẫn 1 giao dịch.

Ảnh: [lịch sử](evidence/windows-20261024/history-after-save.png), [báo cáo](evidence/windows-20261024/report-after-save.png), [sau mở lại](evidence/windows-20261024/history-after-restart.png).
Lời nói: “Một dòng món có số lượng hai vẫn là một giao dịch. Thành tiền đã bao gồm số lượng nên không nhân thêm.”

## Slide 5 — Kiểm thử và giới hạn (60 giây)

- Log Windows ngày 22/10 tại 8731597: 317 kiểm tra PASS; trong đó 24 kiểm tra UI tuần 2. Linux ghi riêng 321; không cộng hai môi trường.
- Minh chứng 23/10: hủy đọc và thiếu Tesseract vẫn sửa tay được.
- Minh chứng 24/10: luồng hóa đơn thật sau sửa tay, không phải độ chính xác OCR.
- Còn review độc lập, xác minh cùng phiên bản trên hai máy, đánh giá bộ ảnh thật, quy tắc VAT/giảm giá.

Lời nói: “Test UI đạt không có nghĩa mọi hóa đơn quét đúng. Nhóm còn phải đo OCR trên bộ ảnh có đáp án và ghi mức sửa tay.”

## Câu hỏi ngắn

- Vì sao cần xác nhận? OCR có thể sai; phải kiểm tra dữ liệu trước ghi.
- Vì sao không nhân số lượng lần nữa? Thành tiền là tổng cả dòng.
- Vì sao dùng interface? Tách engine/lưu khỏi form và thay thế implementation trong test.
- Khi restart chứng minh gì? Dữ liệu đã lưu được đọc lại; không chứng minh OCR đúng.
- Còn hạn chế gì? OCR ảnh thực tế, VAT/khấu trừ và chưa dò trùng cùng ảnh nhập lại với ID mới.


## Quyết định nghiệm thu chung — 24/10/2026

PR #6 đã được Quyền APPROVE tại aacf186 trong phạm vi UI/hồ sơ. Đợt nghiệm thu hai máy chưa chạy: Quyền máy 1, Trung máy 2; SHA chung chưa chốt sau tích hợp. Xem [checklist và mẫu biên bản máy Trung](MACHINE2_ACCEPTANCE.md). Log/ảnh cũ giữ làm minh chứng các lần trước, không chuyển thành PASS cho SHA mới.

Word và slide bản cuối làm sau khi app hoàn thiện chức năng/giao diện; nội dung slide hiện tại là bản nháp làm nguồn. Chờ SHA chung và bộ ảnh/đáp án của Đại để chạy đầy đủ runner cùng các bước thủ công trên máy Trung. Không cần chạy lại suite chỉ vì bổ sung tài liệu này.
