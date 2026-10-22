# Phan Trọng Trung — bàn giao tuần 1
Cập nhật ngày 20/10/2026, nhánh `feat/trung-week1-ui`.

PR bàn giao: [#2 — UI, kiểm thử và tài liệu tuần 1](https://github.com/NeyuQ3306/expense-tracker-oop/pull/2) (Draft, chờ nghiệm thu và review).

Xem [biên bản kiểm tra tuần 1 ngày 18/10](docs/trung/ACCEPTANCE_WEEK1.md): lỗi đã sửa, test và tiêu chí còn chờ nhóm nghiệm thu.

## Nội dung đã có trên GitHub
- UI xem/sửa hóa đơn mẫu, nhập hóa đơn và lưu thật qua dịch vụ của Quyền.
- Nhập khoản chi, lịch sử, lọc và thống kê; tổng chỉ cộng tiền từng món một lần.
- Test logic, adapter, UI JavaFX và kiểm tra đọc lại dữ liệu bằng JVM mới trong `tests/`.
- Báo cáo, kịch bản demo, kết quả kiểm thử và 9 ảnh minh chứng trong `docs/trung/`.

## Lấy đúng phiên bản
Clone repository rồi chọn nhánh đã có; không áp dụng lại patch trong ZIP cũ.
```powershell
git clone --branch feat/trung-week1-ui https://github.com/NeyuQ3306/expense-tracker-oop.git
cd expense-tracker-oop
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
$env:JAVAFX_LIB = 'C:\javafx-sdk-21\lib'
.\run-team.cmd
```
Thay hai đường dẫn theo máy. Dùng clone riêng để demo, không dùng thư mục dữ liệu thật.

- **Mẫu Quyền (không lưu)**: 3 món, 2 danh mục, 200.000 VND; cho sửa nhưng không ghi CSV.
- **Hóa đơn (nhập tay/lưu)**: xác nhận để lưu thật. Mẫu UI riêng tại đây là 95.000 VND.
- Chưa nối OCR thật; nút chọn ảnh hiện thông báo chưa ghép OCR. Nhập tay vẫn hoạt động.
- Tiền hóa đơn là VND nguyên; trống là thiếu, 0 là món tặng. Thành tiền đã gồm số lượng.
- Mở lịch sử/thống kê hoặc bấm Lọc / Làm mới để đọc dữ liệu mới.

## Kiểm thử và nghiệm thu
```powershell
.\tests\run-trung-tests.ps1
.\tests\run-trung-week1-ui.ps1
```
Không thao tác vào cửa sổ trong lúc test UI tự động chạy.
Xem [kết quả và giới hạn](docs/trung/TEST_RESULTS.md), [checklist Windows](docs/trung/WINDOWS_ACCEPTANCE.md).
Linux có script tái hiện `tests/run-trung-headless.sh`; cần JDK21, JavaFX21 Linux và Monocle21 bên ngoài repo.

## Tài liệu bàn giao
- [Báo cáo và thiết kế OOP](docs/trung/REPORT.md)
- [Kịch bản demo](docs/trung/DEMO.md)
- [Tích hợp và phụ thuộc PR dữ liệu](docs/trung/INTEGRATION.md)
- [Checklist nối OCR của Đại](docs/trung/OCR_HANDOFF.md)
- [Nội dung PR](docs/trung/PR_DESCRIPTION.md)
- [Ảnh minh chứng](docs/trung/screenshots/)

Quyền sở hữu tầng dữ liệu, Đại sở hữu OCR; phần Trung là UI/thống kê, adapter, test và tài liệu riêng.
Đọc CONTRIBUTING.md; PR dữ liệu #1 phải được review/merge trước PR UI. Đã có minh chứng Windows 19/10; còn chạy cùng bản trên ba máy, review độc lập và OCR thật.

## Chạy đủ kiểm thử Windows trong một lần
```powershell
.\tests\run-trung-windows-ui.cmd
```
Đặt JAVA_HOME/JAVAFX_LIB như trên. Runner mới chạy 31 logic + 26 adapter + 30 dữ liệu + 43 UI + 26 hồi quy và JVM restart. Ghi commit/môi trường, log biên dịch và kết quả vào build/trung-windows-*; classes và dữ liệu riêng mỗi lần.
[Minh chứng đã có](docs/trung/evidence/windows-20261019/README.md) — lần 19/10 chạy 87 và 69 assertion ở hai commit; chưa coi bản runner đủ bộ mới đã PASS Windows.
[Việc còn lại và thứ tự review](docs/trung/WEEK1_REMAINING.md). [Cách nghiệm thu cùng phiên bản](docs/trung/WINDOWS_ACCEPTANCE.md).
