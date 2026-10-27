# Bàn giao phần UI/thống kê tuần 2 — Phan Trọng Trung

Cập nhật 27/10/2026 (giờ Việt Nam). PR: [#11](https://github.com/NeyuQ3306/expense-tracker-oop/pull/11).

## Kết luận trong phạm vi của Trung

Phần UI/thống kê được bàn giao để review và tích hợp. Bản sửa thông báo validation đã đạt kiểm thử tự động và kiểm tra trực tiếp trên máy Windows của Trung. Đây không phải xác nhận toàn bộ tuần 2 của nhóm đã được nghiệm thu hoặc PR đã merge.

Source bản sửa đã kiểm thử: `8383517b4dfa443ecdb618fdda25c440123c3ff2`, trên nền chung `e38c8f2f6e2fef785ddc9b11c34f38404448b2f0`. Commit minh chứng chỉ thêm tài liệu/ảnh, không sửa source.

## Minh chứng tự động sau bản sửa

[Ảnh kết quả chạy trên Windows](evidence/20261026/screenshots/test-results-8383517.png):

- PASS 156 assertions tuần 1, kèm đọc dữ liệu trong JVM mới.
- PASS model contract và 137 assertions OCR/hợp đồng (38 + 23 + 30 + 20 + 16 + 10).
- PASS 34 week-2 OCR UI checks: injected engine, real parser, CSV.
- Tổng các assertions có số đếm: 327; model contract và JVM restart được báo riêng.

Nguồn là ảnh terminal người dùng cung cấp; chưa nhận các file log thô mới sau bản sửa, không tạo hoặc suy diễn log thay thế. Ba thư mục bằng chứng runner in trên ảnh: `build/trung-windows-19762-6469`, `build/quyen-contract-6419-30212`, `build/trung-week2-28883-6000`.

Bộ 424 assertions trước đó thuộc source e38c8f2, không gán cho bản sửa 8383517. Log trước bản sửa đã được lưu riêng tại [hồ sơ kiểm thử trước bản sửa](https://github.com/NeyuQ3306/expense-tracker-oop/blob/f0129d7bc91cd64b6ab4b00fe51c94de4c0fa1f2/docs/trung/week2/ACCEPTANCE_20261026.md).

## Kiểm tra trực tiếp và ảnh gốc

Các ảnh màn hình được giữ nguyên; tên nguồn 20261026 là tên file, một số ảnh sau bản sửa hiển thị ngày mua 27/10/2026.

| Nội dung | Kết quả quan sát | Minh chứng |
|---|---|---|
| Màn hình | 1920x1080, scale 125% | [Cấu hình](evidence/20261026/screenshots/display-125pct.png) |
| Hiển thị | Menu và form hóa đơn hiển thị các điều khiển | [Menu](evidence/20261026/screenshots/main-menu.png), [form](evidence/20261026/screenshots/receipt-window.png) |
| Bản hóa đơn mới | Xóa nội dung bản đang nhập | [Reset](evidence/20261026/screenshots/new-receipt-reset.png) |
| Lưu hóa đơn | Báo lưu thành công, khóa thao tác lưu bản đã lưu | [Lưu](evidence/20261026/screenshots/save-success.png) |
| Lịch sử | Hai giao dịch, tổng 70000 VND | [Lịch sử](evidence/20261026/screenshots/history-70000.png) |
| Thống kê | Ăn uống 55000, Học tập 15000; tổng 70000 | [Thống kê](evidence/20261026/screenshots/statistics-70000.png) |
| Lọc danh mục | Học tập: một giao dịch, 15000 | [Bộ lọc](evidence/20261026/screenshots/category-filter.png) |
| Tìm không có kết quả | Không giao dịch, tổng 0 | [Kết quả rỗng](evidence/20261026/screenshots/empty-results.png) |
| Đóng và mở lại app | Vẫn hai giao dịch, tổng 70000; người dùng xác nhận đã đóng toàn bộ app và chạy lại | [Khởi động lại](evidence/20261026/screenshots/history-after-restart.png) |
| Bản sửa: chặn tổng lệch | Một món 10000, tổng hóa đơn 10002: báo lỗi khác tổng | [Trước sửa dữ liệu](evidence/20261026/screenshots/validation-blocks-mismatch.png) |
| Bản sửa: bỏ thông báo validation cũ | Sửa tổng về 10000 trước khi lưu: tổng khớp và status đổi thành lời nhắc xác nhận lại | [Sau sửa dữ liệu](evidence/20261026/screenshots/validation-cleared-after-edit.png) |

Các kiểm tra lịch sử/thống kê/khởi động lại ở bảng được thực hiện trước bản sửa, trên nền e38c8f2. Hai hàng cuối cùng kiểm tra sau bản sửa 8383517. Không có ảnh xác nhận đã lưu hóa đơn thử 10000; không tính đây là một lần lưu thành công mới.

## Phần phối hợp còn lại

- Quyền review PR #11 và tích hợp vào nhánh chung; kết quả của Trung không thay thế approval độc lập.
- Độ chính xác OCR ảnh hóa đơn thật cần Đại phối hợp đánh giá. Tests dùng engine tiêm vào và parser/CSV không chứng minh độ chính xác nhận dạng ảnh thật.
- Chưa chốt đầy đủ kiểm tra thủ công giữ nguyên mọi trường của draft khi hủy OCR: ảnh trước đó không đủ giải thích ngày/cảnh báo còn lại. Không đánh dấu PASS mục này chỉ từ ảnh.
- Log thô sau bản sửa có thể bổ sung từ ba thư mục runner nêu trên nếu nhóm yêu cầu; hiện ảnh terminal đã được đưa vào PR.

Không có thao tác merge, sửa dữ liệu CSV của người dùng hoặc xóa file dùng chung trong đợt bổ sung minh chứng này.
