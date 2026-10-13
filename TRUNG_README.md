# Phan Trọng Trung — bàn giao tuần 1 (08/10/2026)

Đã hoàn thiện code UI/thống kê và ghép thử dịch vụ lưu của Quyền. Bản này có lưu hóa đơn thật; chưa có OCR thật. Đã chạy Java 21/JavaFX 21 trên Linux headless, chưa xác nhận chạy Windows hoặc được nhóm review.

## Chạy bản ZIP

Giải nén vào thư mục riêng, mở PowerShell ở thư mục có `run-team.cmd`. Không chép đè lên thư mục đang chứa dữ liệu thật.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
$env:JAVAFX_LIB = 'C:\javafx-sdk-21\lib'
.\run-team.cmd
```

Thay hai đường dẫn bằng đường dẫn thực tế trên máy, không ghi cứng vào script.

- **Mẫu Quyền (không lưu)**: hiển thị ReceiptDraft chung gồm 3 món, 2 danh mục, 200.000 VND; sửa ngày/cửa hàng/tên/số lượng/thành tiền/danh mục, thêm/xóa món. Xác nhận ở đây không ghi CSV.
- **Hóa đơn (nhập tay/lưu)**: nhập hóa đơn rồi xác nhận để lưu thật. Chưa ghép OCR nên nút chọn ảnh bị khóa. Nút “Nạp 3 món mẫu” tại màn này nạp mẫu UI riêng 95.000 VND; xác nhận sẽ lưu mẫu đó thật, chỉ dùng trong thư mục thử nghiệm.
- Nhập khoản chi cũ, quản lý danh mục, mục tiêu tiết kiệm vẫn có trong menu. Ghi chú giữ nguyên Unicode, dấu phẩy, nháy, xuống dòng.
- Mở lịch sử/thống kê hoặc bấm **Lọc / Làm mới** để đọc dữ liệu mới. Bộ lọc ngày gồm cả ngày đầu/cuối, danh mục và nội dung. Tổng chỉ cộng tiền từng món một lần.

Tiền hóa đơn mới dùng VND nguyên. Ô tiền trống nghĩa là thiếu, `0` là món tặng và phải xác nhận; số âm, sai định dạng hoặc lệch tổng bị chặn. Thành tiền đã gồm số lượng, không nhân lại.

## Kiểm thử

```powershell
.\tests\run-trung-tests.ps1
.\tests\run-trung-week1-ui.ps1
```

Script thứ hai mở các cửa sổ JavaFX tự động; đừng thao tác vào chúng trong lúc chạy. Dữ liệu thử và ảnh nằm trong thư mục `build/trung-week1-run-...` riêng. Các script PowerShell đã rà soát nhưng chưa thực thi trên Windows; nếu chính sách máy chặn script, dùng các lệnh Java trong script theo chính sách của trường.

Kết quả đã chạy: 31 logic UI + 26 tích hợp adapter + 30 dữ liệu của Quyền + 41 kiểm tra UI; thêm kiểm tra đọc lại bằng JVM mới: 10 dòng, 307.530,50 VND. Xem `docs/trung/TEST_RESULTS.md`.

## Nguồn và đưa vào Git

Bản ghép dùng main `a7046b9e8c32a89b121e2b3372184f728f249a9a` và code nhánh `feat/quyen-week1-data` tại `3886a1629f7276fc7ce0cfcef1672df147d174ea`. Các file dữ liệu của Quyền được lấy nguyên bản; nhánh đó chưa merge. ZIP không chứa lịch sử Git và không thay thế clone của nhóm.

Đọc CONTRIBUTING.md. Với clone sạch, tạo nhánh của Trung từ phiên bản dữ liệu đang dùng:

```powershell
git fetch origin
git switch -c feat/trung-week1-ui 3886a1629f7276fc7ce0cfcef1672df147d174ea
# Chép TRUNG_SOURCE.patch từ ZIP vào clone rồi:
git apply --check TRUNG_SOURCE.patch
git apply TRUNG_SOURCE.patch
```

Patch chỉ gồm source/test của Trung, dựa trên đúng commit dữ liệu trên. Không dùng patch cũ ngày 06/10. Nếu kiểm tra lỗi, dừng và đối chiếu; không ghi đè source Quyền hoặc force-push. Chép thêm `TRUNG_README.md` và `docs/trung/` sau khi đối chiếu các đường dẫn đã có. README_TEAM.md có thể thêm liên kết tài liệu qua review riêng.

Chạy test, xem `git diff`, stage từng file cần thiết. Phối hợp Quyền merge PR dữ liệu trước rồi cập nhật nhánh Trung theo main; PR UI cần ít nhất một review. Chưa push, mở PR hay merge trong lần bàn giao này.

## Tài liệu hiện hành

- `docs/trung/REPORT.md`: báo cáo phần Trung và sơ đồ lớp.
- `docs/trung/DEMO.md`: kịch bản thao tác tuần 1.
- `docs/trung/INTEGRATION.md`: nối model/lưu thật và điểm chờ OCR.
- `docs/trung/TEST_RESULTS.md`, `screenshots/`: bằng chứng chạy.
- `docs/trung/PR_DESCRIPTION.md`: nội dung PR dự thảo.
- `docs/trung/archive-20261006/`: Word, slide và tài liệu cũ, chỉ để tham khảo lịch sử; không phải bản báo cáo hiện hành.

Để nhóm nghiệm thu tuần 1: Trung chạy trên Windows/JDK 21, ghi kết quả và nhờ một thành viên review; Quyền/Đại xác nhận hợp đồng chung. OCR thật và kiểm thử OCR là phần tích hợp tiếp theo, không phải bằng chứng đã hoàn thành ở bản này.
