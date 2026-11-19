# Bài tập lớn OOP — Quản lý chi tiêu

Ứng dụng Java trên máy tính giúp ghi nhận khoản chi, quản lý danh mục, xem lịch sử và thống kê. Nhóm phát triển thêm chức năng nhập hóa đơn bằng ảnh: nhận dạng văn bản (OCR), xem và sửa từng món, xác nhận rồi lưu chi tiêu.

**Nhóm thực hiện:** Minh Quyền · Trọng Trung · Văn Đại  
**Công nghệ:** Java 21, JavaFX 21, lưu dữ liệu CSV/TXT.

## Chạy bản demo cập nhật trên Windows

Chuẩn bị JDK 21 và JavaFX 21 theo mục cài đặt bên dưới. Từ thư mục dự án, chạy:

```powershell
git switch main
git pull --ff-only origin main
.\run-team.cmd --demo
```

Chế độ demo nạp 42 giao dịch mẫu từ tháng 9 đến tháng 11/2026 ở lần mở đầu tiên và lưu trong `%LOCALAPPDATA%\ExpenseTrackerOOP\Demo2026`. Chạy `.\run-team.cmd` để dùng dữ liệu thật. Trang chủ hiển thị lịch tháng, các chức năng mở bên phải menu.

Để thử hỏi đáp bằng model, [cài Ollama cho Windows](https://ollama.com/download/windows), mở Ollama và chạy `ollama pull qwen3:4b-instruct`. Sau đó vào **Hỏi đáp chi tiêu**, nhập “Tháng 11/2026 khoản chi nào bé nhất?”. Kết quả ghi **Qwen3 4B · Ollama** khi model được sử dụng. Ứng dụng dùng bộ nhận diện dự phòng khi Ollama không khả dụng.

## Điều phối tuần 2 — 25/10/2026

Bản tuần 2 đang tích hợp tại PR #8. [Quy trình nghiệm thu hai máy](docs/quyen/week2/TWO_MACHINE_ACCEPTANCE.md): **Quyền — máy 1, Trung — máy 2**, cùng SHA sau khi ghép cập nhật đã review; Đại phụ trách ảnh/đáp án và đánh giá OCR. Đã tích hợp và CI PASS tại **34f0088261446b8eb64501ace62e4bf2741f9584** ([biên bản](docs/quyen/week2/INTEGRATION_20261025.md)); hai máy dùng đúng SHA này, chưa có kết quả nghiệm thu đợt mới.

**Word và slide bản cuối sẽ hoàn thiện sau khi app hoàn thiện chức năng và giao diện**, dùng ảnh chụp từ bản cuối. Minh chứng kiểm thử vẫn lưu trong quá trình phát triển. Các mục mô tả tuần 1 bên dưới là mốc bàn giao lịch sử; xem [bản tích hợp tuần 2](docs/quyen/week2/README.md) cho luồng OCR–UI hiện tại.

## Tình trạng dự án

Bản tuần 1 tích hợp model/lưu CSV, UI hóa đơn mẫu và OCR độc lập qua [PR #5](https://github.com/NeyuQ3306/expense-tracker-oop/pull/5). Xem [biên bản nghiệm thu và kết quả kiểm tra](docs/quyen/WEEK1_ACCEPTANCE_20261022.md).

| Phần việc | Người phụ trách | Bàn giao |
| --- | --- | --- |
| Model hóa đơn, kiểm tra và lưu CSV | Minh Quyền | [PR #1](https://github.com/NeyuQ3306/expense-tracker-oop/pull/1) |
| Giao diện hóa đơn, lịch sử và thống kê | Trọng Trung | [PR #2](https://github.com/NeyuQ3306/expense-tracker-oop/pull/2) |
| OCR, tách thông tin và phân loại từ khóa | Văn Đại | [PR #4](https://github.com/NeyuQ3306/expense-tracker-oop/pull/4) |

PR #3 là bản OCR mock cũ, được thay thế bởi PR #4. PR #5 giữ lịch sử các nhánh thành phần; không merge lại từng bộ chức năng. Tuần 1 nghiệm thu UI hóa đơn mẫu và OCR độc lập; luồng chọn ảnh → OCR nền → sửa → lưu thuộc tuần 2.

## Chức năng

Nền ứng dụng hỗ trợ:
- Thêm khoản chi theo ngày, danh mục, số tiền và ghi chú.
- Quản lý danh mục; xem lịch sử và báo cáo biểu đồ.
- Đặt mục tiêu tiết kiệm và cảnh báo vượt ngưỡng.

Phần nhóm đã bổ sung trong bản tuần 1:
- Xem, sửa hóa đơn có nhiều món và nhiều danh mục.
- Lưu từng món, kiểm tra lệch tổng và tránh lưu trùng hóa đơn.
- Đọc ảnh bằng OCR, gợi ý danh mục và cảnh báo thông tin còn thiếu.

OCR hiện chạy độc lập; chưa nối chọn ảnh trong GUI. Demo ảnh Việt Nam đã đối chiếu: ngày đúng, tổng thiếu, 0/6 món đúng và một dòng địa chỉ bị nhận thành món; cần sửa/thêm thủ công. Xem [bảng đánh giá](docs/dai/evidence/week1-20261022/DOI_CHIEU_ANH_DEMO.md). Mục tiêu tiết kiệm từ source gốc chưa phải ngân sách tháng hoàn chỉnh.

## Chuẩn bị môi trường Windows

1. Cài **JDK 21** có cả `java` và `javac`.
2. Tải và giải nén **JavaFX SDK 21 cho Windows**, đúng kiến trúc máy.
3. Xác định thư mục `lib` chứa `javafx.controls.jar`.
4. Mở PowerShell tại thư mục gốc dự án.

Đặt hai biến môi trường theo vị trí cài đặt trên máy. Ví dụ sau dùng JavaFX 21.0.12; nếu cài phiên bản khác, thay đúng đường dẫn:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21.0.11'
$env:JAVAFX_LIB = 'C:\Java\javafx-sdk-21.0.12\lib'

Test-Path "$env:JAVA_HOME\bin\javac.exe"
Test-Path "$env:JAVAFX_LIB\javafx.controls.jar"
.\run-team.cmd
```

Hai lệnh kiểm tra phải trả về `True`. Các biến trên áp dụng cho cửa sổ PowerShell hiện tại. Không sửa script để ghi cứng đường dẫn riêng.

## Sử dụng và lưu dữ liệu

Từ màn hình chính, chọn thêm khoản chi, điền ngày, danh mục, tiền và ghi chú rồi lưu. Mở lịch sử để kiểm tra; đóng và mở lại ứng dụng để xác nhận dữ liệu còn nguyên.

| Tệp hoặc thư mục | Mục đích |
| --- | --- |
| `spendings.csv` | Các khoản chi |
| `categories.txt` | Danh mục |
| `savingsGoal.txt` | Mục tiêu tiết kiệm |
| `reports/` | Báo cáo xuất ra |
| `src/` | Mã nguồn Java |
| `lib/` | Thư viện từ source gốc |
| `docs/` | Kế hoạch và tài liệu bàn giao |

Chạy bằng `run-team.cmd` từ gốc repo để thống nhất vị trí dữ liệu. Sao lưu trước khi đổi phiên bản hoặc định dạng CSV; dùng dữ liệu mẫu khi kiểm thử. Chỉ chạy một ứng dụng trên mỗi thư mục dữ liệu.

## Kiểm thử

Sau khi đặt JAVA_HOME và JAVAFX_LIB trong PowerShell:

```powershell
.\tests\run-quyen-week1.cmd
```

Bộ tích hợp hiện có 293 assertions, thêm model contract và kiểm tra đọc lại bằng JVM mới. Các log laptop lịch sử tại 6337fd7 có 283 assertions; 10 kiểm tra mới chỉ dành cho định dạng xuất log. Kết quả unit test không chứng minh độ chính xác nhận dạng ảnh thật.

Kiểm tra riêng dữ liệu bằng `test-data.cmd`. Cách cài Tesseract và demo OCR độc lập trong [hướng dẫn OCR Windows](docs/DAI_OCR_PHOTOSET_WINDOWS.md). Chỉ dùng ảnh và dữ liệu thử đã xử lý thông tin riêng.

## Làm việc nhóm

- Đọc [quy tắc đóng góp](CONTRIBUTING.md) trước khi sửa mã.
- Mỗi nhiệm vụ dùng một nhánh và một PR; không đưa code chức năng trực tiếp vào `main`.
- Cần review chéo trước khi merge; thay đổi model và CSV phải thống nhất giữa các module.
- Không commit dữ liệu chi tiêu thật, hóa đơn riêng, mật khẩu hoặc khóa truy cập.
- Xem [hướng dẫn nhóm](README_TEAM.md) và [phân công 3 tuần](docs/ROADMAP.md).

## Nguồn kế thừa và giấy phép

Dự án kế thừa [Amarjeet06/finance-tracker](https://github.com/Amarjeet06/finance-tracker), commit khảo sát `6805e9e0cffc86e9d915d818d7af9268e48da7b0`.

Nhóm tiếp tục dùng JavaFX và CSV/TXT; các PR nêu rõ phần tự phát triển. Giữ nguyên [giấy phép MIT](LICENSE). Nội dung README tiếng Anh trước khi Việt hóa được lưu tại [docs/README_UPSTREAM.md](docs/README_UPSTREAM.md).
