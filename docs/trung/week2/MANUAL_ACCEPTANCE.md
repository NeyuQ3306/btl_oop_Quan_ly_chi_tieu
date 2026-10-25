# Nghiệm thu UI tuần 2 — Trọng Trung

## Đã quan sát trên máy Trung, 22/10/2026

- Chọn ảnh hóa đơn thật bằng giao diện: có kết quả OCR vào form, nhưng WinMart nhận sai nhiều trường.
- Thiếu ngày: chặn lưu.
- Lệch tổng: chặn lưu.
- Ba món mẫu: lưu đúng 3 giao dịch, 95000 VND.
- Thống kê: Food 65000, Education 30000 VND.

![Chặn thiếu ngày](evidence/windows-20261022/screenshots/missing-date.png)
![Chặn lệch tổng](evidence/windows-20261022/screenshots/mismatched-total.png)
![Lịch sử sau lưu mẫu](evidence/windows-20261022/screenshots/history-saved.png)
![Thống kê mẫu](evidence/windows-20261022/screenshots/report.png)

Ảnh mẫu chứng minh UI/lưu/thống kê, không chứng minh OCR ảnh thật chính xác. Ảnh lịch sử không tự chứng minh đã tắt và mở app. Log tự động có kiểm tra JVM restart PASS.

## Bổ sung thao tác Windows ngày 23/10/2026

- Thiếu Tesseract: cảnh báo CreateProcess error=2, dữ liệu ba món/tổng 95000 VND vẫn còn; sửa tên cửa hàng thành “Trung nhập tay sau lỗi OCR”.
- Hủy đọc ảnh: trạng thái “Đã hủy đọc ảnh. Có thể nhập tay; dữ liệu cũ được giữ lại.” Ảnh cuối cho thấy tên cửa hàng “TẠO THỬ”, ngày 06/10/2026, ba món 40000/25000/30000 và tổng 95000 VND; form cho sửa sau hủy.
- Ảnh lịch sử sau lần thử trước đó vẫn hiển thị ba giao dịch, tổng 95000 VND. Phần bộ lọc nằm ngoài ảnh nên đây chỉ là xác nhận kết quả đang hiển thị, không thay cho đối chiếu toàn bộ CSV.
- Đây là ảnh do Trung cung cấp từ máy Windows; ảnh không hiển thị SHA hoặc trạng thái working tree, không gán chúng cho một commit đã xác minh. Log tự động ngày 22/10 vẫn gắn với 8731597 như báo cáo trước.

![Thiếu Tesseract vẫn sửa được](evidence/windows-20261023/missing-tesseract-editable.png)
![Hủy đọc ảnh và sửa tên cửa hàng](evidence/windows-20261023/cancel-editable.png)
![Lịch sử sau thử](evidence/windows-20261023/history-after-cancel.png)

Hai tình huống lỗi/hủy đã có minh chứng thao tác trên máy Trung. Nút thực tế là **Hủy đọc ảnh**, chỉ hiện khi tác vụ OCR đang chạy.

## Bổ sung ngày 24/10/2026

Đã thực hiện hóa đơn thật → sửa tay → lưu → lịch sử/thống kê → đóng/mở lại trên máy Trung. [Biên bản và 4 ảnh](evidence/windows-20261024/README.md) phân biệt kết quả quan sát với xác nhận người thao tác; OCR ảnh này chưa đạt. Phiên bản được hướng dẫn là d475609; chưa có log SHA máy Trung để xác minh độc lập.

## Còn cần nghiệm thu chung

### Máy thứ hai và tích hợp cuối
- Quyền/Đại chạy cùng commit, ghi OS/JDK/JavaFX/Tesseract, chạy runner và thử giao diện thật.
- Luồng ảnh thật sau sửa tay đã thử trên máy Trung ngày 24/10; đánh giá lại độ đúng OCR khi Đại cập nhật engine/parser.
- Ghi rõ trường OCR nhận sai và phần sửa tay; thống nhất xử lý ưu đãi/khấu trừ với Quyền.
- Có review của thành viên khác trước khi Quyền điều phối merge.

## Trạng thái bàn giao
Code UI, log Windows và ảnh thao tác đã sẵn sàng review. Đã có minh chứng thiếu Tesseract và hủy OCR rồi sửa tay trên máy Trung. Còn đối chiếu phiên bản giữa các máy, review và đánh giá OCR; luồng ảnh thật sau sửa tay có biên bản 24/10. Chưa tuyên bố chốt toàn bộ tuần 2.


## Quyết định nghiệm thu chung — 24/10/2026

PR #6 đã được Quyền APPROVE tại aacf186 trong phạm vi UI/hồ sơ. Đợt nghiệm thu hai máy chưa chạy: Quyền máy 1, Trung máy 2; SHA chung chưa chốt sau tích hợp. Xem [checklist và mẫu biên bản máy Trung](MACHINE2_ACCEPTANCE.md). Log/ảnh cũ giữ làm minh chứng các lần trước, không chuyển thành PASS cho SHA mới.

Word và slide bản cuối làm sau khi app hoàn thiện chức năng/giao diện; nội dung slide hiện tại là bản nháp làm nguồn. Chờ SHA chung và bộ ảnh/đáp án của Đại để chạy đầy đủ runner cùng các bước thủ công trên máy Trung. Không cần chạy lại suite chỉ vì bổ sung tài liệu này.
