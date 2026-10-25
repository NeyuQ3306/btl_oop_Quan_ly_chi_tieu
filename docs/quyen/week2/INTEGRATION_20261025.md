# Quyền — tích hợp và kiểm tra CI ngày 25/10/2026

## Bản dùng chung cho hai máy

**SHA: 34f0088261446b8eb64501ace62e4bf2741f9584**

Đã tích hợp nguyên lịch sử Trung c99b485b1b32dd6b7a7c31337d82b34528f663a9 (PR #6) và Đại 0f6e63df2eb014e70636174dd9cd4420bb16a592 (PR #7) vào PR #8 từ 40db7be. Kiểm tra các blob bàn giao khớp nhánh thành phần; không có xung đột với thay đổi bản chung. Giữ nguyên Việt hóa, sửa biểu đồ, hợp đồng model và schema CSV. Runner chung bổ sung DaiOcrBatchReportTest.

Review APPROVE cập nhật: PR #6 review 5641168553; PR #7 review 5641168981. Phạm vi chấp thuận code/công cụ/hồ sơ để tích hợp, không phải duyệt độc lập đáp án ảnh hoặc ký nghiệm thu hai laptop. Các PR thành phần không merge riêng vào main vì lịch sử đã nằm trong bản chung.

## Kiểm chứng

[CI Windows bản tích hợp](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40154593228) tại đúng SHA trên, đã đọc log cả hai job:

| Cấu hình | Job ID | Kết quả |
| --- | --- | --- |
| Lưu chậm 800 ms | 121053153826 | PASS |
| Lưu chậm 2500 ms | 121053153539 | PASS |

Mỗi job: **387 kiểm tra được đếm từ các nhóm bên dưới**, thêm model contract, native synthetic smoke và đọc lại bằng JVM mới.

| Nhóm | Số kiểm tra |
| --- | ---: |
| Hồi quy dữ liệu/UI tuần 1 (đã bao gồm các nhóm con trong suite) | 156 |
| OCR / layout / photo / category / hợp đồng UI CSV / evidence-output | 38 + 23 + 30 + 20 + 16 + 10 |
| UI tuần 2 | 24 |
| OCR tuần 2 | 25 |
| Kịch bản đánh giá | 4 |
| Chi tiết báo cáo đánh giá mới | 5 |
| Native OCR → UI → CSV | 22 |
| Việt hóa và tương thích danh mục cũ | 14 |

Windows Server 2025; Temurin JDK 21.0.12; JavaFX 21.0.2; Tesseract 5.5.3.20260724, eng/vie. Log native xác nhận sau sửa/retry chỉ hai dòng, tổng 70000 VND, Food 55000 / Education 15000; JVM mới đọc lại đúng. UTF8_CHECK hiển thị “Cà phê, số lượng, thành tiền”.

Artifacts: quyen-week2-800-34f0088261446b8eb64501ace62e4bf2741f9584 (12583558486), quyen-week2-2500-34f0088261446b8eb64501ace62e4bf2741f9584 (12583798216), trong run phía trên.

Đây là CI với ảnh tổng hợp, không phải chạy bộ 12 ảnh thật trên Windows và không phải hai laptop nhóm. Lần đo 12 ảnh của Đại trên Linux vẫn là một minh chứng riêng, không đổi nhãn thành kết quả của SHA toàn app.

## Trạng thái và việc tiếp theo

- Review và ghép cập nhật Trung/Đại: đã làm.
- CI bản chung và công bố SHA: đã làm.
- Quyền máy 1, Trung máy 2: **chưa có biên bản đợt mới**. Thực hiện [quy trình hai máy](TWO_MACHINE_ACCEPTANCE.md); không dùng kết quả cũ thay cho lần chạy trên SHA chung.
- ReceiptVQA-12 có 12 ảnh/19 dòng món, manifest/hash và công cụ đo; **đáp án chưa được người thứ hai xác minh**. Review công cụ không thay cho đối chiếu ảnh. Chất lượng OCR tự động còn thấp; phải kiểm tra/sửa/thêm/xóa rồi mới xác nhận.
- Còn review độc lập bản tích hợp PR #8 và xử lý lỗi phát hiện khi chạy thực tế.
- Giữ Draft; chưa merge main/chốt v0.2.
- Word và slide bản cuối sau khi app hoàn thiện; ảnh/UI/demo phải khớp bản cuối. Hiện chỉ giữ ghi chú và minh chứng.

Commit hồ sơ sau SHA này chỉ cập nhật Markdown; không thay code đã được CI kiểm tra. Hai máy vẫn checkout SHA ở đầu tài liệu để thống nhất.
