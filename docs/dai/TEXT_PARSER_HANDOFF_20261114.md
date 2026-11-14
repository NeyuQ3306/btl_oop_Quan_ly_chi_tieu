# Đại — bàn giao parser nhập câu tiếng Việt (#23)

Ngày 14/11/2026. Căn cứ phân công 13/11 và issue #23; base main
`29b0289ab0b5df3304d87a32d29681a6ad7c7a03`.

## Phạm vi và trạng thái

Parser Java chạy tại máy, chỉ tạo bản nháp; không gọi mạng, LLM, OCR,
UI hoặc ghi CSV. Tái sử dụng nguyên trạng KeywordClassifier trên main.
Đã ghép hợp đồng PR #27 tại `580878ce18108905e3809ca8932dcc6f62f6facb`.
`VietnameseExpenseParser implements TextExpenseParser`; overload UUID trả đúng
TextExpenseDraft/Line của Quyền. Không sửa model hoặc hàm lưu của Quyền.
Overload String và Draft/Row cũ được giữ để chẩn đoán chi tiết và hồi quy;
UI dùng interface UUID bên dưới. PR #25 chứa dependency #27 và cần ghép #27 trước.

## Cách gọi cho Quyền và Trung

```java
TextExpenseParser parser = new VietnameseExpenseParser();
java.util.UUID id = java.util.UUID.randomUUID(); // tạo một lần cho một lần nhập
TextExpenseDraft draft = parser.parse(id,
    "Hôm qua ăn sáng 35k, đổ xăng 50, mua sách 120k",
    java.time.LocalDate.of(2026, 11, 13));
// Trung hiển thị draft.lines(); giữ source và requestId khi sửa.
// Sau người dùng chọn nghìn cho dòng xăng:
var lines = new java.util.ArrayList<>(draft.lines());
var fuel = lines.get(1);
lines.set(1, new TextExpenseDraft.Line(fuel.source(), fuel.date(), "đổ xăng",
    50000L, fuel.category(), java.util.Set.of()));
var confirmed = new TextExpenseDraft(draft.requestId(), lines);
// Chỉ gọi sau xác nhận: new ExpenseCsvStore(csvPath).saveTextBatch(confirmed);
```

Caller cung cấp ngày tham chiếu (app có thể dùng ngày hiện tại tại nơi người dùng)
và requestId; parser không tự lấy đồng hồ, sinh ID hoặc cam kết chống lưu lặp.
Giữ cùng ID cho các lần sửa/thử lưu của một lần nhập. Quyền chịu trách nhiệm
idempotency và ghi nguyên nhóm. Với nhập mới, caller tạo ID mới.

| Trường | Ý nghĩa ghép vào model #22 |
|---|---|
| Draft.requestId | ID lần nhập do caller quản lý |
| Draft.sourceText / referenceDate | Toàn bộ câu và ngày tham chiếu |
| Row.sourceText | Đoạn nguyên văn; chỉ bỏ khoảng trắng ở hai mép và dấu phân cách giữa khoản |
| startOffset / endOffset | Vị trí UTF-16 trong câu đầu vào, end exclusive; substring phải bằng sourceText |
| date | Ngày riêng của dòng; null nếu không hiểu/ngày không hợp lệ |
| description | Nội dung sau khi bỏ tiền có đơn vị và mốc ngày hỗ trợ |
| amountText | Chuỗi số/tiền để UI hỏi lại; nhiều ứng viên thì hiển thị cả sourceText |
| amountVnd | Long VND nguyên, null khi thiếu/chưa xác định/sai; không chuyển null thành 0 |
| category | Khóa có sẵn của KeywordClassifier; ăn sáng/trưa/tối/vặt ánh xạ qua từ khóa “đồ ăn” |
| reviews | Set cảnh báo có kiểu; UI phải hiển thị và cho giải quyết trước lưu |

Draft/Row bất biến. UI copy sang model chỉnh sửa của nhóm; không sửa trực tiếp list/set.
Đơn vị thiếu phải được chọn rõ: dòng xăng `50` vẫn null; chọn nghìn → 50.000đ.
Không được coi một amountVnd khác null là đủ để tự lưu nếu reviews còn cảnh báo.
Parser không tự xóa cảnh báo sau khi người dùng sửa: UI/model chung quản lý xác nhận,
hàm lưu kiểm tra lại mọi dòng. Không lấy tổng toàn câu làm khoản chi thứ tư.

| Cảnh báo | Xử lý trước lưu |
|---|---|
| MISSING_AMOUNT | Nhập số tiền |
| MISSING_UNIT | Chọn đơn vị, tính lại VND; không tự nhân 1000 |
| INVALID_AMOUNT | Sửa số âm, 0, vượt long, phân cách hoặc phần lẻ VND |
| AMBIGUOUS_AMOUNT | Kiểm tra toàn câu: nhiều giá hoặc số lượng, không tự chọn một giá |
| MISSING_DESCRIPTION | Bổ sung nội dung |
| REVIEW_CATEGORY | Chọn/xác nhận danh mục Other hoặc danh mục khác |
| INVALID_DATE / REVIEW_DATE | Chọn ngày, kiểm tra cả các dòng kế thừa mốc đó |

## Ánh xạ sang hợp đồng PR #27

- MISSING_AMOUNT/MISSING_UNIT/INVALID_AMOUNT/AMBIGUOUS_AMOUNT → Field.AMOUNT.
- INVALID_DATE/REVIEW_DATE → Field.DATE.
- MISSING_DESCRIPTION → Field.DESCRIPTION; REVIEW_CATEGORY → Field.CATEGORY.
- Giữ nguyên UUID, source, ngày, nội dung, tiền, danh mục; không tự xóa cảnh báo.
- Giá trị vượt 9.007.199.254.740.991đ trả null + AMOUNT theo giới hạn lưu/UI.
- Các bảng Draft/Row và reviews ở trên mô tả API chẩn đoán String;
  UI dùng `TextExpenseDraft.lines()` và `Line.needsConfirmation()` (enum Field),
  không phụ thuộc enum Review. Chi tiết amountText có thể lấy bằng API chẩn đoán;
  source vẫn đủ để hỏi lại đơn vị trên màn hình.

## Cặp câu → kết quả mong đợi

Ngày tham chiếu cố định **13/11/2026**, trừ ca nêu riêng.

| Câu | Ngày, số tiền và kết quả |
|---|---|
| Hôm qua ăn sáng 35k, đổ xăng 50, mua sách 120k | 3 dòng ngày 12/11: 35.000 Food; null Transportation + MISSING_UNIT; 120.000 Education. Chọn nghìn cho xăng thì tổng 205.000đ |
| Thứ hai tuần trước mua sách 1 triệu 2, hôm nay ăn trưa 50 nghìn | 02/11: 1.200.000 Education; 13/11: 50.000 Food |
| cơm 35k và xăng 50k | 2 dòng 35.000 Food và 50.000 Transportation |
| cơm và nước 50k | 1 dòng 50.000 Food; không tách tên ghép |
| cơm 1,5tr, sách 50k | 2 dòng 1.500.000 và 50.000; không tách dấu phẩy thập phân |
| mua sách 120.000đ | 120.000 Education |
| cơm 120,000đ | 120.000 Food |
| cơm 1 triệu 25 | 1.250.000 Food (đuôi là phần thập phân triệu) |
| cơm 0,5k | 500 Food |
| ăn trưa 50 | null, MISSING_UNIT |
| mua sách | null, MISSING_AMOUNT |
| cơm -35k / cơm 0đ / cơm 12.34đ | null, INVALID_AMOUNT (ba đầu vào riêng) |
| cơm 999999999999999999999k | null, INVALID_AMOUNT, không overflow |
| cơm 35k 50k | null, AMBIGUOUS_AMOUNT |
| mua 2 sách 120k | 120.000 là ứng viên nhưng AMBIGUOUS_AMOUNT, phải xác nhận ý nghĩa số lượng |
| 35k | 35.000, MISSING_DESCRIPTION và REVIEW_CATEGORY |
| xyz 35k | Other + REVIEW_CATEGORY |
| ngày 2/11/2026 mua sách 35k | 02/11/2026, 35.000 |
| 31/2/2026 cơm 35k, sách 50k, hôm nay xăng 60k | Hai dòng đầu date=null + INVALID_DATE; dòng cuối ngày 13/11 và hết cảnh báo ngày |
| thứ hai cơm 35k / ngày mai cơm 35k | date=null + REVIEW_DATE; bản đầu không suy đoán mốc ngoài phạm vi |
| Chủ nhật tuần trước cơm 35k | 08/11/2026 |
| thứ hai tuần trước cơm 35k (tham chiếu 01/01/2027) | 21/12/2026 |
| cơm 35k chuyển khoản | Giữ “chuyển khoản” trong câu gốc, không có trường phương thức thanh toán riêng |

Dấu chấm phẩy, xuống dòng hoặc dấu phẩy không nằm giữa hai chữ số tách khoản.
“và/rồi” chỉ tách sau đoạn đã có số. Header “Hôm qua:” trên dòng riêng áp dụng
cho các dòng sau. Ngày mặc định là referenceDate; ngày chung được dùng đến mốc mới.
Tuần bắt đầu thứ hai, “tuần trước” là tuần lịch trước chứ không phải thứ gần nhất.

## Kiểm tra đã thực hiện

- Biên dịch target Java 17 bằng Eclipse compiler đã có trong môi trường, chạy với OpenJDK 21.
- VietnameseExpenseParserTest: **85 checks PASS**; gồm ví dụ nghiệm thu, số tiền,
  mốc ngày, biên năm, cảnh báo, Unicode dạng tổ hợp, offset nguồn, bất biến và giới hạn đầu vào.
- KeywordClassifier là bản nguyên trạng lấy từ main; không đổi đường OCR.
- Kiểm thử nguyên trạng của Quyền TextExpenseBatchTest: PASS.
- TextExpenseParserIntegrationTest: 37 kiểm tra PASS, thêm 7 kiểm tra ở tiến trình JVM mới.
  Luồng thật parser → model → CSV → CSVReader: chặn nhóm còn thiếu đơn vị, chọn
  50.000đ rồi lưu đúng 205.000đ; không lưu trùng; hai ngày độc lập; lỗi ghi rồi thử lại;
  đọc CSV cũ; tổng, danh mục và ngày sau mở lại khớp. Chỉ dùng dữ liệu giả trong thư mục tạm.
- Có workflow Java 21 Ubuntu/Windows và launcher Windows; kết quả CI phải xem ở PR,
  không coi kiểm tra local là đã chạy trên laptop Trung.

Trên Windows ở thư mục repo (JDK 17+):

```bat
tools\test-text-parser.cmd
```

Không cần Tesseract/Python/JavaFX để chạy bộ test parser.

## Giới hạn và bước ghép

Đây là grammar theo quy tắc, không phải hiểu mọi câu tiếng Việt. Chưa nhận số tiền
viết hoàn toàn bằng chữ, ngày tự nhiên ngoài các mẫu công bố, tổng/giảm giá/tiền trả lại,
hay tự tách chắc chắn nhiều khoản không có dấu phân cách. Nhiều số trong một khoản
được yêu cầu duyệt, không coi là đầu ra đã đủ điều kiện lưu. Chuỗi rỗng trả list rỗng;
UI phải chặn lưu nhóm rỗng. Giới hạn 20.000 ký tự; lỗi đối số được trả bằng exception,
UI phải giữ nội dung và hiển thị lỗi. Cần Quyền/Trung review bản ghép trước merge.

Đã kiểm tra lớp lưu và dữ liệu cấp cho lịch sử/biểu đồ/mở lại bằng integration test.
Chưa thao tác màn hình nhập câu hoặc biểu đồ thực tế, chưa chạy laptop Trung;
không gọi đó là đã nghiệm thu luồng UI hoàn chỉnh. Nhánh này không sửa UI của Trung.

Đọc mã PR #27 và chạy kiểm thử không phát hiện lỗi chặn các ca đã đo. Hạn chế:
source chỉ giữ trong bản nháp, CSV lưu description; khóa chống lặp trong cùng tiến trình
và sau mở lại không chứng minh an toàn khi hai ứng dụng khác nhau ghi cùng file.
Không thay đổi các giới hạn này trong phần parser của Đại.

## Phối hợp OCR MINISTOP với Trung

Dùng nhánh PR #21 `fix/dai-multiline-demo`, không lấy main rồi cho rằng đã có sửa OCR.
Hồ sơ trước ở commit `ad6708444ef6170d91fc4045d05a6c332b4f6fa3`; chuẩn đối chiếu
MINISTOP: 3 món, số lượng 1 mỗi món, thành tiền 4.000 + 13.000 + 6.000 = 23.000đ.
Trung chạy launcher OCR của PR #21 trên laptop trình chiếu, ghi SHA, phiên bản
Tesseract/Python, cấu hình OCR bổ sung, ảnh bản nháp trước sửa, các trường sửa tay,
ảnh sau lưu và sau mở lại. Lượt hiện tại không tái chạy OCR/laptop nên không thêm
kết quả mới vào số liệu OCR. Nếu khác chuẩn, Đại đối chiếu đầu ra thô tại máy với
parser; không bật dữ liệu mẫu hoặc điền sẵn đáp án. Minh chứng OCR và nhập chữ tách riêng.
