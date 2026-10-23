# Minh chứng Windows tuần 2 — Trọng Trung — 22/10/2026

Nguồn: ZIP do Trung gửi sau khi chạy `tests/run-trung-week2.cmd` trên máy Windows.
Commit được kiểm thử: `8731597a53f4a2ea598ebde76a7fbc821d152938`.
Log environment ghi working tree sạch; Windows 10.0.26200.9711, Temurin JDK 21.0.12+8, JavaFX 21.0.12+2.

## Kết quả thực tế

| Nhóm | Số kiểm tra PASS |
| --- | ---: |
| UI / dữ liệu / hồi quy nền | 156 |
| OCR unit | 38 |
| Layout | 23 |
| Photo text fixtures | 30 |
| Phân loại | 20 |
| OCR–UI–CSV contract | 16 |
| Evidence output | 10 |
| UI tuần 2, injected engine | 24 |
| Tổng | 317 |

Model contract PASS; khởi động JVM mới đọc lại 10 dòng, 307530.50 VND PASS.
Con số 317 là kết quả Windows trong ZIP này; không thay bằng con số 321 của lần chạy Linux đã lưu trước đó.

## Kiểm tra thủ công đã quan sát qua ảnh

- Thiếu ngày mua: chặn lưu.
- Tổng món 85 VND khác tổng nhập 488087 VND: chặn lưu.
- Nạp ba món mẫu và lưu: lịch sử có đúng 3 dòng, tổng 95000 VND.
- Báo cáo: Food 65000 VND, Education 30000 VND; tổng 95000 VND.
- Ảnh lịch sử gửi lại vẫn có 3 dòng; riêng ảnh không chứng minh quá trình thoát/mở lại. Kiểm tra JVM restart tự động đã PASS như trên.

## Giới hạn và phần còn lại

24 kiểm tra UI tuần 2 dùng extractor được tiêm vào, parser và CSV thật. Các kiểm tra Java OCR không chứng minh khả năng nhận dạng ảnh hóa đơn thực tế.
Ảnh WinMart thử thủ công vẫn nhận sai cửa hàng, thiếu ngày, sai tổng và thiếu món. Chưa nghiệm thu độ chính xác OCR; cần Đại xử lý và thử lại hóa đơn thật. Quyền điều phối quy tắc khấu trừ/ưu đãi trước khi lưu số tiền.
Chưa coi bằng chứng này là nghiệm thu đủ toàn bộ tuần 2 hoặc hai máy Windows.

Các log được giữ nguyên nội dung, chỉ chuẩn hóa CRLF thành LF. Không đưa file class và dữ liệu chạy phát sinh trong ZIP vào mã nguồn.

SHA-256 ZIP gốc: `8597136aefe04f7a1720cc43f3c82307648a2df03495bd7c6b249651540258f1`.
