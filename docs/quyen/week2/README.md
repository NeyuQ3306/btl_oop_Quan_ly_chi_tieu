# Quyền — tích hợp tuần 2, cập nhật 25/10/2026

## Thống nhất ngày 24/10/2026

- **Hai máy nghiệm thu: laptop Quyền (máy 1) và laptop Trung (máy 2)**. Cả hai chạy toàn bộ bộ kiểm thử và luồng thủ công trên cùng SHA tích hợp; Đại cung cấp ảnh/đáp án và đánh giá OCR.
- **Word và slide bản cuối làm sau khi app hoàn thiện chức năng, giao diện**, rồi chụp lại ảnh đồng bộ. Giữ tài liệu hiện có làm bản nháp/nguồn; vẫn lưu minh chứng kiểm thử ngay.
- Đã ghép cập nhật mới và CI PASS. **SHA chung: 34f0088261446b8eb64501ace62e4bf2741f9584**; [biên bản tích hợp/CI ngày 25/10](INTEGRATION_20261025.md). Hai máy chưa nộp biên bản đợt mới. Xem [phân công, quy trình và mẫu biên bản hai máy](TWO_MACHINE_ACCEPTANCE.md).

## Phạm vi bàn giao

Bắt đầu từ main c29d180 (tuần 1). Ghép nguyên lịch sử UI Trung tại 168f7effe36bb4f4c67330260847118ba5ba4109 (PR #6) và OCR Đại tại de8c7ae89b7615b47ea22e12b9fdd7abf2d7777e (PR #7) vào nhánh feat/quyen-week2-integration. Hai nhánh không sửa trùng file. Không thay hợp đồng ReceiptDraft, schema CSV hay source của hai bạn trong lần ghép này.

Phần Quyền bổ sung: runner nghiệm thu tích hợp, CI Windows ở hai độ chậm lưu, ca ảnh tổng hợp qua Tesseract thật → UI → chỉnh món/SL/tiền → lưu → retry sau mất xác nhận → JVM mới đọc lại. Các cập nhật PR thành phần đã được review ngày 24/10; cập nhật Trung c99b485 và Đại 0f6e63d đã ghép ngày 25/10 tại 34f0088, CI PASS; nghiệm thu hai laptop còn chờ; main tuần 1 giữ ổn định đến khi đủ nghiệm thu v0.2.

## Chạy bộ kiểm thử chung trên Windows

Các lệnh dưới đây dùng chạy phát triển. Với đợt nghiệm thu hai máy, phải checkout đúng SHA chung theo TWO_MACHINE_ACCEPTANCE.md thay vì tự dùng HEAD mới nhất. Cất công việc đang làm trước khi chuyển nhánh. Dùng JDK 21, JavaFX SDK 21 Windows và Tesseract có vie/eng; giữ cấu hình JAVA_HOME/JAVAFX_LIB của máy. Đặt TESSERACT_CMD đúng vị trí tesseract.exe khi chưa có trong PATH.

```powershell
git fetch origin
git switch --track origin/feat/quyen-week2-integration
# Nếu nhánh local đã có: git switch feat/quyen-week2-integration
git pull --ff-only origin feat/quyen-week2-integration
git rev-parse HEAD
.\tests\run-quyen-week2.cmd
```

Nếu cần đặt lại biến trong cửa sổ PowerShell mới:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21.0.11'
$env:JAVAFX_LIB = 'C:\Java\javafx-sdk-21.0.12\lib' # thay đúng nơi đã cài
$env:TESSERACT_CMD = 'C:\Program Files\Tesseract-OCR\tesseract.exe'
```

Runner gọi tuần tự bộ tuần 1, UI tuần 2 của Trung, OCR tuần 2/công cụ đánh giá của Đại rồi kiểm thử native mới. Không thao tác vào cửa sổ tự động. Log mới ở build/quyen-week2-*/ cùng các thư mục runner cũ; mỗi lần tạo thư mục riêng. Ảnh và CSV tổng hợp dùng dữ liệu giả, không ghi vào spendings.csv đang dùng.

## Ca tích hợp bổ sung

- Ảnh do DaiOcrSyntheticDemo tạo; Tesseract thật phải trả hai món/tổng 65000 VND vào UI. Không tự lưu chỉ vì đọc được ảnh.
- Sửa món đầu thành tên tiếng Việt có phẩy/nháy, SL=0.5 và thành tiền=55000. Tổng bill cũ 65000 phải bị chặn; sửa thành 70000 mới được lưu.
- Giữ món thứ hai 15000 Education, món đầu 55000 Food. Không nhân tiền dòng với SL và không thêm một dòng tổng bill.
- Giả lập lỗi phản hồi ngay sau khi saver thật đã ghi thành công; UI phải giữ bản đóng băng, cùng receipt ID và cho retry. Retry chỉ có hai dòng, không ghi thêm một hóa đơn.
- JVM mới xác minh hai dòng, Unicode, SL thập phân, ID và báo cáo tổng 70000/Food 55000/Education 15000.

Đây là kiểm tra đường đi dữ liệu với ảnh tổng hợp rõ nét, không chứng minh độ đúng WinMart/ảnh thật và không tự nghiệm thu thao tác FileChooser. Thao tác chọn ảnh native, sửa/thêm/xóa và xác nhận trên máy nhóm vẫn cần ghi riêng.

## Trạng thái chốt v0.2

Bản chung 34f0088 ngày 25/10: hai job Windows đều PASS 387 kiểm tra, thêm model contract/native smoke/JVM restart. Các lượt CI ngày 23/10 với 363 kiểm tra là lịch sử. Xem [kết quả và phạm vi](CI_20261023.md). Chưa chốt tuần 2, chưa merge main; không gọi CI là lần chạy laptop.

| Người | Việc còn lại để chốt tuần 2 |
|---|---|
| Quyền | Đã review/ghép cập nhật và kiểm tra CI; còn thử máy 1 trên SHA 34f0088, tổng hợp hai biên bản và review độc lập PR #8; lưu nội dung kỹ thuật/nguồn/đóng góp để ghép Word sau khi app hoàn thiện; chốt v0.2 sau review/đủ minh chứng |
| Trung | Thử FileChooser → OCR mới → sửa/thêm/xóa → lưu → lịch sử/thống kê → mở lại; minh chứng UI/kịch bản demo và hướng dẫn dùng khớp bản ghép; slide cuối sau khi app hoàn thiện |
| Đại | Đã có bộ 12 ảnh/19 món, đáp án và đánh giá từng trường; còn đối chiếu nhãn độc lập, hỗ trợ hai máy và ghi rõ phạm vi OCR |
| Cả nhóm | Nghiệm thu cùng SHA tích hợp trên ít nhất hai máy; review PR; hoàn thiện Word/slide sau khi app ổn định, bảo đảm ảnh và nội dung khớp source cuối |

Đối với VAT/phí/giảm giá: chưa tự phân bổ. Tổng dòng phải khớp tổng xác nhận; người dùng kiểm tra/sửa thành tiền theo phân bổ đã xác minh trước khi lưu. Không tự cân tổng bằng cách bịa giá hoặc thêm tổng bill thành món. Nếu muốn tự động phân bổ cần thiết kế quy tắc làm tròn và review riêng, không coi là đã có trong v0.2.

## Luồng và thiết kế OOP để ghép báo cáo

ReceiptExtractor là interface trích xuất độc lập; TesseractReceiptExtractor chạy tiến trình ngoài và trả ReceiptDraft bất biến. ReceiptOcrBindings chuyển sang ReceiptUiPorts.Extractor cho UI dùng Task nền. ReceiptStorageAdapter ánh xạ ReceiptEditorState sang model chung; ReceiptService kiểm tra trước khi ExpenseCsvStore ghi CSV an toàn.

ReceiptDraft giữ UUID trong cùng yêu cầu lưu; từng món dùng BigDecimal cho SL và Long nullable cho VND thiếu. Giá trị 0 khác thiếu tiền. ExpenseCsvStore lưu từng món và metadata ReceiptId; không ghi dòng tổng hóa đơn. Lưu cùng ID/cùng nội dung trả đã tồn tại, ID trùng nhưng nội dung khác bị chặn. Cơ chế này chống retry cùng yêu cầu, chưa tự dò ảnh giống nhau nhập lần mới hoặc khóa nhiều tiến trình app.

CSVReader cung cấp dữ liệu lịch sử và tổng theo danh mục từ chính CSV chung. UI không tự ghi dữ liệu hoặc dùng tổng OCR như khoản chi thứ hai. Lỗi OCR cho phép sửa tay; lỗi lưu phải hiển thị và giữ bản chờ retry. Xem docs/WEEK1_DATA_CONTRACT.md và báo cáo riêng Trung/Đại để ghép chi tiết.
