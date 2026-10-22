# OCR tuần 1 — đối chiếu review bố cục hóa đơn (20/10/2026)

## Mục tiêu PR #4
- Parser có xử lý đơn vị bán, ngày, loại trừ thông tin người mua/tài khoản/MST/mã hóa đơn khỏi merchant và item.
- Nhận diện cơ bản bảng STT / tên / SL / đơn giá / thành tiền khi OCR đã phân tách đúng các cột thành chữ theo dòng.
- Số lượng dạng BigDecimal, thành tiền cả dòng dạng Long nullable; nếu SL × đơn giá khác thành tiền thì giữ null và warning.
- Phân biệt tiền hàng trước thuế, VAT và tổng thanh toán. **Không** cộng VAT thành một món chi tiêu. Khi tổng món mới bằng tổng trước VAT thì cảnh báo cần chốt phương án phân bổ/giảm giá trước khi lưu với Quyền.
- Không tự điền giá trị thiếu; không cam kết đọc mọi loại hóa đơn, đặc biệt bảng bị OCR phá bố cục.

## Giới hạn và xác minh
Bộ \`ReceiptOcrLayoutTest\` là dữ liệu TEXT **mô phỏng từ các bố cục**, không phải ảnh hóa đơn thực tế. Không dùng các bài test này để tuyên bố OCR đã đọc được ảnh tiếng Việt nào. Kết quả đã công bố của 5 hóa đơn Malaysia là thử nghiệm riêng, không đại diện cho khả năng đọc VAT/hóa đơn Việt Nam.

## Bàn giao ảnh cần đối chiếu
Đại cần nguồn 2 hóa đơn người dùng đã gửi cho nhóm (ảnh đã che thông tin nhạy cảm), text OCR thô thực tế và nhãn đúng của ngày/cửa hàng/SL/đơn giá/tổng/VAT. Chưa có 2 ảnh này trong PR #4 nên chưa thể xác định lỗi gốc ở OCR hay parser.

## Hợp đồng
Dùng model bất biến của Quyền \`ReceiptDraft\`/\`ReceiptItemDraft\`. OCR không ghi CSV, UI phải cho sửa và kiểm tra validation. Chưa nối trực tiếp nút chọn ảnh của Trung từ PR này; đó là tích hợp liên nhánh cần review.

## Cách kiểm tra
GitHub Actions \`dai-ocr-test.yml\` biên dịch Java 21 và chạy \`ReceiptOcrWeek1Test\`, \`OcrContractCompileTest\` và \`ReceiptOcrLayoutTest\`.

### Những gì parser cố ý không làm
- Không dùng \`totalVnd\` để tự ý tạo món VAT hoặc tự chia VAT vào từng món.
- Không coi text OCR bị mất dòng/cột là số liệu tin cậy.
- Không tự gán merchant = người mua, số tài khoản, mã số thuế.
- Khi lệch tổng hoặc thiếu giá trị, trả warning và để Quyền/Trung kiểm tra trước khi lưu.
