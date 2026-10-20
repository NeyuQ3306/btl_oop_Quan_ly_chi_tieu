# Expense Tracker OOP — nhóm 3 thành viên

Minh Quyền: dữ liệu/tích hợp. Trọng Trung: UI/thống kê. Văn Đại: OCR/phân loại.

Nguồn gốc: https://github.com/Amarjeet06/finance-tracker
Commit gốc: 6805e9e0cffc86e9d915d818d7af9268e48da7b0. Giữ LICENSE MIT và README gốc.

## Trạng thái
Repo nhóm private: https://github.com/NeyuQ3306/expense-tracker-oop. Đã nhập source gốc cùng lịch sử Git và thêm cấu hình nhóm. Chưa triển khai OCR; chưa mời thành viên hoặc bật bảo vệ main. File chạy mới đã được rà soát nhưng chưa chạy trên Windows/JDK 21.

## Chạy Windows từ PowerShell
Cài JDK 21 và JavaFX SDK 21 cho Windows cùng kiến trúc máy; thay đường dẫn ví dụ bằng đường dẫn máy bạn.
```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
$env:JAVAFX_LIB = 'C:\javafx-sdk-21\lib'
.\run-team.cmd
```
Không sửa script để ghi cứng đường dẫn máy. Script biên dịch src/*.java hiện có, không biên dịch src/legacy. Khi chuyển package hoặc thêm thư viện OCR, Quyền cập nhật cấu hình cùng Đại trong một PR riêng.
Chạy từ gốc repo giúp dùng categories.txt hiện có; các script cũ chạy từ src có thể tạo dữ liệu ở vị trí khác. Nếu đã có dữ liệu cũ, sao lưu và chuyển theo hướng dẫn của Quyền, không ghi đè.

## Bắt đầu làm việc
```sh
git clone https://github.com/NeyuQ3306/expense-tracker-oop.git
cd expense-tracker-oop
git remote add upstream https://github.com/Amarjeet06/finance-tracker.git
```
Đọc CONTRIBUTING.md trước khi tạo nhánh. Không push code công việc trực tiếp vào main.
Cần username GitHub chính xác của Trung và Đại để mời quyền Write và hoàn thiện CODEOWNERS.
Bảo vệ main chưa được bật: nhóm áp dụng quy tắc PR + 1 review thủ công cho đến khi thiết lập được trên GitHub.

## Quy trình
Đọc CONTRIBUTING.md. Mỗi việc một nhánh; PR nhỏ; review chéo. Không nhập source từ ZIP rồi bỏ thông tin nguồn.

## Phần nhóm dự kiến phát triển
ReceiptDraft và lưu hóa đơn/từng món; màn hình xác nhận; OCR và phân loại từ khóa. Những chức năng này là kế hoạch, chưa hoàn thành.

## Bàn giao tuần 1 của Minh Quyền (PR nháp)
Xem [hợp đồng dữ liệu và hướng dẫn tích hợp](docs/WEEK1_DATA_CONTRACT.md). Chạy `test-data.cmd` để kiểm thử dữ liệu độc lập. Model/schema mới cần Trung và Đại review trước khi merge.
