# Bàn giao bộ ảnh OCR và Windows — Văn Đại

Ngày cập nhật: 21/10/2026. **Mã nguồn đã chuyển lên PR #4. Chưa đủ điều kiện nghiệm thu v0.1 của ba máy.**\n\n**Quan trọng:** Bộ ảnh artifact v1 (run 39427693019) đã phát hiện lộ một số mã giao dịch/nhân viên qua rà soát thủ công. Không dùng artifact v1 làm bằng chứng riêng tư. Xem [nhật ký rà soát và bản vá vùng che](DAI_OCR_PRIVACY_AUDIT_20261021.md). Chỉ sử dụng artifact mới sau khi tái chạy và xem lại từng ảnh.

## 1. Bộ 15 hóa đơn có nguồn và nhãn chuẩn

- Nguồn gốc: [ICDAR-SROIE 2019 mirror metatatt/sorie](https://github.com/metatatt/sorie/tree/master/data).
- Các mẫu: `data/img/000.jpg` đến `014.jpg`; nhãn chuẩn ngày/tổng tiền tương ứng từ `data/key/{id}.json` và bbox từ `data/box/{id}.csv`. 15 hình khác nhau.
- Script: `tests/prepare_sroie15.py`, chạy trên Ubuntu GitHub Actions `dai-ocr-sroie15.yml`. Bản gốc tải vào RAM, chỉ lưu bản ảnh tạo bằng *pixel masking*: nền toàn trắng, giữ lại số/chi tiết món/tiêu đề bảng/date/tổng từ hộp chữ được cho phép. Không đẩy ảnh gốc, JSON chứa địa chỉ hoặc toàn bộ text OCR lên GitHub.
- Kết quả chạy đầu tiên [SROIE15 Actions #39427693019](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/39427693019): 15/15 ảnh đã xử lý; 13/15 ngày và 11/15 tổng RM có mặt trong OCR thô của ảnh đã che. Kết quả chính xác theo định nghĩa **khớp chuỗi OCR**, không đánh giá độ đúng tên món.
- Artifact bao gồm 15 ảnh đã che tự động, `manifest.csv`, `manifest.json`, `report.md`. Có URL nguồn, expected date/total RM và SHA256 mỗi ảnh che.
- **Quyền riêng tư:** Đã xem cả 15 ảnh **artifact v1 ngày 21/10**, phát hiện thông tin còn sót ở 6 ảnh; đã bổ sung bước che thứ cấp. **Artifact mới vẫn cần xem lại thủ công**. Không công bố/chia sẻ công khai các ảnh trước khi rà soát từng ảnh; việc hiển thị trên workflow private vẫn là minh chứng tự động, không chứng minh ẩn hoàn toàn mọi thông tin. Quyền tái phân phối ảnh phụ thuộc điều khoản dữ liệu ICDAR-SROIE, không mặc nhiên được cấp bởi license mã nguồn mirror.
- **Giới hạn:** Toàn bộ SROIE-15 là Malaysia, đơn vị RM. Không suy ra độ chính xác của hóa đơn VND. 1 hóa đơn Việt Nam đã gửi trước đây có test/báo cáo riêng trong `DAI_OCR_VIETNAM_RECEIPT_01.md`.

## 2. Windows JDK 21 + Tesseract

- [Windows CI run #39427692970](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/39427692970) tại SHA `f94a98e220afa888e90d343c8b4039429756950a`: **PASS**.
- Runner `windows-latest` tự cài Tesseract qua Chocolatey, kiểm tra có `vie`, `eng`, thiết lập JDK21 từ setup-java. Lưu `build/dai-windows/environment.txt` (full SHA, Windows version, Java, javac, Tesseract, languages) và `test-results.txt`. Artifact: [dai-windows-ocr-logs](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/39427692970/artifacts/12267110022).
- Workflow không nhận ảnh riêng tư của Đại; test Java dùng test fixtures thuộc repo. CI là bằng chứng **Windows GitHub-hosted**, **không được ký thay "Windows máy Đại"**.
- Cách chạy trên laptop Đại, khi đã cài Git/JDK21/Tesseract vie+eng:

```powershell
git clone --branch feat/dai-ocr-week1 https://github.com/NeyuQ3306/expense-tracker-oop.git
cd expense-tracker-oop
git rev-parse HEAD
powershell -ExecutionPolicy Bypass -File .\tests\run-dai-windows.ps1
```

Để thử ảnh cá nhân đã ẩn thông tin:

```powershell
powershell -ExecutionPolicy Bypass -File .\tests\run-dai-windows.ps1 -PhotoFolder .\private-photos
```

Bản dùng máy cá nhân giữ ảnh ở thư mục riêng và **không lưu full OCR text/đường dẫn/tên cửa hàng vào log**. Hai file log nằm ở `build/dai-windows/`; đính kèm sau khi kiểm tra lại không có thông tin cá nhân. Nếu lệnh thất bại, sửa theo lỗi thực tế và chạy lại, không tự tạo kết quả PASS.

## 3. Các bước chưa xong để nghiệm thu

1. Đại/Trung/Quyền cần trực tiếp xem 15 ảnh che và ghi đã rà soát; nếu phát hiện thông tin riêng thì loại hoặc che kỹ hơn.
2. Đại cần chạy trên **laptop cá nhân**, gửi `environment.txt`, `test-results.txt` (có full SHA); không được dùng CI thay kết quả máy mình.
3. Nên bổ sung thêm nhiều ảnh hóa đơn VND của chính nhóm theo phạm vi đã chọn, có đáp án đúng món/ngày/tổng và so OCR thô/parsed. Mục tiêu tuần 2 đo tỷ lệ đúng mỗi trường và số lần sửa tay.
4. Quyền cập nhật nhánh tích hợp PR #5 để có commit OCR mới, sau đó nhóm chạy ba máy cùng full SHA. Chưa nhập nhằng CI đơn nhánh với nghiệm thu tổng thể.
