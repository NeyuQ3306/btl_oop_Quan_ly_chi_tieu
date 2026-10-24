# Trung — tuần 2: nối OCR với giao diện

## Nền tuần 1 đã chốt

PR #5 đã merge vào main ngày 22/10/2026 tại `c29d1804da1e857dc4d4d3c20c9fd501218aec8d`.
PR #1/#2 đã merged theo lịch sử. Các minh chứng và giới hạn OCR tuần 1 được giữ nguyên tại docs/quyen/WEEK1_ACCEPTANCE_20261022.md.
Nhánh này phát triển từ đúng bản main đó; không sao chép các class OCR cũ từ máy Trung.

## Đã triển khai

- Menu **Hóa đơn (OCR / nhập tay)** truyền TesseractReceiptExtractor qua ReceiptOcrBindings vào form; dùng nguyên parser/model/service đã tích hợp.
- Nhãn form phản ánh đúng chế độ: mẫu, chỉ lưu, hoặc có OCR.
- Chọn PNG/JPG/JPEG, tối đa 20 MB. OCR chạy nền; trong lúc đọc khóa sửa/lưu và cho hủy. Engine hiện có timeout 20 giây.
- OCR ném lỗi, không đọc được Tesseract hoặc trả hoàn toàn rỗng: giữ nguyên bản đang nhập, hiện lỗi/cảnh báo và cho nhập tay.
- Kết quả thiếu một phần vẫn đưa vào form để người dùng sửa. Thiếu ngày/tổng giữ ô trống; không chuyển thiếu tiền thành 0.
- Người dùng sửa ngày/tên/từng món/tiền/danh mục, thêm/xóa món và xác nhận trước khi ghi. Kết quả đọc ảnh không tự lưu.
- Tổng lệch bị chặn. Lưu thật qua ReceiptService; giữ cơ chế retry cùng UUID và chống lưu lặp của tuần 1. Sau lưu mở lịch sử/báo cáo để đọc dữ liệu mới.

## Chạy trên Windows

Dùng clone riêng nếu thư mục cũ còn các commit tuần 2 cục bộ `35e6dbd`, `51aefd7`, `fc24000`. Không reset hoặc ghi đè chúng; bản này đã đưa lại phần nối OCR dựa trên main mới.

```powershell
cd C:\Users\Admin
git clone --branch feat/trung-week2-ui-ocr https://github.com/NeyuQ3306/expense-tracker-oop.git expense-tracker-trung-week2
cd expense-tracker-trung-week2
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-21.0.12.8-hotspot'
$env:JAVAFX_LIB = 'E:\PTIT\CSDL\openjfx-21.0.12_windows-x64_bin-sdk\javafx-sdk-21.0.12\lib'
$env:TESSERACT_CMD = 'C:\Program Files\Tesseract-OCR\tesseract.exe'
& $env:TESSERACT_CMD --list-langs
.\tests\run-trung-week2.cmd
.\run-team.cmd
```

JAVA_HOME/JAVAFX_LIB là ví dụ theo môi trường Trung đã dùng; kiểm tra lại đường dẫn trên máy. Cần JDK21, JavaFX21 x64, Tesseract cùng `vie` và `eng`. Chạy từ gốc clone. Không đưa spendings.csv, ảnh hóa đơn riêng, build/classes lên Git.

Runner tuần 2 chạy bộ kiểm thử hiện có trước, sau đó kiểm tra form OCR. Không tương tác với cửa sổ kiểm thử tự động. Giữ các thư mục log được runner in ra. Dữ liệu kiểm thử độc lập với dữ liệu demo.

## Kết quả đã thực thi

Linux, Temurin JDK21.0.13+9, JavaFX21.0.2, Monocle21.0.2:

| Bộ kiểm thử | Số kiểm tra PASS |
|---|---:|
| UI/data/hồi quy tuần 1 | 156 |
| OCR unit hiện tại | 42 |
| Bố cục | 23 |
| Parser fixture từ ảnh người dùng | 30 |
| Danh mục | 20 |
| Hợp đồng OCR → UI → CSV | 16 |
| Xuất minh chứng OCR | 10 |
| UI OCR tuần 2 | 24 |
| Tổng | **321** |

Model contract và JVM restart cũng PASS (JVM mới: 10 dòng, 307530.50 VND). [Log thực thi](evidence/linux-20261022.log), [SHA256 source/test/script đã chạy](evidence/source-sha256-20261022.txt).

24 kiểm tra UI dùng engine được truyền vào để chủ động tạo kết quả/lỗi/hủy; parser, control JavaFX và dịch vụ CSV chạy thật. Đây không phải số ảnh OCR đúng. Đã chạy CMD runner trên máy Trung ngày 22/10/2026 tại `8731597`: 317 kiểm tra PASS, model contract và JVM restart PASS. Xem [log Windows](evidence/windows-20261022/README.md). Native FileChooser đã chọn ảnh thật và trả kết quả vào form; độ chính xác ảnh WinMart chưa đạt. CI Windows tại `4f03213` đã PASS cả hai cấu hình lưu chậm 800/2500 ms: [run 39815533068](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/39815533068).

Linux tái hiện: đặt JAVA_HOME, JAVAFX_LIB (Linux), MONOCLE_JAR rồi chạy `bash tests/run-trung-week2-headless.sh`.

## Còn phải nghiệm thu trước khi chốt tuần 2

- Đã thử luồng ảnh thật sau sửa tay ngày 24/10: 1 giao dịch 590000 VND, báo cáo khớp, mở lại giữ nguyên. Xem [biên bản](evidence/windows-20261024/README.md); OCR vẫn chưa đạt, chưa có log xác minh SHA chạy trên máy.
- Đã thử native FileChooser, hủy đọc và nhập tay khi thiếu Tesseract trên máy Trung; minh chứng bổ sung ngày 23/10 nằm trong [biên bản thao tác](MANUAL_ACCEPTANCE.md).
- Cùng nhóm chạy trên ít nhất hai máy; Quyền review tích hợp/lưu. Chưa tự chốt v0.2 hoặc merge.
- Đại sửa parser/encoding/tổng và loại dòng địa chỉ dựa trên lỗi đã đo; không coi demo tuần 1 là OCR ảnh thật chính xác. VAT/phí/giảm giá chưa được tự phân bổ: phải sửa tổng và các khoản cho khớp, chưa hỗ trợ thì ghi giới hạn.
- Dùng kịch bản bên dưới để hoàn thiện ảnh/slides chung. Bảng kết quả ảnh thật và báo cáo nhóm chỉ ghi các lần thực sự đã thử.

## Minh chứng và bàn giao review — 23/10/2026

[Ảnh thao tác và checklist còn lại](MANUAL_ACCEPTANCE.md). PR đủ để review phần UI; chưa phải nghiệm thu toàn bộ OCR hoặc bản nộp cuối. Kết quả Windows thực tế là 317; bảng 321 phía trên là log Linux trước đó, không dùng thay thế cho kết quả máy Trung.

## Hồ sơ bổ sung 24/10

- [Hướng dẫn sử dụng](USER_GUIDE.md)
- [Nội dung 5 slide và lời trình bày](SLIDES_TRUNG.md)
- [Minh chứng hóa đơn thật sau sửa tay](evidence/windows-20261024/README.md)


## Quyết định nghiệm thu chung — 24/10/2026

PR #6 đã được Quyền APPROVE tại aacf186 trong phạm vi UI/hồ sơ. Đợt nghiệm thu hai máy chưa chạy: Quyền máy 1, Trung máy 2; SHA chung chưa chốt sau tích hợp. Xem [checklist và mẫu biên bản máy Trung](MACHINE2_ACCEPTANCE.md). Log/ảnh cũ giữ làm minh chứng các lần trước, không chuyển thành PASS cho SHA mới.

Word và slide bản cuối làm sau khi app hoàn thiện chức năng/giao diện; nội dung slide hiện tại là bản nháp làm nguồn. Chờ SHA chung và bộ ảnh/đáp án của Đại để chạy đầy đủ runner cùng các bước thủ công trên máy Trung. Không cần chạy lại suite chỉ vì bổ sung tài liệu này.
