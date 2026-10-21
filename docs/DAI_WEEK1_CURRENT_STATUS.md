# Văn Đại — nghiệm thu OCR tuần 1 (cập nhật 21/10/2026)

**Tình trạng:** Đã bàn giao mã OCR và test tự động. **Chưa có log laptop Đại**, demo Tesseract trên laptop hoặc xác nhận nghiệm thu cuối của Quyền. Không gọi CI là kiểm thử laptop.

## Bản mã và kiểm thử
- PR #4: `feat/dai-ocr-week1`; giữ Draft đến khi được review. Không tự merge main.
- SHA chung PR #5 cần kiểm tra: `6337fd7272bcc9ff202ec7e1a8c4f32cc39314f1`.
- [Windows GitHub Actions PASS tại đúng SHA chung](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/39436676259): UI/data, restart JVM, OCR unit/contract và kiểm tra hợp đồng OCR → UI → CSV.
- [Ảnh hóa đơn VND thử riêng](DAI_OCR_VIETNAM_RECEIPT_01.md): 13/11/2011, 9 món, tổng 537.000 VND; một số chữ nhận dạng sai.
- Phân loại từ khóa còn là gợi ý để người dùng sửa. Không tự ghi CSV từ OCR.

## Bộ 15 ảnh SROIE: kiểm tra riêng tư
- [Nguồn](https://github.com/metatatt/sorie/tree/master/data): 15 ảnh hóa đơn Malaysia (`000`–`014`), expected date và total **RM** từ JSON nguồn. Script `tests/prepare_sroie15.py`, workflow `dai-ocr-sroie15.yml`. Không dùng để tuyên bố tỷ lệ chính xác hóa đơn Việt Nam.
- Artifact đầu tiên ngày 20/10 có 15 ảnh, manifest và SHA256; số đo OCR thô 13/15 ngày, 11/15 tổng. **Không dùng artifact v1 để phát hành hoặc xác nhận an toàn riêng tư.**
- 21/10: đã xem trực tiếp 15 ảnh v1. Phát hiện lộ thông tin mã giao dịch/nhân viên ở `001`, `002`, `004`, `007`, `009` và đặc biệt mã hóa đơn `011`. Đã bổ sung `secondary_redact` với vùng che có kiểm tra kích thước vào script. **Kết quả mới phải tái chạy workflow và kiểm tra bằng mắt lại trước khi dùng.**
- [Nhật ký rà soát chi tiết](DAI_OCR_PRIVACY_AUDIT_20261021.md). Quyền tái phân phối ảnh cần xác minh độc lập với license code. Không đưa ảnh gốc hoặc nội dung nhạy cảm vào repo.

## Dọn repo
- Ngừng pipeline benchmark SROIE **5 ảnh cũ** (`dai-ocr-benchmark.yml`, `run_real_receipts.py`, `ReceiptOcrBenchmark.java`) vì đã có quy trình 15 ảnh. Giữ [báo cáo 5 ảnh](DAI_OCR_WEEK1_RESULTS.md) như **chứng cứ lịch sử**, không coi là kết quả hiện tại.
- Giữ Java tests, OCR contracts, manifest generator, docs hợp đồng, fixture đã ẩn dữ liệu và các workflow chứng minh SHA. Không xóa file của Quyền/Trung hoặc nguồn upstream.

## Còn thiếu để ký nghiệm thu
1. Chạy `tests/run-quyen-week1.cmd` **trên laptop Đại**, đúng full SHA và JDK21 + JavaFX21; nộp **hai thư mục** `build/trung-windows-...` và `build/quyen-contract-...`. Kiểm tra quyền riêng tư trước khi chia sẻ.
2. Chạy Tesseract `vie+eng` trên một ảnh hóa đơn thật đã tự che dữ liệu, ghi bảng đúng/sai **merchant/ngày/tổng/từng món**; không đưa ảnh gốc lên Git.
3. Chạy lại workflow 15 ảnh sau sửa privacy, review từng ảnh trong **artifact mới**; cập nhật manifest/report và loại bỏ artifact cũ khỏi gói bàn giao, không xóa lịch sử Actions.
4. Quyền kiểm tra PR #4, ghép OCR vào PR #5 nếu có thay đổi cần thiết và chốt nghiệm thu v0.1. Trung hoàn tất xác nhận thủ công phần UI của Trung.

Không sử dụng log CI/ảnh screenshot thay bằng chứng phần việc chưa thực hiện trên laptop.
