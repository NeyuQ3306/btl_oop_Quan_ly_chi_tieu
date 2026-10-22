# Bàn giao bộ ảnh OCR và Windows — Văn Đại

Cập nhật 22/10/2026. Tài liệu này thay trạng thái cũ “chưa có log laptop/chưa rà soát ảnh mới”. Chưa ký nghiệm thu v0.1.

## Minh chứng đã có

- [Log laptop đầy đủ](dai/evidence/week1-20261022/README.md): 283 assertions tại 6337fd7272bcc9ff202ec7e1a8c4f32cc39314f1, model contract và JVM restart. Hai thư mục có environment/compile/UI/contract. Không cần chạy lại nếu chỉ đối chiếu lần chạy này.
- [Nhật ký bộ 15 ảnh mới](dai/evidence/week1-20261021/sroie15-audit.md), [manifest](dai/evidence/week1-20261021/sroie15-manifest-reviewed.csv): run 39555293324 tại 8b75ed1526a98e692074e821efbf316ceb82ad5b; đã ghi rà soát 15/15 và hash. OCR thô 8/15 ngày, 11/15 tổng RM. Đây là dữ liệu Malaysia; không đo độ chính xác parser VND.
- Bộ v1 có số 13/15 ngày là lịch sử và từng lộ định danh; không sử dụng lại. Không commit ảnh riêng. Quyền tái phân phối dữ liệu SROIE chưa được xác minh.
- Demo Việt Nam: ngày 2015-11-04 khớp hồ sơ, total null so với 435000 VND, 1/6 món. Log tóm tắt cũ không có merchant hoặc từng món. [Bảng đối chiếu](dai/evidence/week1-20261022/DOI_CHIEU_ANH_DEMO.md) còn những trường chưa đánh giá.

## Chạy kiểm tra module

Chạy tại repo expense-tracker-oop, nhánh feat/dai-ocr-week1 đã cập nhật; cần JDK21 và Tesseract vie+eng. Nếu Tesseract không có trong PATH, đặt TESSERACT_CMD bằng đường dẫn exe cài trên máy. Không dùng gói Dai-OCR-BanGiao.zip rời cũ.

```powershell
powershell -ExecutionPolicy Bypass -File .\tests\run-dai-windows.ps1
```

Chế độ mặc định vẫn chỉ lưu ngày/tổng/số món/số cảnh báo. Bộ mới thêm kiểm tra định dạng đầu ra; không sửa lại số 283 trong log lịch sử.

## Thu chi tiết còn thiếu của ảnh demo

Giữ đúng hoadon_moi.png trong private-photos. Chỉ chạy tùy chọn này khi muốn ghi merchant, tên/số lượng/thành tiền/danh mục từng món và nội dung cảnh báo vào log cục bộ:

```powershell
powershell -ExecutionPolicy Bypass -File .\tests\run-dai-windows.ps1 -PhotoFolder .\private-photos -IncludeDetails
```

Script ghi SHA nguồn, SHA256 ảnh và các giá trị Java thực tế; không tự upload. Kết quả tại build/dai-windows/environment.txt và test-results.txt. Script ghi đè log trong thư mục build này; giữ bản cũ nếu cần. Các log lịch sử đã commit trong docs không bị sửa.

Đây là lần chạy mới, không gán cho log demo cũ. Đối chiếu ảnh với MERCHANT và ITEM[n], ghi đúng/sai/thiếu; không tự lấy chữ OCR làm nhãn chuẩn. Che thông tin riêng trước khi chia sẻ; không commit log chi tiết chưa kiểm tra. Nếu không còn ảnh demo gốc thì cần báo rõ và thống nhất dùng demo mới, không thay âm thầm ảnh của lần chạy cũ.

## Điều kiện còn lại

Đại cung cấp ảnh demo gốc và chi tiết thực tế để kết thúc đối chiếu. Quyền/Trung review, Quyền điều phối tích hợp PR #5. OCR chưa chính xác không phải yêu cầu phải sửa hoàn hảo trong tuần 1; yêu cầu là ghi lỗi có bằng chứng.
