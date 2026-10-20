# Báo cáo kiểm thử OCR tuần 1 — Văn Đại

Ngày chạy: 20/10/2026. Nhánh: `feat/dai-ocr-week1`.

## 1. Kiểm thử Java

- GitHub Actions [Java test — PASS](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/39362984772): biên dịch Java 21 và chạy `ReceiptOcrWeek1Test` thành công.
- Lần đầu thất bại ở `AssertionError: total` do thiếu nhận dạng nhãn `Tong tien` không dấu; đã sửa và chạy lại thành công.
- Đây là kiểm thử mô-đun, không phải xác nhận JavaFX toàn ứng dụng hoặc Windows thực tế.

## 2. Kiểm thử 5 ảnh hóa đơn quét thật

- Tập ảnh: SROIE công khai, [metatatt/sorie](https://github.com/metatatt/sorie/tree/master/data), cặp `data/img/{000..004}.jpg` và `data/key/{000..004}.json`.
- Nguồn là ảnh hóa đơn từ Malaysia. Bộ SROIE có làm mờ một số thông tin nhạy cảm; chúng tôi không tạo/khẳng định đã che mọi thông tin bổ sung.
- GitHub Actions [benchmark — log và artifact](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/39362984832) đã chạy Tesseract OCR thật và adapter Java.
- Artifact chứa 5 ảnh, nhãn, text OCR, `results.json` và `report.md`; không commit ảnh vào repo.
- Tesseract CLI OCR thô dùng `eng --psm 6`; adapter Java dùng `vie+eng --psm 6`.
- Định nghĩa: tỷ lệ tên cửa hàng = tỷ lệ từ khóa (>=3 ký tự) trong tên nhãn xuất hiện trong OCR thô đã chuẩn hóa. Ngày/tổng là so khớp chuỗi trực tiếp với OCR thô, không phải độ chính xác parser.

| Ảnh | Từ khóa cửa hàng | Ngày có trong OCR | Tổng có trong OCR | Java ngày | Java totalVnd | Món Java |
|---|---:|---|---|---|---:|---:|
| 000 | 100% | Có | Có | 2018-12-25 | 0 | 2 |
| 001 | 75% | Có | Có | 2018-10-19 | 0 | 3 |
| 002 | 100% | Có | Có | Thiếu | 0 | 2 |
| 003 | 100% | Có | Có | 2018-12-25 | 0 | 5 |
| 004 | 33% | Có | Có | Thiếu | 0 | 6 |

- Trung bình từ khóa cửa hàng: **81,7%**.
- OCR thô chứa ngày: **5/5**; tổng tiền: **5/5**.
- Parser Java tách đúng ngày theo nhãn: **3/5**. Hai ngày còn lại thuộc định dạng năm 2 chữ số chưa hỗ trợ.
- Parser Java trích xuất tổng VND hợp lệ: **0/5** vì đây là hóa đơn RM với số tiền thập phân, ngoài phạm vi xử lý VND hiện tại. Không nên tính là tỷ lệ chính xác tổng VND trên ảnh Việt Nam.
- Số món Java là các dòng được heuristic nhận diện, **chưa có nhãn từng món để tính precision/recall**, không khẳng định đúng.
- Không được ngoại suy số liệu này sang hóa đơn Việt Nam.

## 3. Các phần còn thiếu để nghiệm thu tuần 1

- Chưa có 5 ảnh hóa đơn **Việt Nam** được che dữ liệu cá nhân và đáp án ngày/tổng/từng món.
- Chưa đo được chính xác tỷ lệ đúng tổng tiền VND, từng món và phân loại danh mục trên ảnh Việt Nam.
- Chưa xác minh chạy JavaFX trên máy Windows của nhóm.
- Phần xử lý OCR trong giao diện cần được chạy bất đồng bộ để không treo giao diện, thuộc giai đoạn tích hợp với Trung/Quyền.

Kết luận: **Java unit tests đạt; đã thực nghiệm OCR trên 5 ảnh thật và báo cáo minh bạch hạn chế, nhưng chưa đủ bằng chứng nghiệm thu OCR hóa đơn Việt Nam.**
