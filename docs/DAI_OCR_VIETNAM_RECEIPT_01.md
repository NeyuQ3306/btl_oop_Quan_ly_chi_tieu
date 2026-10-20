# Kết quả đối chiếu ảnh hóa đơn Việt Nam — Đại (20/10/2026)

Nguồn: ảnh do thành viên cung cấp trực tiếp trong cuộc trò chuyện. **Không commit ảnh gốc, địa chỉ, số điện thoại, mã bill hoặc thông tin tài khoản.** Fixture test đã thay phần thông tin riêng bằng [ĐÃ ẨN].

## Chạy OCR thực tế trên ảnh

Môi trường thực nghiệm: Tesseract 5.5.0, ngôn ngữ `vie+eng`, ảnh 574×862 pixels.

- Thử `--psm 6`: nhận nhiều dòng món và số tiền sai (ví dụ HU TIEU 20.000 thay vì 40.000).
- Thử `--psm 4`: kết quả ổn hơn, trích được 9 thành tiền chính xác, 9 số lượng và ngày 13-11-2011. Vì thế mặc định adapter đổi sang `--psm 4`. Đây chỉ là quan sát trên **một ảnh**, không bảo đảm tốt hơn cho mọi ảnh.
- Các số tiền trong PSM4 có thể viết `42, 000` hoặc `172, 000`; parser đã xử lý khoảng trắng sau dấu phân tách hàng nghìn.
- Tổng trên ảnh có bố cục `TIEN MAT` xuống dòng `537.000` (không phải nhãn `TỔNG TIỀN`).

## Đối chiếu với ảnh gốc

Tên món trong ảnh là tên in không dấu. Một số chữ OCR nhầm lẫn (như `BUN SING` so với `BUN SING` trên ảnh, hoặc `GAM ON` thay `CAM ON`). Phần mềm không tự sửa tên OCR dựa vào suy đoán.

| STT | Dòng OCR PSM4 sau lọc thông tin riêng | SL | Thành tiền trên ảnh |
|---|---|---:|---:|
| 1 | BUN SING | 1 | 42.000 |
| 2 | MI GION X CHAY | 1 | 37.000 |
| 3 | MI X GION N | 2 | 80.000 |
| 4 | COM BAT BUU | 4 | 172.000 |
| 5 | SUON CHIEN KDO | 1 | 65.000 |
| 6 | HU TIEU N | 1 | 40.000 |
| 7 | TOM LAN BOT | 1 | 65.000 |
| 8 | PEPSI | 2 | 16.000 |
| 9 | TRA DA | 10 | 20.000 |

Tổng thành tiền các món: **537.000đ**, bằng số dưới nhãn TIEN MAT trên ảnh.

## Hành vi parser đã sửa và giới hạn an toàn

- Trong bố cục có ít nhất 3 dòng hợp lệ bắt đầu bằng số lượng, lấy số đầu dòng làm số lượng, **không** nhầm là số thứ tự của bảng STT. Dòng bảng thực sự `STT Tên SL Đơn giá Thành tiền` vẫn đi theo parser bảng có kiểm tra tích số.
- Chỉ sử dụng số dưới `TIEN MAT` làm bản nháp tổng nếu *không có tổng rõ*, *không có VAT/subtotal*, có món hợp lệ, **và tổng tiền các món khớp hoàn toàn**. Vẫn kèm cảnh báo yêu cầu xác nhận. Nếu không khớp, để `totalVnd=null`.
- Không tự lưu, không cộng VAT hoặc tiền mặt hai lần, không tự làm sạch tên món bằng suy đoán.
- Dòng không phải sản phẩm như điện thoại, mã ca, số bàn và lời cảm ơn phải được loại.

## Kiểm thử tái lập trong PR

- `tests/fixtures/receipt-thien-tan-psm4-redacted.txt` là **đầu ra OCR thực tế đã che thông tin riêng**, không phải text được bịa để test.
- `tests/ReceiptOcrPhotoTest.java` kiểm tra tên cửa hàng, ngày, 9 số lượng, 9 thành tiền, tổng đúng 537.000đ, cảnh báo tổng tiền mặt được suy ra, và các ca tiền mặt lệch/trống.
- Commit kiểm thử `9d1b0f39`: GitHub Actions Java 21 **PASS 42 OCR assertions + PASS model + PASS 23 layout assertions + PASS 30 user-photo assertions**. Log: https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/39421806555
- Kiểm thử parser với text đầu ra đã chạy CI; phần *Tesseract chạy trực tiếp với ảnh gốc* đã được chạy riêng tại môi trường kiểm thử, **không** chạy ảnh trên GitHub vì lý do riêng tư.

## Còn thiếu
- Cần ảnh hóa đơn Việt Nam thứ hai, có thể che số điện thoại/tài khoản/MST để đối chiếu.
- Cần đo chất lượng trên nhiều ảnh thật và toàn bộ luồng UI chọn ảnh → sửa → lưu, trên cùng commit với Quyền/Trung.
- Để tránh sai số, mọi tên món OCR chưa chắc chắn cần xác nhận thủ công; đúng số tiền không có nghĩa là mọi chữ tên món đều đúng.
