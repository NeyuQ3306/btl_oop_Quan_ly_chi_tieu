# Biên bản nghiệm thu phạm vi tuần 1 — 22/10/2026

Quyền yêu cầu xử lý và chốt tuần 1 trong hội thoại sau khi cung cấp ZIP minh chứng của Đại. Biên bản tổng hợp chứng cứ; không giả chữ ký thành viên hoặc tạo review thay họ.

## Kết quả theo ROADMAP

| Tiêu chí tuần 1 | Minh chứng / kết luận |
|---|---|
| Ba máy cùng phiên bản | 6337fd7272bcc9ff202ec7e1a8c4f32cc39314f1; Quyền xác nhận trong hội thoại, Trung/Đại có log 283 PASS + model contract + JVM restart |
| Nhập/lưu/mở lại giữ dữ liệu | Quyền xác nhận; Trung có log và ảnh thủ công đúng SHA chung |
| UI mẫu ít nhất 3 món / 2 danh mục, chặn lệch tổng, không cộng trùng | Bộ kiểm thử tích hợp và ảnh/manual của Trung; xác nhận Quyền |
| OCR độc lập có output và danh sách lỗi | Log laptop và ảnh thật trong ZIP đã đối chiếu; ngày đúng, tổng thiếu, 0/6 món đúng và 1 dòng giả; không yêu cầu OCR hoàn hảo tuần 1 |
| Tập ảnh 10–15 đã rà soát | Nhật ký 15/15 SROIE mới và manifest; OCR thô 8/15 ngày, 11/15 tổng RM; không phải chất lượng VND |
| Model/hợp đồng/sơ đồ và review | docs/WEEK1_DATA_CONTRACT.md, hồ sơ nhóm; Trung và Đại APPROVED #1/#5 tại bản code 6337fd7 |

[Trung: log và thủ công](../trung/evidence/windows-6337fd7-20261020/README.md).
[Đại: log gốc](../dai/evidence/week1-20261022/README.md).
[Đại: đối chiếu ảnh cuối](../dai/evidence/week1-20261022/DOI_CHIEU_ANH_DEMO.md).

## Tích hợp cuối

PR #5 là đường tích hợp vào main, giữ lịch sử bằng merge commit. Ghép ba parent: ea9b166 (Quyền), 8d107dd (Đại), 666e8a3 (Trung); đối chiếu từng blob theo merge base, không có xung đột. Không lấy UI cũ trên nhánh Đại ghi đè UI chung.

Tất cả blob src/ trùng bản ứng dụng nghiệm thu 6337fd7. Thay đổi bổ sung gồm tài liệu/log, privacy script, công cụ xuất chi tiết và 10 assertions kiểm tra đầu ra. Runner tích hợp mới chạy **293 assertions = 283 cũ + 10 đầu ra**, thêm model contract/JVM restart. Đây là CI mới trên bản tổng hợp; không gán 293 cho các log laptop cũ.

Đã đủ tiêu chí nghiệm thu tuần 1 và CI bản tổng hợp đã PASS như mục dưới. Quyền điều phối merge PR #5 vào main; kết quả merge thực tế được xác nhận tại PR. Không yêu cầu cả nhóm chạy lại chỉ vì ghép tài liệu và test helper khi src/ giữ nguyên.

## Kiểm chứng bản tổng hợp — đã PASS

[CI Windows run 39793006462](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/39793006462), commit `1d17582f5c3841fa191ab8bae3a9a76d4a78613c`:
- Job 119873443731, lưu chậm 800 ms: **293 assertions PASS**, model contract và JVM restart PASS.
- Job 119873443911, lưu chậm 2500 ms: **293 assertions PASS**, model contract và JVM restart PASS.
- Đã đọc log cả hai job, các bước kiểm thử và lưu artifact hoàn tất thành công. 293 = 156 UI/data + 38 OCR + 23 layout + 30 fixture + 20 category + 16 contract + 10 output.
- Commit tài liệu sau đó chỉ cập nhật README/biên bản, không thay src/, tests/ hoặc workflow. Các log laptop lịch sử vẫn là 283 tại 6337fd7.

## Việc chuyển tuần 2

- Đại: sửa parser món xuống dòng; loại header/địa chỉ; đọc tổng với dấu chấm cuối; sửa encoding log và đo lại trên bộ ảnh.
- Trung: chọn ảnh → OCR nền → hiển thị/sửa/thêm món → xác nhận; trạng thái chờ/lỗi, nhập tay khi OCR thất bại.
- Quyền: tích hợp lưu đầu-cuối, kiểm tra tổng/phân bổ VAT-phí-giảm giá theo phạm vi thống nhất, giữ chống lưu trùng và ghi an toàn; ghép báo cáo.
- Cả nhóm: kiểm thử ảnh → sửa → lưu → mở lại; ghi độ đúng thực tế và giới hạn bố cục.

Nghiệm thu tuần 1 không phải xác nhận bản v0.2 có thể nộp hoặc OCR hoàn hảo. Không còn mục Đại phải gửi thêm để kết thúc đối chiếu tuần 1.
