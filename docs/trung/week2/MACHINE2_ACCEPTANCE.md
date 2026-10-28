# Trung — chuẩn bị nghiệm thu máy 2

Cập nhật 24/10/2026 theo [quy trình chung của Quyền](https://github.com/NeyuQ3306/expense-tracker-oop/blob/40db7be220ca6084ffd85af6b635ff5fbe393181/docs/quyen/week2/TWO_MACHINE_ACCEPTANCE.md).

## Cập nhật điều phối 25/10/2026

Đã ghép bản bàn giao vào PR #8 và CI Windows PASS. **SHA chung được công bố: 34f0088261446b8eb64501ace62e4bf2741f9584**. Xem [biên bản tích hợp](../../quyen/week2/INTEGRATION_20261025.md) và [quy trình chung cập nhật](../../quyen/week2/TWO_MACHINE_ACCEPTANCE.md). Nội dung “chờ SHA” bên dưới ghi trạng thái chuẩn bị ngày 24/10; nay dùng SHA này để thực chạy và điền biên bản. Chưa có xác nhận máy Trung đã chạy đợt mới.

## Trạng thái chuẩn bị ngày 24/10

- Quyền đã APPROVE PR #6 tại aacf186; chấp thuận phần UI/hồ sơ, không phải chốt toàn bộ tuần 2.
- SHA nghiệm thu chung: **CHƯA CHỐT**. Chờ Quyền tích hợp thay đổi đã review vào PR #8 và công bố SHA đầy đủ sau kiểm tra.
- Chưa chạy đợt hai máy. Không gán log/ảnh cũ thành kết quả đợt mới.
- Nội dung slide hiện là bản nháp. Word/PPTX cuối làm sau khi app ổn định, dùng ảnh bản cuối.
- Các bổ sung trong commit tài liệu này không đổi code/test; Quyền lấy kèm hồ sơ khi tích hợp.

## Khi Quyền công bố SHA

Dùng clone kiểm thử riêng, bảo toàn CSV hiện có. Checkout đúng SHA và kiểm tra source sạch; không dùng HEAD nhánh riêng. Đặt JAVA_HOME/JAVAFX_LIB/TESSERACT_CMD theo máy Trung.

Thu log môi trường trước runner trong PowerShell tại gốc clone:

~~~powershell
$trungEvidence = Join-Path $env:USERPROFILE ("Downloads\Trung-week2-machine2-" + (Get-Date -Format "yyyyMMdd-HHmmss"))
New-Item -ItemType Directory -Path $trungEvidence -ErrorAction Stop | Out-Null
Start-Transcript -Path (Join-Path $trungEvidence 'session.txt')
Get-Date -Format o
git rev-parse HEAD
git status --short
Get-CimInstance Win32_OperatingSystem | Select-Object Caption, Version, OSArchitecture
& "$env:JAVA_HOME\bin\java.exe" -version
& "$env:JAVA_HOME\bin\javac.exe" -version
Test-Path "$env:JAVAFX_LIB\javafx.controls.jar"
& $env:TESSERACT_CMD --version
& $env:TESSERACT_CMD --list-langs
~~~

Đối chiếu SHA với thông báo Quyền trước khi chạy tiếp. Ghi phiên bản JavaFX từ SDK/log runner, DPI trong Settings → System → Display → Scale và kích thước cửa sổ. Nếu thiếu môi trường hoặc có thay đổi source thì xử lý trước, không coi là đạt.

~~~powershell
.\tests\run-quyen-week2.cmd
$trungRunnerExit = $LASTEXITCODE
"Runner exit code: $trungRunnerExit"
Stop-Transcript
Write-Host "Thu muc log: $trungEvidence"
~~~

Lưu cả các thư mục evidence runner in ra, không chỉ session.txt. Không tương tác với cửa sổ test tự động. Nếu runner lỗi, giữ log và báo lỗi trước khi kết luận.

## Biên bản máy Trung — điền sau khi thực hiện

| Trường | Giá trị |
|---|---|
| Người/máy | Phan Trọng Trung — máy 2 |
| Ngày giờ | Chưa chạy đợt chung |
| SHA chung / git status | Chờ Quyền chốt |
| Windows / DPI / kích thước cửa sổ | Chưa ghi |
| JDK / JavaFX / Tesseract / ngôn ngữ | Chưa ghi |
| Runner / mã thoát / log / thư mục evidence | Chưa chạy |
| Ảnh và đáp án của Đại | Chờ bộ ảnh đã đối chiếu |
| Dữ liệu ban đầu: số dòng/tổng/từng danh mục | Chưa ghi |
| Sau lưu và sau mở lại | Chưa ghi |
| Người đối chiếu / kết luận | Chờ review |

| Bước trên máy 2 | Minh chứng cần lưu | Trạng thái |
|---|---|---|
| Chọn ảnh thật, đối chiếu đáp án | 01-ocr-before.png + trường sai/thiếu | Chưa chạy |
| Sửa cửa hàng/ngày/món/SL/tiền/danh mục; thêm/xóa dòng | 02-form-corrected.png trước lưu | Chưa chạy |
| Tổng lệch bị chặn rồi sửa đúng | 03-total-blocked.png | Chưa chạy |
| Ca mẫu 2 danh mục: SL 0.5, thành tiền 55000 Ăn uống + 15000 Học tập | 04-sample.png; tổng 70000, không nhân lại SL | Chưa chạy |
| Lưu, thử lặp trong cùng yêu cầu khi UI cho phép | số dòng/tổng không tăng lần hai | Chưa chạy |
| Lịch sử, báo cáo, tiếng Việt và bố cục | 05-history.png, 06-report.png; so với dữ liệu ban đầu | Chưa chạy |
| Đóng hẳn app, chạy lại, đối chiếu | 07-restart.png + xác nhận tiến trình mới | Chưa chạy |
| Hủy chọn ảnh và ảnh lỗi, vẫn sửa tay, dữ liệu lưu còn | 08-error-cancel.png + ghi thao tác | Chưa chạy |

Ca ảnh thật và ca mẫu phải ghi riêng. Không gắn ảnh lịch sử thành bằng chứng cửa hàng/SL nếu chúng không hiển thị; cần ảnh form trước lưu hoặc metadata được đối chiếu. Không coi việc OCR sai rồi sửa tay là OCR đạt. Chỉ ghi PASS cho thao tác đã làm.

## Bàn giao

Gửi session.txt, toàn bộ thư mục log runner, ảnh 01–08 và biên bản đã điền. Quyền đối chiếu hai máy cùng SHA; Đại đánh giá bộ ảnh 10–15 ảnh. Nếu sửa code sau đó, ghi SHA mới và xác định ca chạy lại. Không tự merge PR #6 vào main, không chốt v0.2 từ hồ sơ này.
