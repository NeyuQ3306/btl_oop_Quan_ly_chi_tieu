# Kịch bản UI/thống kê tuần 2 — Phan Trọng Trung

Thời lượng gợi ý 5–7 phút cho phần Trung. Chuẩn bị clone demo riêng, bộ ảnh được phép chia sẻ, dữ liệu CSV mẫu sạch và video/ảnh dự phòng. Không xóa dữ liệu đang dùng để ép tổng về một con số.

| Thời gian | Thao tác | Giải thích |
|---|---|---|
| 0:00–0:45 | Mở menu, Hóa đơn (OCR / nhập tay) | UI nhận kết quả OCR rồi cho sửa; chưa xác nhận thì chưa ghi chi tiêu |
| 0:45–2:00 | Chọn ảnh thật trong bố cục nhóm hỗ trợ | Đang đọc có trạng thái chờ/hủy; chỉ ra trường đọc đúng và trường cần sửa |
| 2:00–3:00 | Sửa ngày, tổng, tên/tiền/danh mục; thêm hoặc xóa dòng bị nhận sai | Giữ thông tin thiếu để người dùng kiểm tra; thành tiền đã gồm số lượng |
| 3:00–3:45 | Cố ý lệch tổng 1đ, bấm lưu; sửa lại rồi xác nhận | Chặn sai tiền; chỉ ghi các món một lần |
| 3:45–4:45 | Mở lịch sử/báo cáo, đối chiếu hai danh mục và tổng | Tổng sau lưu = tổng trước + tổng món vừa xác nhận; không cộng thêm tổng bill |
| 4:45–5:30 | Đóng/mở app | CSV giữ dữ liệu, không tự nhân đôi |
| 5:30–7:00 | Giải thích lớp và test; nếu đủ thời gian thử lỗi OCR/nhập tay | Nêu giới hạn OCR, minh chứng và phần từng thành viên |

## Nội dung 5 slide phần Trung

1. **Phạm vi và đóng góp:** JavaFX, sửa/xác nhận hóa đơn, lịch sử/thống kê; kế thừa source MIT đã ghi trong README nhóm.
2. **Luồng người dùng:** ảnh → đọc nền → kiểm tra/sửa → xác nhận → lưu → lịch sử/thống kê. Đính kèm ảnh thật sau nghiệm thu, không dùng ảnh test giả làm OCR thật.
3. **Thiết kế OOP:** ReceiptOcrBindings ghép interface ReceiptExtractor của Đại, ReceiptUiPorts của UI và ReceiptStorageAdapter nối dịch vụ Quyền. ReceiptEditorState tách trạng thái/kiểm tra dữ liệu khỏi control. Chỉ giải thích kế thừa/đóng gói/đa hình bằng code thực tế.
4. **Tính đúng và phản hồi lỗi:** không chạy OCR trên FX thread; hủy; bảo toàn form khi lỗi; null khác 0; lệch tổng; lưu lặp và UUID.
5. **Kết quả và hạn chế:** tách 321 kiểm tra tự động Linux khỏi số ảnh OCR thật. Bổ sung kết quả Windows/hai máy sau khi có; nêu lỗi OCR/VAT còn chưa hỗ trợ.

## Câu hỏi cần hiểu

- Vì sao dùng interface? Form không phải biết cách engine đọc ảnh hoặc cách saver ghi CSV; test có thể thay engine để tạo lỗi có kiểm soát.
- Vì sao dùng Task? OCR/I/O chạy ngoài JavaFX Application Thread; callback cập nhật control trên FX thread.
- Hủy có mất dữ liệu không? Task bị hủy; kết quả không nạp vào form, bản cũ còn nguyên.
- OCR đọc sai thì sao? Hiện cảnh báo, sửa/thêm/xóa món và ngày/tổng; kiểm tra hợp lệ trước lưu. Không cam kết quét chính xác mọi hóa đơn.
- Vì sao không lưu tổng bill thêm một dòng? Các dòng món đã phân bổ đủ tổng; ghi thêm tổng sẽ cộng trùng.
- Chống lưu hai lần ở đâu? UI khóa sau thành công; ReceiptSaveAttempt giữ snapshot/UUID khi retry; ReceiptService/ExpenseCsvStore kiểm tra mã yêu cầu.

## Hồ sơ demo cập nhật 24/10

Dùng [hướng dẫn](USER_GUIDE.md), [nội dung slide](SLIDES_TRUNG.md) và [biên bản thực tế](evidence/windows-20261024/README.md). Windows đã có 317 kiểm tra PASS tại 8731597; không dùng số Linux 321 thay Windows. Hóa đơn 590000 được sửa tay sau OCR lỗi, không trình bày là OCR tự nhận đúng. Minh chứng hai máy/cùng SHA vẫn cần Quyền đối chiếu.
