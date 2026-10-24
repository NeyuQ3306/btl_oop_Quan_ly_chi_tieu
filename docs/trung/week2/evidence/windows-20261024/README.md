# Nghiệm thu hóa đơn thật — Trung, 24/10/2026

## Phạm vi và phiên bản

Thao tác do Phan Trọng Trung thực hiện trên Windows, ảnh gửi trong cuộc trò chuyện. Phiên bản được hướng dẫn checkout: bản tích hợp PR #8, `d47560998067d6b87d94f54cb52d948b12a3b201`. Ảnh giao diện không chứng minh SHA/working tree; chưa có log môi trường mới để xác minh độc lập phiên bản chạy. Không dùng số PASS của CI thay cho kết quả máy Trung.

Ảnh nguồn là hóa đơn chụp được người dùng cung cấp (tên file bắt đầu Nhung-to-hoa-don-moc-tien...), không phải giao dịch cá nhân được xác minh. Hóa đơn ghi THE NOODLE HOUSE - 225NVT, ngày 16/03/2022, món Phở gà Đệ nhất Tràng An, số lượng 2, đơn giá 295000, thành tiền/tổng 590000 VND. Không đưa ảnh nguồn bên thứ ba vào repo; bảng dưới ghi dữ liệu đối chiếu.

## OCR trước sửa — chưa đạt

| Trường | Theo ảnh hóa đơn | Kết quả form |
|---|---|---|
| Cửa hàng | THE NOODLE HOUSE - 225NVT | Nhầm mã hóa đơn và nhân viên |
| Ngày | 16/03/2022 | Trống |
| Tổng | 590000 VND | Trống |
| Món | Phở gà Đệ nhất Tràng An, SL 2, thành tiền 590000 | Không có dòng |

Form có cảnh báo thiếu ngày/tổng. Chưa có raw OCR để phân biệt lỗi Tesseract và parser; không kết luận nguyên nhân chỉ từ screenshot.

![Kết quả OCR trước sửa](ocr-before-correction.png)

## Sửa tay, lưu, thống kê và khởi động lại

Người dùng được hướng dẫn sửa cửa hàng/ngày/tổng và thêm một món, SL 2, thành tiền 590000, danh mục Ăn uống. Không có ảnh form đã sửa trước lưu, nên không khẳng định độc lập việc lưu merchant/SL từ ảnh lịch sử.

| Bước | Minh chứng | Kết quả quan sát |
|---|---|---|
| Lưu và mở lịch sử | history-after-save.png | 1 giao dịch, ngày 2022-03-16, 590000 VND, Ăn uống, đúng tên món |
| Mở báo cáo | report-after-save.png | 1 giao dịch, tổng 590000; Ăn uống 590000 |
| Đóng toàn bộ app và mở lại | history-after-restart.png + xác nhận người thao tác | 1 giao dịch, cùng ngày/tên món/danh mục, tổng 590000; ô lọc trống |

Trung xác nhận bằng văn bản “đã đóng và mở lại” sau khi được hướng dẫn chạy lại run-team.cmd. Bước restart được ghi theo xác nhận này kèm ảnh; ảnh riêng lẻ không tự chứng minh một tiến trình mới.

![Lịch sử sau lưu](history-after-save.png)
![Báo cáo sau lưu](report-after-save.png)
![Lịch sử sau mở lại](history-after-restart.png)

## Kết luận và bàn giao

Luồng ảnh thật → sửa tay → lưu → lịch sử/báo cáo → mở lại đã được người dùng thực hiện; các kết quả quan sát nêu trên đạt. OCR ảnh này chưa đạt, cần sửa tay toàn bộ trường nghiệp vụ. Không coi đây là tỷ lệ OCR đúng hoặc nghiệm thu bộ ảnh.

- Trung: bổ sung hồ sơ và hướng dẫn dựa trên bằng chứng này; sửa UI nếu review phát hiện lỗi.
- Đại: thu raw OCR, phân tích lỗi tên cửa hàng/ngày/tổng/món và đánh giá bộ ảnh có đáp án.
- Quyền: review, đối chiếu cùng phiên bản giữa các máy, điều phối tích hợp hồ sơ từ nhánh Trung. Chưa tự merge/chốt v0.2.
- Cả nhóm: thống nhất phạm vi VAT/giảm giá, review chéo và báo cáo cuối.
