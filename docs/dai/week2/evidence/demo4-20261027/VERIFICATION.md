# Windows demo verification — 27/10/2026

Source: ffcb76c31fb07470565ba551f50c2daa75f75a40.
Workflow: https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40478616546
Jobs 122102971455 (800 ms) and 122102971680 (2500 ms): success.
UI workflow: https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40478626269 — success.

Đã đọc cả hai log tích hợp. Mỗi job: 516 checks/assertions được đếm (không đếm trùng subtotal 156), cộng model contract và restart JVM. Bao gồm 55 UI checks, 16 subprocess lifecycle checks, 26 corrected-demo storage checks.
Subprocess test dùng JVM con thật để tạo timeout/cancel/overflow/protocol/exit lỗi; không đo độ chính xác OCR. UI dùng lỗi giả lập để kiểm tra bảo toàn dữ liệu. Worker Python thực đã chạy với đường dẫn model không tồn tại và bị yêu cầu trả mã lỗi trước khi đo ảnh bằng model thật.

Job 800 đã chạy chính tests/run-demo4-windows.ps1, verify 4 ảnh/đáp án và đo đủ 4 ảnh; COMPLETE được workflow kiểm tra. Đáp án/scorer/nhận dạng giữ nguyên. Không đo lại 12 ảnh trong lần này.

CSV cạnh file này trích từ log, bỏ timestamp, chuẩn hóa LF và loại lần in lặp. Không phải bản sao byte nguyên gốc artifact.
timings là thời gian extract từng ảnh, gồm Tesseract và OCR bổ sung, không gồm cài đặt/model hoặc thao tác UI/sửa tay.

Artifact tải từ:
https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40478616546/artifacts/12722176131
Tên: dai-review-800-ffcb76c31fb07470565ba551f50c2daa75f75a40
SHA256 artifact do GitHub trả: 5196a4a89b96c78ac6a3679ff869636c75954863b885120638ee369908b0ecc3
Artifact có build/demo4.zip và báo cáo. Hết hạn dự kiến 25/01/2027; sau đó tái tạo bằng prepare-demo4.py với hash đã pin.
ZIP gồm đúng 4 ảnh + 4 đáp án, manifest, hướng dẫn/ghi công/giấy phép CC BY-NC-SA 4.0.

Hai laptop của Quyền và Trung: CHƯA CHẠY. Không dùng CI thay nghiệm thu hai laptop. Quyền chốt SHA tích hợp.
