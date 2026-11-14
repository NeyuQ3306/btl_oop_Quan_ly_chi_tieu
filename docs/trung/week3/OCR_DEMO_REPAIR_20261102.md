# Sửa đường đọc ảnh và cấu hình demo — Trung, 02/11/2026

## Phạm vi đã kiểm tra

Đã đọc danh sách nhánh/PR và đối chiếu source ở `main` (`29b0289`), bản app chốt `1d35c3f`, nhánh OCR tuần 3 của Đại (`1a0db46`) và nhánh slide (`5ac96fb`). Các mốc này có cùng cây `src` (`e1a8104a36b9fff36da9493aeafa39abf1964a97`) và `tools` (`af7fd99524d525fb8959b894d8292074ea3f20a3`). Vì vậy bản chốt đã chứa mã OCR tích hợp mới tại các mốc được kiểm tra; tải main không tự bổ sung Python/model ngoài Git.

PR #19 chuyển chạy thử demo cuối sang Trung, không còn yêu cầu lượt demo máy 1 riêng của Quyền và không yêu cầu video. Quyền vẫn review/chốt bộ nộp. PR #18 giữ hồ sơ slide/demo; sửa app được tách riêng tại PR #20.

## Vấn đề và thay đổi

Ảnh chụp của Trung cho thấy Tesseract đọc được ảnh Co.op ở đường dẫn không dấu bằng lệnh trực tiếp (`EXIT_CODE=0`), còn app báo mã 1 khi chọn ảnh trong `Ảnh bài tập lớn OOP`. Đây là dấu hiệu cần kiểm tra khả năng mở đường dẫn Unicode của native engine; chưa có stderr đầy đủ để kết luận mọi lỗi mã 1 trên laptop đều cùng nguyên nhân.

`TesseractReceiptExtractor` chuyển từ truyền đường dẫn ảnh trong argv sang `stdin`, dùng `ProcessBuilder.redirectInput(File)`. Java mở file Unicode và chuyển nguyên byte ảnh cho tiến trình. Không chuyển mã ảnh, không sửa ảnh gốc, không tạo bản sao ảnh tạm cho bước truyền này. Các lượt PSM, parser, bộ chọn OCR, timeout/hủy và hợp đồng lưu được giữ nguyên. Bổ sung thông báo riêng cho lỗi không mở được đầu vào; lỗi thiếu traineddata vẫn ưu tiên thông báo ngôn ngữ.

Launcher `tools/start-trung-demo.ps1` tìm JDK 21/Tesseract, nhận đường dẫn JavaFX qua tham số hoặc biến môi trường, kiểm tra vie+eng trước khi mở app và báo rõ có/không có cấu hình OCR bổ sung. Không cài tự động, không reset/seed CSV. Khi có cấu hình OCR bổ sung, worker vẫn phải xác minh hash model lúc chạy; thông báo configured không khẳng định model đã được nghiệm thu.

## Kiểm chứng cục bộ

Môi trường hỗ trợ Linux: OpenJDK 17, ECJ 3.40.0 target 17, JavaFX 17.0.2, Monocle 17.0.10. Không ghi kết quả này thành nghiệm thu laptop Windows/Java 21 của Trung.

- Biên dịch toàn bộ `src/*.java` và `tests/*.java` thành công; 24 cảnh báo hiện có, không sửa format/file ngoài phạm vi.
- Parser/data: Trung logic 31, week1 integration 26, data 30, OCR week1 42, layout 23, photo-text 30, category 23, contract 16, OCR week2 36, accuracy/layout/preprocessing 42, selection/fallback 31, subprocess lifecycle 16, corrected-state storage 26, summary 10, evaluation 4, batch 5; model contract compile PASS.
- JavaFX headless: week1 UI 43, restart JVM mới (10 dòng/307530.50), regression 26, week2 OCR UI 60. Regression chạy ở thư mục riêng theo script gốc; lần chạy chung thư mục sau UI test có dữ liệu còn lại không được dùng làm kết quả cuối.
- Tesseract thật: 33 kiểm tra PNG/JPEG, đường dẫn khoảng trắng/tiếng Việt/CJK, kết quả giữa các đường dẫn giống nhau, ảnh gốc không đổi. Ảnh sinh tự động chỉ xác minh đường truyền/cài đặt, không chứng minh độ đúng ảnh thật.
- CI Windows dùng JDK 21/JavaFX 21 và Tesseract thật, chạy suite tích hợp có ca Unicode mới cùng launcher PowerShell 5.1. Xem trạng thái và SHA trực tiếp ở [Checks của PR #20](https://github.com/NeyuQ3306/expense-tracker-oop/pull/20/checks), không suy diễn từ kết quả Linux.

## Đối chiếu ba ảnh thật — chỉ Tesseract, Linux

Tải đúng byte của ba ảnh công khai theo manifest/hash ReceiptVQA trong repo. Dùng vie/eng fast được xác minh bằng SHA-256 theo `tools/setup-ocr-models.ps1`. Chưa cài/không bật PP-OCRv5 trong môi trường này. `TESSERACT_PSM` không đặt, giữ lựa chọn tự động.

| Ảnh | Ngày/tổng | Món OCR tạo ra | Món khớp đủ trường | Việc còn phải làm |
| --- | --- | ---: | ---: | --- |
| Hako 00003116 | Đúng/đúng, 15.000đ | 1 | 1/1 | Đối chiếu trước lưu |
| MINISTOP 00002140 | Đúng/đúng, 23.000đ | 1 thay vì 3 | 0/3 | Sửa cửa hàng/món; thêm hai món thiếu |
| Co.op 00005659 | Đúng/đúng, 26.400đ | 0 thay vì 1 | 0/1 | Thêm món theo ảnh; không nhận là OCR đúng toàn bộ |

Đây là kết quả mới trên môi trường hỗ trợ với Tesseract thuần, không thay số liệu Windows trước đây, không phải kết quả PP-OCRv5, và không phải ba ảnh mới để chấm holdout. Sửa lỗi đường dẫn không đồng nghĩa tăng độ đúng nhận dạng. Không bảo đảm kịch bản “hai ảnh đúng hoàn toàn” khi chưa chạy lại đúng runtime trên laptop.

## Chạy trên Windows

Đóng app cũ trước khi đổi bản chạy. Tạo worktree mới từ `origin/fix/trung-ocr-unicode-path`; giữ nguyên thư mục demo cũ. Chỉ sao chép CSV/danh mục/mức cảnh báo sang thư mục mới nếu cần tiếp tục đúng dữ liệu đang demo; không seed/lưu lại Hako nếu đã có khoản 15.000đ.

Trong worktree mới, đặt `JAVAFX_LIB` hoặc truyền đường dẫn SDK của máy:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\tools\start-trung-demo.ps1 -JavaFxLib "<JavaFX 21 SDK>\lib" -CheckOnly
powershell -NoProfile -ExecutionPolicy Bypass -File .\tools\start-trung-demo.ps1 -JavaFxLib "<JavaFX 21 SDK>\lib"
```

Muốn dùng OCR bổ sung đã có trong code, cần Python 3.11 x64 và chạy bước cài chính thức của repo từ worktree mới, rồi mở lại launcher:

```powershell
py -3.11 --version
powershell -NoProfile -ExecutionPolicy Bypass -File .\tools\setup-ocr-local.ps1 -Python "<duong-dan-python-3.11.exe>"
```

Đây là bước cài thêm thư viện/model và có tải mạng, không tự coi đã được thực hiện trên laptop. Có thể lấy executable bằng `py -3.11 -c "import sys; print(sys.executable)"`. Không gán số đo có PP-OCRv5 cho bản launcher báo Tesseract only. Khi TESSERACT_PSM bị ép, automatic/supplemental selection bị tắt theo thiết kế hiện có.

## Tiêu chí chốt trên laptop

1. Chọn trực tiếp JPG trong thư mục tiếng Việt; app nhận được bản nháp hoặc thông báo có nguyên nhân rõ ràng. Ghi đúng cấu hình engine đang chạy.
2. Đối chiếu ảnh gốc trước sửa; phân biệt ảnh đọc tốt, bản nháp sai/thiếu món và lỗi không chạy engine.
3. Sửa/kiểm tra món, danh mục, ngày, tiền rồi lưu một lần. Tổng hóa đơn là metadata; thành tiền Co.op 26.400đ đã gồm SL6, không nhân thêm sáu.
4. Nếu bắt đầu từ mẫu 3 dòng/95.000đ và lưu đúng ba ảnh một lần: thêm 5 dòng/64.400đ, cuối 8 dòng/159.400đ; Food 129.400đ và Education 30.000đ. Mốc này chỉ là kỳ vọng số học, chưa phải lần nghiệm thu mới.
5. Bỏ lọc, kiểm tra lịch sử/thống kê, đóng/mở app và đối chiếu lại. Lưu ảnh/minh chứng thật vào hồ sơ PR #18, ghi SHA mới nếu sử dụng bản sửa.

PR #20 chưa merge và chưa thay bản freeze đã duyệt. Chỉ cập nhật slide/báo cáo sang SHA mới sau review và chạy lại có minh chứng; không gọi toàn bộ app/OCR đã hoàn hảo.
