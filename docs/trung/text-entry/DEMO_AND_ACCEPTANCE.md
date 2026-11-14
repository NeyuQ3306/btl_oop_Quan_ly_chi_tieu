# Kịch bản Trung thao tác cùng Quyền và Đại

## Buổi diễn tập 10 phút

| Thời gian | Người nói | Trung thao tác |
|---|---|---|
| 0–1 phút | Quyền | Mở menu, giới thiệu hai cách nhập cùng yêu cầu duyệt trước lưu |
| 1–4 phút | Đại | Chọn ảnh MINISTOP thật, chụp bản nháp trước sửa, sửa đúng theo ảnh, lưu và xem lịch sử |
| 4–7 phút | Quyền | Mở Nhập bằng câu, nhập ca ba khoản, chọn nghìn ở dòng xăng, kiểm tra 205.000đ rồi lưu |
| 7–9 phút | Đại và Quyền | Mở lịch sử/thống kê, giải thích giới hạn parser và cơ chế lưu nguyên nhóm |
| 9–10 phút | Cả nhóm | Dự phòng thao tác chậm hoặc câu hỏi |

Hiện chưa nối #22: chỉ trình diễn phân tích/sửa. Không nói “đã lưu” và không dùng
bộ lưu giả lập trong bài demo chính. Bổ sung slide phụ trong thư mục này vào #18
sau review, cập nhật trạng thái sau khi tích hợp thật.

## Các câu thao tác và đáp án đối chiếu

Cố định ngày tham chiếu 13/11/2026 cho bộ nghiệm thu (ngày hiện tại của app mặc định khác).

1. `Hôm qua ăn sáng 35k, đổ xăng 50, mua sách 120k`.
   Ba dòng 12/11/2026. Dòng xăng chưa có VND, chọn nghìn để có 50.000.
   Tổng 205.000đ; Food 35.000, Transportation 50.000, Education 120.000.
2. `Thứ hai tuần trước mua sách 1 triệu 2, hôm nay ăn trưa 50 nghìn`.
   Ngày 02/11/2026 và 13/11/2026, tiền 1.200.000 và 50.000.
3. `mua 2 sách 120k`: giữ cảnh báo số tiền mơ hồ cho đến khi người dùng duyệt.
4. Sửa một dòng rồi gây lỗi parser: dữ liệu sửa phải còn nguyên.
5. Sau khi có #22, thử nhấn lưu hai lần, lỗi ghi và retry, đóng/mở ứng dụng.
   Số khoản tăng đúng 3, tổng tăng đúng 205.000, ngày/danh mục từng dòng đúng.
   Một dòng sai phải khiến sổ không thay đổi. Ghi nhận bằng dữ liệu trước/sau thực.

## Laptop và OCR: còn chờ thực hiện

Ghi vào bản ghi nghiệm thu riêng, không sửa kết quả test Linux thành kết quả laptop:

- SHA chạy: CHƯA GHI NHẬN
- Windows/JDK/JavaFX/Tesseract/Python: CHƯA GHI NHẬN
- Trạng thái ghép #20/#21/#22/#23/#24: CHƯA GHI NHẬN
- Đường ảnh có dấu và khoảng trắng: CHƯA THỬ TRÊN LAPTOP
- MINISTOP trước sửa: CHƯA CHỤP LƯỢT MỚI
- Chuẩn đối chiếu từ phân công: 3 món, mỗi món SL 1, 4.000 + 13.000 + 6.000 = 23.000đ
- Các trường sửa tay: CHƯA GHI NHẬN, tuyệt đối không điền sẵn đáp án vào parser
- Tổng/số dòng lịch sử trước, sau lưu, sau mở lại: CHƯA GHI NHẬN
- Ảnh biểu đồ sau lưu OCR và nhập chữ: CHƯA CHỤP
- Diễn tập với hai người nói: CHƯA THỰC HIỆN

Ảnh cần chụp riêng cho OCR và nhập chữ: bản nháp, sau chỉnh, lịch sử sau lưu,
lịch sử sau mở lại, thống kê. Giữ riêng dữ liệu cá nhân, chỉ chia sẻ ảnh đã ẩn thông tin.

## Giải thích phần OOP của Trung

- TextEntryWindow phụ thuộc Parser/Saver qua interface, không tự đọc ghi CSV.
- TextEntryDraft/Line là snapshot bất biến, mỗi dòng có ngày riêng.
- TextEntrySaveAttempt quản lý vòng đời một lần lưu và giữ snapshot cho retry.
- JavaFX Task chạy phân tích/lưu ngoài UI thread, kết quả cập nhật trên FX thread.
- Bộ lưu mới có thể được thay bằng adapter mà không viết lại bảng chỉnh sửa.
