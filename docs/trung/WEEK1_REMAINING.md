# Chốt tuần 1 — đối chiếu ROADMAP ngày 20/10/2026

## Phạm vi chính thức
Tuần 1: nền dữ liệu/lưu ổn, UI hóa đơn mẫu, OCR thử độc lập.
Ghép chọn ảnh → OCR → UI → CSV là tuần 2. Không dùng việc chưa ghép OCR làm lý do yêu cầu Trung viết thêm tính năng tuần 1.
ROADMAP yêu cầu Đại thử độc lập 5 ảnh rõ, chuẩn bị 10–15 ảnh đã ẩn dữ liệu riêng, báo cách cài/đầu ra/lỗi. Không ghi bắt buộc ảnh Việt Nam; độ chính xác trên hóa đơn Việt Nam vẫn phải đánh giá trước khi tuyên bố hỗ trợ thực tế.

## Bằng chứng hiện có
| Hạng mục | Bằng chứng / trạng thái |
|---|---|
| Dữ liệu Quyền | PR #1, 3886a162; 30 test Windows và nhập/lưu/mở lại được ghi trong PR |
| UI Trung | 156 assertion + JVM restart PASS trên Windows, cùng commit 6238412; ảnh evidence/windows-20261020 |
| OCR Đại | PR #4, 982e619; model khớp Quyền, Tesseract thật, sửa số âm/ngoại tệ; Java test/benchmark Actions PASS |
| Demo OCR độc lập | Có benchmark 5 ảnh Malaysia kèm output/artifact; cần người review kiểm tra artifact và phạm vi, không coi là đánh giá VND Việt Nam |
| Bộ ảnh 10–15 | Chưa xác nhận đủ số lượng và xử lý thông tin riêng; Đại cần bổ sung/xác nhận |
| Ba máy cùng phiên bản | Chưa có: hiện các máy đã thử ở commit khác nhau |
| PR đã review | API kiểm tra 20/10: PR #1, #2, #4 chưa có submitted review |
| Sơ đồ/hợp đồng/phân công | Có trong docs/ROADMAP.md, docs/WEEK1_DATA_CONTRACT.md và báo cáo riêng |

## Việc cần hoàn tất để ký v0.1
1. Trung hoặc Đại review PR #1 và xác nhận hợp đồng; Quyền/Đại review PR #2; Quyền/Trung review PR #4 theo phạm vi thực tế. Không tự approve PR của mình.
2. Quyền điều phối merge PR #1; cập nhật base các PR phụ thuộc, kiểm tra diff/test rồi xử lý #2 và #4 tuần tự.
3. Nhóm chọn cùng SHA bản nghiệm thu, cả ba máy chạy run-team.cmd; nhập tay, đóng/mở lại và sửa mẫu ít nhất 3 món/2 danh mục. Ghi người chạy, SHA, phiên bản và kết quả riêng. Có thể dùng runner 156 kiểm tra của Trung để tăng bằng chứng.
4. Đại xác nhận bộ 10–15 ảnh đã ẩn dữ liệu riêng, gắn output/lỗi và báo cáo đúng commit parser hiện tại. Demo OCR độc lập không cần đợi ghép UI.
5. Quyền ghi biên bản v0.1 theo kết quả thực tế; không đánh dấu hộ máy chưa chạy hoặc review chưa gửi.

Xuất TXT/DPI là kiểm tra bổ sung hữu ích cho UI, không phải tiêu chí chặn v0.1 được ghi riêng trong ROADMAP.
Ghi CSV đa tiến trình, độ chính xác OCR hoàn hảo, luồng OCR–UI đầu cuối không phải điều kiện tuần 1.
Phần triển khai/UI tự động của Trung đã có bằng chứng đạt. Các mục nghiệm thu chung nêu trên còn phải hoàn tất trước khi tuyên bố toàn nhóm xong tuần 1.
