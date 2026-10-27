# Bổ sung nghiệm thu laptop Trung — checklist thao tác

> Cập nhật cuối phiên: xem [kết quả thủ công và ZIP đã đối chiếu](MANUAL_RESULTS_20261027.md). Các mục chờ bên dưới mô tả thời điểm trước bổ sung; trạng thái hiện tại và giới hạn được ghi trong báo cáo mới.

Trạng thái ban đầu: **chưa chạy các ca dưới đây**. Hai ảnh tổng hợp gửi lúc 21:47 ngày 27/10 là yêu cầu công việc, không phải kết quả kiểm thử. Không chuyển checklist thành PASS nếu chưa có quan sát và file/ảnh tương ứng.

## Phạm vi và thứ tự

Giữ source app nghiệm thu `b3d8af893866698f485e814d4475c8c4f0df6b7b` trong `C:\Users\Admin\expense-tracker-trung-final27`. Bản vá runner thu phiên bản Java được review riêng về công cụ; không đổi parser, UI hoặc dữ liệu. Không ghép PR parser mới chỉ để làm đẹp số OCR đã đo; Quyền quyết định SHA chung nếu nhóm muốn tích hợp tiếp.

Giữ nguyên CSV 8 dòng/87400 VND (Food 81400, Other 6000). Hai MINISTOP khác ReceiptId đã được giải thích trong [biên bản máy 2](MACHINE2_FINAL_20261027.md). Không xóa các dòng đó, không nhập lại ba ảnh chính chỉ để chụp ảnh còn thiếu. Nếu dữ liệu đã tăng thêm, phải ghi mốc thực tế mới và tính lại kỳ vọng trước khi chạy.

Không chạy lại 521 kiểm tra đã đạt khi chỉ bổ sung thao tác hoặc hồ sơ. Không cập nhật source app giữa các ca. Các kết quả cũ giữ nguyên SHA cũ.

## Chuẩn bị và snapshot trước thao tác

Đóng toàn bộ app để bản sao CSV nhất quán. Trong PowerShell ở thư mục repo:

```powershell
cd C:\Users\Admin\expense-tracker-trung-final27
$manualEvidence = Join-Path $PWD ('build\manual-supplement-' + (Get-Date -Format yyyyMMdd-HHmmss))
New-Item -ItemType Directory $manualEvidence | Out-Null
git rev-parse HEAD | Set-Content "$manualEvidence\source.txt"
git status --short | Add-Content "$manualEvidence\source.txt"
Copy-Item .\spendings.csv "$manualEvidence\before.csv"
Copy-Item .\categories.txt "$manualEvidence\categories.txt"
```

Giữ tab này để biến `$manualEvidence` còn hiệu lực. Chạy `run-team.cmd` ở tab khác với môi trường JDK/JavaFX đã cấu hình, hoặc dùng lại cửa sổ app đang chạy nếu chưa cần snapshot. Khi launcher đang giữ terminal, thao tác trong app; không cố gõ lệnh vào terminal đang bận.

Chụp Settings → System → Display: độ phân giải và Scale; chụp kích thước giao diện đang dùng. Ghi ngày giờ, tên người chạy và SHA. Trạng thái `?? tests/__pycache__/` là file sinh ra, không gọi đó là thay đổi code đã theo dõi; cũng không ghi trạng thái cuối hoàn toàn sạch nếu còn xuất hiện.

## Ca A — sửa/thêm/xóa, SL 0.5, hai danh mục và chặn lệch tổng

Dùng hóa đơn mới chưa lưu, nhập tay trong màn hình xác nhận; ghi cửa hàng `TRUNG-W2-MANUAL-27`, ngày 27/10/2026. Đây là dữ liệu mẫu kiểm thử UI, không phải kết quả OCR ảnh thật.

| Món | Số lượng | Thành tiền cả dòng | Danh mục |
| --- | --- | --- | --- |
| Cà phê, "đã sửa" | 0.5 | 55000 | Ăn uống / Food |
| Bút bi | 3 | 15000 | Học tập / Education |

1. Thêm một dòng tạm, sửa tên/số lượng/thành tiền, rồi chọn xóa dòng đó. Chụp trước/sau xóa; cuối cùng chỉ còn hai dòng trong bảng trên.
2. Đặt tổng hóa đơn **71000**, trong khi tổng món **70000**. Chụp cảnh báo/status và trạng thái nút lưu. Thử lưu nếu nút còn cho bấm: phải bị chặn, không có thông báo thành công và CSV không tăng. Nếu app cho lưu lệch, dừng và báo lỗi, không tiếp tục ghi là PASS.
3. Sửa tổng hóa đơn thành **70000**, commit ô đang sửa bằng Enter hoặc chuyển focus. Chụp toàn bộ form sau sửa, trước lưu; SL phải hiển thị 0.5, danh mục đúng, hết lỗi chặn do lệch tổng. Cảnh báo gốc OCR (nếu có) được đánh giá riêng, không tự coi mọi cảnh báo đều là lỗi lệch tổng.
4. Lưu đúng **một lần**. Chụp thành công và form/nút khóa. Nếu không thể bấm lưu lại vì đã khóa, ghi đúng điều đó; không mở hóa đơn mới rồi lưu cùng nội dung để thử retry.
5. Bỏ mọi lọc trong lịch sử và thống kê để kiểm tra tổng toàn bộ; sau đó chọn tháng 10/2026 để kiểm tra riêng ca mới.

Nếu snapshot ban đầu vẫn đúng 8 dòng/87400, kỳ vọng sau ca A:

| Phạm vi | Dòng | Tổng VND | Food | Education | Other |
| --- | --- | --- | --- | --- | --- |
| Toàn bộ, bỏ lọc | 10 | 157400 | 136400 | 15000 | 6000 |
| Chỉ tháng 10/2026 | 2 | 70000 | 55000 | 15000 | 0 |

Lưu CSV ngay sau ca A và trước restart bằng lệnh ở tab snapshot:

```powershell
Copy-Item .\spendings.csv "$manualEvidence\after-save.csv"
```

SL 0.5 không làm Amount 55000 thành 27500; SL 3 không làm Amount 15000 thành 45000. CSV phải chỉ tăng hai dòng và không thêm dòng tổng hóa đơn. Kiểm tra hai dòng dùng cùng một ReceiptId mới. Giữ các ReceiptId cũ nguyên vẹn.

## Ca B — hủy OCR và các lỗi đầu vào

Mở hóa đơn mới **không lưu**. Nhập một số trường dễ nhận ra, chụp trước thao tác để so sánh.

| Thao tác | Kỳ vọng / ảnh cần lưu |
| --- | --- |
| Bấm chọn ảnh rồi Cancel trong FileChooser | Không thay draft, không thêm CSV; vẫn sửa/nhập được |
| Chọn một file .png hỏng dành riêng cho test | Thông báo lỗi rõ, hết trạng thái chờ, vẫn sửa tay được; không làm mất dữ liệu đã lưu |
| Chọn ảnh Co.op thật, bấm Hủy OCR khi trạng thái đang xử lý | Chụp trạng thái đang xử lý và sau hủy; các trường draft cũ giữ nguyên, giao diện dùng được |
| Đợi qua thời gian OCR thường chạy, khoảng 45–60 giây | Kết quả muộn không ghi đè draft, CSV không đổi; ghi thời gian thực tế đã đợi |

Có thể tạo file ảnh lỗi bằng lệnh dưới, chỉ tạo trong thư mục build:

```powershell
[IO.File]::WriteAllText((Join-Path $manualEvidence 'broken.png'), 'not an image')
```

Nếu OCR đã xong trước khi bấm hủy thì chưa kiểm chứng hủy đang chạy. Không gọi việc tắt cửa sổ sau xử lý là bằng chứng hủy giữa chừng. Đóng hóa đơn thử này mà không lưu.

## Ca C — đóng hẳn và mở lại

1. Đóng mọi cửa sổ con và cửa sổ menu chính. Xác nhận launcher đã trả lại dấu nhắc PowerShell. Ghi thời điểm đóng.
2. Chạy lại `run-team.cmd`, ghi thời điểm mở. Chụp terminal cho thấy lần chạy mới và lịch sử/thống kê sau mở lại; có thể che các cửa sổ không liên quan.
3. Bỏ lọc để đối chiếu toàn bộ 10 dòng/157400, Food 136400/Education 15000/Other 6000 nếu đã chạy ca A từ đúng baseline. Đối chiếu riêng tháng 10/2026 vẫn 2 dòng/70000.
4. Copy CSV sau restart:

```powershell
Copy-Item .\spendings.csv "$manualEvidence\after-restart.csv"
Get-FileHash "$manualEvidence\after-save.csv", "$manualEvidence\after-restart.csv" -Algorithm SHA256
```

Hash giống nhau khi không có ghi mới; nếu khác, so sánh nội dung và lý do trước khi kết luận. Không dùng kiểm tra JVM tự động thay lời xác nhận đã đóng/mở app thật.

## Metadata OCR và bản vá runner

Ghi Tesseract version, ngôn ngữ `eng/vie`, biến TESSERACT_CMD, TESSERACT_PSM (trống = tự động), RECEIPT_OCR_PYTHON, đường dẫn JavaFX và phiên bản Python. Tránh dùng pipeline `2>&1` của native command để thu phiên bản trong PS5.1 với ErrorActionPreference Stop; dùng Start-Process chuyển hướng stdout/stderr vào hai file riêng, kiểm tra ExitCode.

PR này sửa `tests/run-demo4-windows.ps1` tại bước thu phiên bản Java: dùng Start-Process, giữ đường dẫn có khoảng trắng, lưu hai stream và dừng nếu exit khác 0. Không sửa cách biên dịch, nhận dạng hoặc đánh giá ảnh. Bản sửa mới được rà soát tĩnh; môi trường thực hiện thay đổi không có PowerShell/Windows nên **chưa xác nhận chạy trên PS5.1**. Cần một lần kiểm tra thu phiên bản trên laptop; không suy ra kết quả mới từ 4 ảnh đã đo qua workaround.

Muốn kiểm tra riêng cách thu phiên bản, không phải chạy lại OCR:

```powershell
$javaVersionOut = Join-Path $manualEvidence 'java-version.stdout.txt'
$javaVersionErr = Join-Path $manualEvidence 'java-version.stderr.txt'
$javaVersionProcess = Start-Process -FilePath "$env:JAVA_HOME\bin\java.exe" -ArgumentList '-version' -Wait -PassThru -NoNewWindow -RedirectStandardOutput $javaVersionOut -RedirectStandardError $javaVersionErr
"JAVA_VERSION_EXIT=$($javaVersionProcess.ExitCode)" | Set-Content "$manualEvidence\java-version-exit.txt"
Get-Content $javaVersionOut, $javaVersionErr
```

Đây chỉ là smoke check thu phiên bản, chưa phải chạy toàn runner đã sửa. Khi Quyền yêu cầu chạy bản runner mới, ghi SHA script và giữ SHA app/test rõ ràng; không gán kết quả mới cho bản cũ.

## Hồ sơ bàn giao và người phụ trách

| Việc | Người làm / trạng thái |
| --- | --- |
| Ca A/B/C, Display và môi trường laptop 2 | Trung thao tác; chưa có minh chứng mới |
| Hoàn thiện checklist, đối chiếu CSV/hash/ảnh, cập nhật PR #14 | Có thể cập nhật ngay; chỉ đánh PASS các ca có bằng chứng |
| Nghiệm thu laptop 1 cùng SHA, review tổng hợp hai máy | Quyền; không tự đánh dấu hoàn thành thay |
| Parser mới/đo hồi quy nếu tiếp tục tích hợp | Đại, phối hợp Quyền quyết định phạm vi; số liệu hiện tại không tự cập nhật theo PR mới |
| Chốt bản tích hợp/PR #8, main | Quyền và quy trình review nhóm |
| Word/slide/ảnh demo cuối | Sau khi nhóm chốt chức năng/giao diện; Trung chuẩn bị phần UI/demo |

Bàn giao ảnh theo tên ca và bước, `source.txt`, metadata, `before.csv`, `after-save.csv`, `after-restart.csv`, kết quả hash và ghi chú Expected/Actual. Không gửi venv, model, class/build biên dịch hoặc hóa đơn cá nhân. Chỉ chia sẻ dữ liệu test được phép dùng.

Giữ kết quả gốc: 521 PASS; 4 ảnh có ngày/tổng đúng 4/4, cửa hàng 2/4, món đủ trường 4/6; 19–41 giây/ảnh; OCR vẫn cần sửa tay. Hai ảnh tổng hợp yêu cầu không được dùng làm ảnh minh chứng app. Người review ghi rõ tên, ngày và SHA được duyệt trước khi chốt toàn tuần 2.
