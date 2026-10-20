# Hướng dẫn nhóm bài tập lớn OOP quản lý chi tiêu

## Thành viên và trách nhiệm

| Thành viên | Trách nhiệm |
| --- | --- |
| Minh Quyền | Dữ liệu, model, lưu CSV và tích hợp |
| Trọng Trung | Giao diện JavaFX, lịch sử và thống kê |
| Văn Đại | OCR, tách thông tin hóa đơn và phân loại |

## Bắt đầu

Đọc [README tiếng Việt](README.md) để chuẩn bị JDK 21, JavaFX SDK 21 và chạy bằng `run-team.cmd`. Đặt `JAVA_HOME` và `JAVAFX_LIB` trong môi trường của máy; không ghi cứng đường dẫn vào source.

Chạy từ thư mục gốc để các file dữ liệu có vị trí nhất quán. Sao lưu dữ liệu cũ trước khi đổi nhánh hoặc cập nhật schema; không ghi đè dữ liệu thật bằng dữ liệu thử.

## Bàn giao tuần 1

- [PR #1](https://github.com/NeyuQ3306/expense-tracker-oop/pull/1): hợp đồng hóa đơn và lưu CSV của Quyền.
- [PR #2](https://github.com/NeyuQ3306/expense-tracker-oop/pull/2): giao diện và thống kê của Trung.
- [PR #4](https://github.com/NeyuQ3306/expense-tracker-oop/pull/4): OCR của Đại, thay thế bản mock PR #3.

Các phần này còn trong quy trình review và tích hợp. Theo dõi mã commit, môi trường và kết quả kiểm thử ở từng PR. Không coi kết quả một máy là nghiệm thu cả nhóm.

## Quy trình cộng tác

Đọc [CONTRIBUTING.md](CONTRIBUTING.md) và [ROADMAP.md](docs/ROADMAP.md). Mỗi nhiệm vụ một nhánh; review chéo trước khi merge. PR dữ liệu của Quyền cần Trung hoặc Đại review. Các PR phụ thuộc cần cập nhật theo `main` sau mỗi lần merge.

Không đưa dữ liệu chi tiêu thật, hóa đơn riêng hoặc cấu hình chứa bí mật lên GitHub. Chỉ chạy một app trên mỗi thư mục dữ liệu.

## Nguồn tham khảo

Kế thừa https://github.com/Amarjeet06/finance-tracker tại commit `6805e9e0cffc86e9d915d818d7af9268e48da7b0`. Giữ [LICENSE](LICENSE) và [README gốc](docs/README_UPSTREAM.md). Phần nhóm tự phát triển được mô tả trong từng PR.

## Hợp đồng dữ liệu tuần 1

Model và schema được đề xuất tại [docs/WEEK1_DATA_CONTRACT.md](docs/WEEK1_DATA_CONTRACT.md). Trung và Đại cần review hợp đồng trước khi merge PR #1. Chạy `test-data.cmd` để kiểm tra dữ liệu độc lập; nguồn dữ liệu dùng chung là `spendings.csv`.
