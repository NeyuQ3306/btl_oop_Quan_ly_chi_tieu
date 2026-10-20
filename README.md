# Bài tập lớn OOP — Quản lý chi tiêu

Ứng dụng Java trên máy tính giúp ghi nhận khoản chi, quản lý danh mục, xem lịch sử và thống kê. Nhóm phát triển thêm chức năng nhập hóa đơn bằng ảnh: nhận dạng văn bản (OCR), xem và sửa từng món, xác nhận rồi lưu chi tiêu.

**Nhóm thực hiện:** Minh Quyền · Trọng Trung · Văn Đại  
**Công nghệ:** Java 21, JavaFX 21, lưu dữ liệu CSV/TXT.

## Tình trạng dự án

Mã nguồn trên `main` hiện là nền ứng dụng và cấu hình chung. Các phần dữ liệu, giao diện hóa đơn và OCR đang được bàn giao qua PR; chỉ coi là có trong bản chính sau khi được review và merge.

| Phần việc | Người phụ trách | Bàn giao |
| --- | --- | --- |
| Model hóa đơn, kiểm tra và lưu CSV | Minh Quyền | [PR #1](https://github.com/NeyuQ3306/expense-tracker-oop/pull/1) |
| Giao diện hóa đơn, lịch sử và thống kê | Trọng Trung | [PR #2](https://github.com/NeyuQ3306/expense-tracker-oop/pull/2) |
| OCR, tách thông tin và phân loại từ khóa | Văn Đại | [PR #4](https://github.com/NeyuQ3306/expense-tracker-oop/pull/4) |

PR #3 là bản OCR mock cũ, được thay thế bởi PR #4. Chưa đánh dấu nghiệm thu tuần 1 toàn nhóm; xem điều kiện trong [kế hoạch](docs/ROADMAP.md) và minh chứng ở từng PR.

## Chức năng

Nền ứng dụng hỗ trợ:
- Thêm khoản chi theo ngày, danh mục, số tiền và ghi chú.
- Quản lý danh mục; xem lịch sử và báo cáo biểu đồ.
- Đặt mục tiêu tiết kiệm và cảnh báo vượt ngưỡng.

Phần nhóm đang phát triển:
- Xem, sửa hóa đơn có nhiều món và nhiều danh mục.
- Lưu từng món, kiểm tra lệch tổng và tránh lưu trùng hóa đơn.
- Đọc ảnh bằng OCR, gợi ý danh mục và cảnh báo thông tin còn thiếu.

Mục tiêu của source gốc chưa phải chức năng ngân sách theo tháng hoàn chỉnh. Khả năng OCR và chất lượng nhận dạng được mô tả theo bộ ảnh thực tế trong PR, không bảo đảm đọc đúng mọi hóa đơn.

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

Trên nhánh dữ liệu của Quyền và các nhánh đã tích hợp phần đó:

```powershell
.\test-data.cmd
```

Trên nhánh giao diện của Trung có thêm bộ kiểm thử Windows và hướng dẫn trong `docs/trung/`. Các runner này chưa có trên `main` khi PR tương ứng chưa được merge. Với OCR, làm theo tài liệu trong PR #4 vì cần cài thêm Tesseract.

## Làm việc nhóm

- Đọc [quy tắc đóng góp](CONTRIBUTING.md) trước khi sửa mã.
- Mỗi nhiệm vụ dùng một nhánh và một PR; không đưa code chức năng trực tiếp vào `main`.
- Cần review chéo trước khi merge; thay đổi model và CSV phải thống nhất giữa các module.
- Không commit dữ liệu chi tiêu thật, hóa đơn riêng, mật khẩu hoặc khóa truy cập.
- Xem [hướng dẫn nhóm](README_TEAM.md) và [phân công 3 tuần](docs/ROADMAP.md).

## Nguồn kế thừa và giấy phép

Dự án kế thừa [Amarjeet06/finance-tracker](https://github.com/Amarjeet06/finance-tracker), commit khảo sát `6805e9e0cffc86e9d915d818d7af9268e48da7b0`.

Nhóm tiếp tục dùng JavaFX và CSV/TXT; các PR nêu rõ phần tự phát triển. Giữ nguyên [giấy phép MIT](LICENSE). Nội dung README tiếng Anh trước khi Việt hóa được lưu tại [docs/README_UPSTREAM.md](docs/README_UPSTREAM.md).
