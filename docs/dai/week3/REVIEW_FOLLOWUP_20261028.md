# Đối chiếu review của Quyền — phần Đại, 28/10/2026

Review xác nhận parser/classifier, runner và tài liệu đã được bổ sung; lưu ý 8/19 thuộc d5e7f7c, không mặc định là phép đo ở head mới.

## Minh chứng mới đã kiểm tra trực tiếp

Run [40530096897](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40530096897) chạy mã tại **69e4a955e6ee30b796c4ecff5861a2708b282093**. Hai job Windows 800ms và 2500ms đều success. Đây là SHA mã tối ưu đối chiếu tên, không phải SHA tài liệu 9722849.

Job Windows 800ms đã chạy toàn bộ tests/run-demo4-windows.ps1 sau bản vá ghi Java version, tạo kết quả bốn ảnh và upload [artifact 12746168390](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40530096897/artifacts/12746168390).

| Ảnh | Món đúng đủ trường | Tổng đúng | Trường cần sửa | Thêm/xóa dòng |
| --- | --- | --- | --- | --- |
| 00002140 | 3/3 | Có | Cửa hàng | 0/0 |
| 00002906 | 1/1 | Có | Cửa hàng | 0/0 |
| 00003116 | 1/1 | Có | Không | 0/0 |
| 00005659 | 0/1 | Có | Tên món DASANI | 0/0 |
| Tổng | 5/6 | 4/4 | 3 trường | 0/0 |

DASANI giữ SL6, thành tiền 26.400đ, danh mục Food; tên vẫn cần sửa. Kết quả trên lấy từ accuracy.csv/fields.tsv được in trong log, không suy ra từ CI success.

Runner trong workflow dùng **pwsh**, vì vậy bằng chứng CI này không chứng minh toàn bộ runner đã chạy trên Windows PowerShell 5.1 ở máy Trung. Review chỉ xác nhận riêng bước Start-Process chạy thành công trên 5.1; không nâng thành nghiệm thu toàn bộ runner trên máy 2.

## Phân biệt các phép đo

- 12 ảnh tại d5e7f7c: OCR bổ sung 8/19 món, tổng 11/12; đây vẫn là số liệu đã xác nhận trong hồ sơ trước.
- Run mới tại 69e4a95 có log EVALUATED_IMAGES=12 và lưu build/dai-twelve-final trong artifact. Log không in bảng accuracy của lượt bổ sung này; chưa đọc CSV trong artifact thì không gán 8/19 cho lần đo mới.
- 4 ảnh demo tại 69e4a95: 5/6 món, 4/4 tổng như bảng trên. Không so trực tiếp tỷ lệ này với 8/19 vì khác tập và mẫu số.
- Commit tài liệu không phải lần chạy OCR mới.

## Mục còn mở

Cảnh báo “OCR bổ sung chưa sẵn sàng” khi chọn ảnh hỏng chưa có nguyên nhân được xác nhận. Không kết luận lỗi model hoặc lỗi cài đặt chỉ từ thông báo chung; cần log của lần tái hiện và xác nhận ứng dụng vẫn cho nhập tay.

Quyền/Trung phụ trách nghiệm thu hai laptop cùng SHA tích hợp. Đại cung cấp minh chứng OCR và runner. Review trong ảnh không yêu cầu viết lại các bản sửa đã được xác nhận; lần cập nhật này bổ sung truy xuất nguồn bằng chứng và giới hạn kết luận.
