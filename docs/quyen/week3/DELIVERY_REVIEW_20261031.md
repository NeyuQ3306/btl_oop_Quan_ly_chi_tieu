# Kiểm tra báo cáo và slide tuần 3 — 31/10/2026

Codex kiểm tra theo yêu cầu của Quyền. Đây là kết quả kiểm tra tài liệu, không phải chữ ký nghiệm thu laptop hoặc GitHub APPROVED của thành viên.

## Phiên bản

- App giữ nguyên: `1d35c3fb6c8e01fc773db794862cba99b5daacf8`.
- Báo cáo Đại v1.2: PR #16, head `20af05978d49763772751d345b5480e4894217ad`; đã merge tại `29b0289ab0b5df3304d87a32d29681a6ad7c7a03`.
- Slide/kịch bản Trung: kiểm tra nội dung ở PR #18, head `828da1f9d9f0c824407c62ab6ec9876c1fec4455`. PR tiếp tục Draft.
- Các câu “PR16 chưa merge” trong tệp bàn giao mô tả thời điểm biên soạn trước review này. Bản đồng bộ tiếp theo cập nhật trạng thái khi thay ảnh demo cuối.

## Đã kiểm tra

1. Báo cáo Word/PDF 19 trang: đã sửa mục 4.1 và A3, tách ba ảnh chính với ảnh dự phòng. Render DOCX cho 19 trang; văn bản PDF render khớp PDF bàn giao sau chuẩn hóa khoảng trắng. Đã xem bố cục PDF đủ 19 trang.
2. Nhánh báo cáo đã chứa main sau PR #17 và giữ hồ sơ OCR trước đó. Diff PR #16 chỉ thuộc docs/dai/week3; không thay mã ứng dụng.
3. Slide PDF đủ 29 trang: đã xem toàn bộ, đọc nội dung/speaker notes và đối chiếu package PPTX. Không thấy lỗi bố cục nghiêm trọng trong PDF. Chưa mở bằng Microsoft PowerPoint trên Windows; cần thử trình chiếu trên máy Trung để kiểm tra font.
4. Kịch bản PDF 9 trang và bản Markdown: đã xem bố cục và đối chiếu luồng ba ảnh, baseline, sửa tay, lưu, mở lại, ca hai danh mục và xử lý lỗi.
5. Số liệu thống nhất: demo4 trước sửa 5/6 món; bộ12 phát triển 8/19 món. Slide16 giữ nhãn số liệu tuần2 4/6. Ảnh CI/mẫu và ảnh review UI lịch sử có ghi nguồn, không chuyển thành ảnh demo laptop cuối.
6. Kiểm tra CRC DOCX/PPTX và Git blob hash của bản tải. Báo cáo DOCX 940e2213dc85b81f9bb1bd6c785134854ffa227d; slide PPTX 30510349210a334cc4570f9e12dfec246cabc79e.

Không chạy lại runner ứng dụng vì lần này chỉ tích hợp tài liệu. Không có phép đo OCR mới hoặc xác nhận laptop mới trong lần review.

## Mốc demo thống nhất

| Phạm vi | Mức tăng sau sửa/lưu, so với baseline |
| --- | --- |
| Hako 00003116 + MINISTOP 00002140 + Co.op 00005659 | 5 dòng / 64400 VND Food |
| Lưu thêm dự phòng 00002906 | Cả bốn: 6 dòng / 90400 VND Food |
| Thêm ca mẫu 95000 sau ba ảnh chính | 8 dòng / 159400 VND; Food129400 / Education30000 |

Dự phòng không bắt buộc. Nếu dùng nó thay ảnh chính phải tính lại tổng. Số lượng DASANI6 không nhân lại thành tiền26400. Ca mẫu phải mở form OCR/nhập tay có lưu, không chọn Hóa đơn mẫu (không lưu).

## Công việc còn lại

| Người | Việc tiếp theo | Minh chứng để đóng |
| --- | --- | --- |
| Quyền | Demo ngắn app chốt trên máy1; kiểm tra dữ liệu và duyệt bộ nộp | SHA/môi trường/baseline, form trước–sau sửa, lịch sử/thống kê, đóng/mở tiến trình mới và ảnh lỗi/nhập tay |
| Trung | Demo ngắn trên máy2; bổ sung ảnh cuối, thử PPTX trên máy trình chiếu | Điền FINAL_DEMO_CHECKLIST.md, ảnh có nguồn và điều kiện chạy, cập nhật slide/PDF/checksum |
| Đại | Đối chiếu ảnh và số liệu mới với báo cáo; tham gia diễn tập và vấn đáp OCR | Xác nhận các thay đổi thực tế, cập nhật báo cáo nếu phát hiện khác biệt |
| Cả nhóm | Diễn tập, kiểm tra thời lượng và sự khớp nhau giữa app/báo cáo/slide/demo trực tiếp | Quyền duyệt bộ nộp sau khi đủ bằng chứng |

Không yêu cầu làm lại toàn bộ nghiệm thu tuần2. Chưa gọi tuần3 hoặc bộ nộp hoàn tất khi thiếu minh chứng demo laptop và duyệt cuối. PR #18 giữ Draft theo phạm vi bàn giao; Quyền quyết định ngày 31/10/2026 chỉ demo trực tiếp: không yêu cầu video, thiếu MP4 không chặn chốt tuần 3. Các đoạn yêu cầu video trong bản bàn giao cũ không còn áp dụng.

## Quyết định tổ chức báo cáo ngày 01/11/2026

Theo yêu cầu Minh Quyền: chuyển phần chạy thử cuối dự kiến trên máy Quyền sang máy Trung, kết hợp luyện báo cáo. Không yêu cầu một lượt riêng trên máy Quyền để chốt tuần 3. Giữ nguyên minh chứng hai laptop tuần 2 và không đổi nhãn phiên bản của các lần trước.

Quyền và Đại trình bày, giải thích chức năng và vấn đáp; hai người tự chia các khối nội dung sau khi học. Trung ngồi máy chuyển slide và demo trực tiếp. Mạch báo cáo theo tuần 1 → tuần 2 → tuần 3, mỗi tuần nêu mục tiêu, công việc, kết quả, minh chứng và mốc chốt. Nhóm dự kiến ba đợt luyện: hiểu/chia phần; chạy thử trên máy Trung; tổng duyệt/vấn đáp. Không yêu cầu video.

Tận dụng minh chứng máy Trung ngày 31/10; bổ sung phần còn thiếu hoặc sai khác, không lặp toàn bộ nghiệm thu tuần 2. Việc chuyển máy không tự xác nhận diễn tập hoặc các ca chưa thử đã đạt. Quyết định này thay thế các yêu cầu còn ghi demo máy 1 hoặc chạy thử cuối trên hai laptop trong hồ sơ tuần 3.
