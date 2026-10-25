# Đại — OCR tuần 2

Phát triển trên `main` c29d1804da1e857dc4d4d3c20c9fd501218aec8d. Nhánh `feat/dai-ocr-week2`, PR vào main để Quyền review; không tự chốt v0.2. UI tuần 2 của Trung ở PR #6, được kiểm tra kết hợp riêng, không sao chép thay đổi UI vào PR OCR.

## Phần đã triển khai

- Nhận bảng `SL ĐGiá CK TTiền`, CK bằng 0; tách dòng tên và dòng số liền kề trong bảng đã nhận diện. Kiểm tra số lượng × đơn giá = thành tiền; không tự sửa số OCR sai để làm tổng khớp.
- Nếu bảng bị mất cột: giữ tên món để người dùng sửa, số lượng/thành tiền để trống và có cảnh báo. CK khác 0 chưa được phân bổ tự động.
- Nhận tổng có dấu chấm cuối sau số VND phân nhóm; vẫn từ chối số âm, ngoại tệ, thập phân và tổng mâu thuẫn.
- Bỏ dòng địa chỉ có số nhà/quận, URL và dòng ngày khỏi món; nhận ký tự viền `|` trước nội dung.
- Tách stdout UTF-8 khỏi stderr Tesseract. Chẩn đoán không được đưa vào parser. Cả hai pipe được đọc đồng thời, giới hạn tổng output; giữ timeout/hủy như hợp đồng hiện có.
- Runner Windows dùng ProcessStartInfo đọc UTF-8 hai pipe, tránh lỗi `java -version` và ký tự tiếng Việt hỏng trong Windows PowerShell 5.1. File PS1 có BOM.
- Bộ hồi quy tuần 2, ảnh tổng hợp để thử cài đặt, công cụ đo theo đáp án thủ công. Danh mục vẫn chỉ là gợi ý, người dùng xác nhận trước khi lưu.

## Chạy trên máy Đại

Trong PowerShell, tại clone dự án; cất thay đổi đang làm trước khi chuyển nhánh:

```powershell
git fetch origin
git switch feat/dai-ocr-week2
git pull --ff-only origin feat/dai-ocr-week2
$env:TESSERACT_CMD = 'C:\Program Files\Tesseract-OCR\tesseract.exe'
powershell -NoProfile -ExecutionPolicy Bypass -File .\tests\run-dai-windows.ps1 -PhotoFolder .\private-photos -IncludeDetails
```

Cần JDK 21, Tesseract có `vie` và `eng`. Đường dẫn Tesseract bên trên là ví dụ; dùng đường dẫn đã cài. Chỉ cần chạy lại trên máy thật khi nghiệm thu phiên bản tuần 2, không dùng log tuần 1 thay cho phiên bản mới.

Mặc định PSM 4. Nếu ảnh là một khối chữ đều, có thể thử `$env:TESSERACT_PSM = '6'`; chỉ nhận 4/6/11. Ghi chế độ cùng kết quả, không chọn lại theo đáp án từng trường. Xóa cấu hình thử bằng `Remove-Item Env:TESSERACT_PSM -ErrorAction SilentlyContinue`. Chưa có tự động chọn bố cục hoặc sửa chữ bị OCR sai.

Log nằm ở `build/dai-windows/`; chi tiết ảnh giữ cục bộ. Không đưa ảnh, đáp án riêng, log chi tiết lên Git. Chỉ chia sẻ bản đã kiểm tra/ẩn thông tin.

## Bảng đo ảnh thật

Xem [EVALUATION.md](EVALUATION.md). Chỉ ảnh có đáp án người đọc kiểm chứng mới được tính độ đúng. Công cụ không coi việc OCR trả về một object là ảnh đạt. Cần bổ sung ảnh WinMart gốc đang lỗi: ảnh chụp màn hình nhận xét không đủ để đo và sửa trường hợp đó.

## Giới hạn và nghiệm thu cùng Trung/Quyền

Hỗ trợ có điều kiện: hóa đơn VND rõ nét, hàng một dòng hoặc tên + dòng số liền kề trong bảng nhận diện. VAT/phí/chiết khấu chưa tự phân bổ; tổng món lệch bill phải được người dùng sửa. Không có cam kết đúng mọi hóa đơn siêu thị, ảnh nghiêng/mờ, tên nhiều dòng hoặc OCR mất cột.

Đã thử lại ảnh demo cục bộ: đọc được ngày và tổng, giữ các tên món nhận dạng được để sửa; phần món vẫn có lỗi nên **chưa đạt nghiệm thu ảnh thật**. Không suy từ ảnh tổng hợp hay unit test thành độ chính xác WinMart.

Trước khi nhóm chốt v0.2:
1. Đo bộ 10–15 ảnh đã kiểm tra đáp án, báo đúng/sai và số trường sửa. Có ảnh chưa dùng chỉnh parser.
2. Ghép PR này với PR #6 sau review của Quyền; chọn ảnh thật → OCR → sửa/thêm/xóa món → xác nhận → lưu → lịch sử/thống kê → mở lại app. Kiểm tra hai danh mục, không tính trùng tổng.
3. Thử trên ít nhất hai máy; ghi commit, môi trường và phần phải sửa tay. CI Linux/Windows không thay thế nghiệm thu thao tác trên hai máy nhóm.
4. Trung chụp luồng UI; Đại cung cấp kết quả OCR và giới hạn; Quyền điều phối bản nộp. Chưa merge hoặc công bố đã xong tuần 2 khi các mục này chưa có bằng chứng.


## Bổ sung theo review Quyền — 25/10/2026

Đã có bộ **ReceiptVQA-12: 12 ảnh VND thật, 19 dòng món**, đáp án đọc trực tiếp và báo cáo chi tiết. Xem [bàn giao và kết quả](REVIEW_20261025.md) và [nguồn, giấy phép, lệnh chạy](../../../tests/fixtures/receiptvqa-12/README.md). Đáp án chờ nhóm review độc lập; chất lượng OCR chưa đạt và chưa nghiệm thu hai laptop. Công cụ `DaiOcrBatchReport` xuất từng trường sai/thiếu và số dòng cần thêm/xóa; không thay đổi thuật toán OCR.
