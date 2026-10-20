# Tuần 1 — bàn giao phần Minh Quyền

**Trạng thái: đề xuất trong PR nháp, chờ Trung/Đại review hợp đồng và schema trước khi merge.** Đây là phần dữ liệu tuần 1, chưa phải bản v0.1 đã nghiệm thu toàn nhóm. Giữ JavaFX + CSV/TXT, class trực tiếp trong src, không thêm framework.

## Đã làm và cách đọc code

1. `ReceiptItemDraft`, `ReceiptDraft`: đối tượng bất biến, giữ dữ liệu OCR thiếu bằng null; List không được null và không chứa phần tử null. UI dựng bản mới khi sửa.
2. `ReceiptService`: kiểm tra dữ liệu đã được người dùng xác nhận.
3. `ExpenseCsvStore`: lưu tất cả các món vào cùng một file chi tiêu, bằng một lần thay file nguyên tử.
4. `CsvCodec`, `AtomicFiles`: đọc/ghi CSV và ghi file an toàn.
5. `Writing`, `CSVReader`: giữ nguyên chữ ký public mà UI gốc gọi, chuyển sang bộ lưu/đọc chung.

## Hợp đồng đề xuất cho Trung và Đại

| Trường | Kiểu Java | Quy tắc |
| --- | --- | --- |
| receiptId | UUID | Tạo một lần cho mỗi phiên nhập, giữ nguyên khi sửa/lưu lại. |
| merchant | String | Có thể thiếu ở bản nháp; phải có trước khi lưu. |
| purchaseDate | LocalDate | Null khi chưa biết; không tự lấy ngày hiện tại thay ngày hóa đơn. |
| totalVnd | Long | Null khi chưa biết; tiền VND nguyên, không âm khi lưu. |
| items | List<ReceiptItemDraft> | Danh sách bất biến, phải có ít nhất một món khi lưu. |
| warnings | List<String> | Cảnh báo OCR cần hiển thị cho người dùng; không lưu vào sổ chi tiêu. |
| item.name / category | String | Có thể thiếu ở bản nháp; không trống khi lưu. |
| item.quantity | BigDecimal | Hỗ trợ 0.5 kg; phải dương khi lưu. |
| item.lineAmountVnd | Long | Tiền của **cả dòng**, không nhân quantity lần nữa. |

Các getter theo tên `getReceiptId()`, `getMerchant()`, `getPurchaseDate()`, `getTotalVnd()`, `getItems()`, `getWarnings()` và `getName()`, `getQuantity()`, `getLineAmountVnd()`, `getCategory()`.

Trung dùng `ReceiptSamples.threeItems()` để nhận bản mẫu 200.000đ: Ăn uống 80.000đ, Gia dụng 120.000đ. Chỉ gọi một lần cho mỗi phiên nhập; không gọi lại để tạo ID mới mỗi lần bấm Save.

```java
ReceiptDraft original = ReceiptSamples.threeItems();
// Sau khi sửa các ô, giữ original.getReceiptId(), dựng draft mới bằng constructor.
ReceiptService service = new ReceiptService(java.nio.file.Path.of("spendings.csv"));
try {
    boolean added = service.saveConfirmed(original);
    // added == true: lưu mới; false: đã lưu cùng ID và cùng nội dung.
    // Cập nhật lịch sử/thống kê bằng CSVReader như trước.
} catch (IllegalArgumentException | java.io.IOException ex) {
    // Hiển thị lỗi, giữ nguyên form để sửa/thử lại. Không báo Success.
}
```

Đại chỉ tạo draft và warnings từ OCR, không gọi lưu. Bản nháp thiếu trường vẫn tạo được; `saveConfirmed` sẽ chặn nếu chưa sửa đủ. Không triển khai interface OCR trong PR này để tránh đụng phạm vi của Đại.

`saveConfirmed` là điểm vào sau xác nhận; backend không tự biết người dùng đã bấm nút hay chưa. UI phải hiển thị warnings và yêu cầu xác nhận. Cùng ID nhưng nội dung khác bị chặn, chưa có chức năng sửa hóa đơn đã lưu. Nhập lại cùng ảnh với ID mới vẫn được coi là hóa đơn mới; chưa có dò trùng ảnh.

## Schema đề xuất và tương thích

File duy nhất: `spendings.csv` tại thư mục chạy (gốc repo). Mỗi món là một dòng. Không ghi thêm dòng tổng bill.

```text
Date,Amount,Category,Notes,ReceiptId,Merchant,ReceiptTotalVnd,Quantity,ItemName
```

Bốn cột đầu giữ ý nghĩa cũ; `CSVReader.getAllTransactions()` chỉ trả đúng bốn cột đó cho UI. Năm cột sau giữ liên kết hóa đơn. Khoản nhập tay để trống năm cột sau. `ReceiptTotalVnd` lặp theo từng món chỉ là metadata, tuyệt đối không cộng cột này vào báo cáo. `Notes` của món là tên món.

Đọc được CSV cũ với header có khoảng trắng và dấu phẩy thừa cuối dòng. Chỉ chuyển schema khi ghi thành công. Tự giữ bản sao đầu tiên tại `spendings.csv.pre-week1.bak` trước khi ghi; file này là dữ liệu riêng, đã bổ sung ignore. Bản sao này không phải lịch sử backup mỗi lần ghi.

Không mở lại file đã chuyển schema bằng bản code cũ, đặc biệt vì các trường được quote đúng chuẩn CSV. Nếu cần quay lại bản cũ: đóng app, sao lưu CSV hiện tại riêng, rồi phục hồi bản `.pre-week1.bak`; các khoản nhập sau thời điểm backup sẽ không có trong bản phục hồi.

Ghi UTF-8 và quote chuẩn để giữ nguyên tiếng Việt, phẩy, nháy, CR/LF. Không âm/NaN/Infinity. Tiền hóa đơn dùng long, kiểm tra tràn tổng. Khoản nhập tay cũ vẫn cho phép phần thập phân để không phá dữ liệu source; UI gốc vẫn dùng double và ký hiệu $, chưa phải giao diện VND cuối cùng. Tổng báo cáo dùng BigDecimal trước khi chuyển sang double cho UI; số cực lớn vẫn có giới hạn độ chính xác của double.

File lỗi/header lạ: báo lỗi, không bỏ qua dòng âm thầm hoặc ghi đè. Ghi tạm cùng thư mục rồi ATOMIC_MOVE; nếu filesystem không hỗ trợ thay file nguyên tử thì báo IOException, không fallback sang ghi từng phần. Không cam kết bền vững khi mất điện vì chưa fsync. Chỉ chạy **một ứng dụng trên một thư mục dữ liệu**; khóa hiện tại chỉ đồng bộ các thao tác chi tiêu trong cùng JVM, chưa khóa đa tiến trình. Không đặt thư mục dữ liệu đang sử dụng vào thư mục cùng ghi từ nhiều máy.

## Việc Trung cần ghép trên UI

- Bỏ thao tác thay dấu phẩy/xuống dòng bằng ký tự khác trong `AddEntryWindow`: bộ ghi đã quote đúng; UI hiện tại vẫn làm mất các ký tự này trước khi gọi Writing.
- Các màn hình đọc/lưu/xuất dữ liệu bắt `UncheckedIOException` và lỗi validation để hiện Alert. Writing không còn nuốt lỗi để UI báo thành công giả. `AddEntryWindow` đã có catch Exception khi ghi; các màn hình khác cần bổ sung xử lý tương ứng.
- Dựng form mẫu 3 món/2 danh mục; truyền draft sửa xong sang service; giữ ID; cập nhật bảng sau lưu.
- Chạy OCR/lưu tác vụ lâu ngoài JavaFX thread; chỉ cập nhật UI trên JavaFX thread.

Chưa sửa file của Trung/Đại; đây là danh sách tích hợp cần review, không tự khẳng định luồng UI lỗi đã xử lý đầy đủ.

## Kiểm thử và nghiệm thu

Chạy từ PowerShell với JAVA_HOME trỏ JDK 21:

```powershell
.\test-data.cmd
.\run-team.cmd
```

`test-data.cmd` chỉ kiểm thử dữ liệu, không cần JavaFX, không chạm file dữ liệu thật. Mong đợi `PASS: 30 checks`.

Đã kiểm tra trong môi trường Linux ngày 08/10/2026: biên dịch toàn bộ `src/*.java` (không gồm legacy) bằng Eclipse ECJ 3.40.0 với target Java 17, classpath các JAR JavaFX gốc; thành công, 17 warning ở code UI gốc. Chạy 30 kiểm tra dữ liệu trên OpenJDK 17.0.20: PASS. ECJ chỉ là công cụ kiểm thử tạm ở môi trường này, không thêm vào repo hoặc thay yêu cầu JDK 21 của nhóm.

Bộ kiểm tra gồm CSV cũ, Unicode/phẩy/nháy/xuống dòng, backup, 3 món/2 danh mục, đọc lại bằng service mới, lưu lặp, ID trùng khác nội dung, thiếu trường, lệch tổng, số âm/NaN/Infinity, sai ngày, số lượng 0, tràn long, CSV hỏng và lỗi filesystem giữ nguyên dữ liệu.

**Chưa nghiệm thu:** javac/JDK 21 trên Windows; chạy test-data.cmd/run-team.cmd trực tiếp; mở JavaFX và đóng/mở app trên ba máy; UI hóa đơn; OCR độc lập. Không coi tuần 1 toàn nhóm đã hoàn thành chỉ vì test dữ liệu PASS.

## Sơ đồ lớp hiện có trong PR

```mermaid
classDiagram
ReceiptDraft "1" *-- "*" ReceiptItemDraft
ReceiptService --> ReceiptDraft
ReceiptService --> ExpenseCsvStore
ExpenseCsvStore --> CsvCodec
ExpenseCsvStore --> AtomicFiles
Writing --> ExpenseCsvStore
CSVReader --> ExpenseCsvStore
```

Đóng gói: field private/final, list sao chép phòng vệ; composition hóa đơn–món; tách model, kiểm tra nghiệp vụ, lưu trữ và adapter UI. Chưa tạo kế thừa/interface hình thức; interface OCR sẽ do Đại đề xuất.
