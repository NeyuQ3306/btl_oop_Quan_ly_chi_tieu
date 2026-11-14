# Đại — mở rộng ảnh hóa đơn nhiều món và sửa parser

## Dữ liệu đã đưa lên repo

5 ảnh gốc ReceiptVQA ngoài bộ 12 cũ ở `tests/fixtures/multiline-real`, gồm 21 món:

| Ảnh | Món | Tổng theo ảnh | Bố cục |
|---|---:|---:|---|
| 00000337.jpg | 4 | 148000 | Mã vạch, đơn vị tính |
| 00000600.jpg | 4 | 410006 | Giá đăng ký/giá bán, số lượng 30/48/16/1 |
| 00001068.jpg | 4 | 134000 | Nhà sách, CK=0, ảnh xa/nghiêng |
| 00002124.jpg | 6 | 72000 | Nhà sách, CK=0, ảnh xa/nghiêng |
| 00004635.jpg | 3 | 160000 | Đồ uống, phí/đối soát sau tổng |

Nguồn và giấy phép CC BY-NC-SA 4.0, hash ảnh/nhãn, cách chọn và giới hạn nhãn được ghi trong README/manifest của bộ ảnh. Đây là bộ phát triển đã xem, không phải holdout. Không đưa đáp án hoặc tên ảnh vào mã chạy OCR. Giữ cả năm ca lỗi.

## Nguyên nhân và thay đổi

- Nhãn tổng bị mất nguyên âm (`TNG TIN`, `Công tin hàng`) làm parser tiếp tục coi các dòng đối soát/thành viên là món. Sửa chỉ với toàn dòng nhãn + phần số; không sửa chữ trong tên món. Giữ riêng nghĩa thành tiền trước VAT và tổng thanh toán.
- Hàng tên riêng, số riêng: `1` đọc thành `I` làm mất món. Khôi phục chỉ khi có bảng SL/đơn giá/thành tiền, còn ký tự nét dọc và đơn giá bằng thành tiền dương. Không đoán khi thiếu token hoặc hai số khác nhau; thêm cảnh báo xác nhận.
- Nhận diện cột đơn vị tính và dòng mã vạch + SL/ĐVT/giá/thành tiền, bỏ qua dòng giá đăng ký khi có dòng giá bán hợp lệ ngay sau. Phép kiểm tra SL × đơn giá vẫn giữ nguyên, không lấy đáp án để lấp số sai.
- Nhận diện bảng `SL Giá CK Thành tiền`; vẫn từ chối tự phân bổ chiết khấu khác 0.

## Kết quả trên 5 ảnh mới

Toàn bộ luồng native Tesseract + Paddle trước/sau: **0/5 ảnh đạt đủ số lượng/thành tiền/tổng/ngày**, chưa có cải thiện số học cuối cùng trên bộ mới. Không dùng số món hiện ra làm bằng chứng đọc đúng.

Replay cùng văn bản Paddle cho ảnh đồ uống cải thiện 8 dòng dư thành 3 dòng đúng số lượng/thành tiền/tổng; tuy nhiên bước chọn kết quả trong app vẫn giữ ứng viên Tesseract có số lượng sai. Vì vậy không báo ca này đạt thực tế. Hai ảnh siêu thị vẫn bị nhận dạng sai chữ số; ảnh nhà sách thiếu chữ số/cột. Không khắc phục bằng cách nhập sẵn đáp án.

Các CSV/TSV trước/sau đã lược bỏ tên/cửa hàng và nội dung cảnh báo nhạy cảm ở `evidence/multiline-expanded-20261104/`. `native-before-ready` mới là mốc có engine đã nạp; chỉ các thư mục có COMPLETE mới được dùng. `replay-*` là kiểm tra parser trên văn bản, không phải chạy lại ảnh qua app.

## Kiểm tra và chạy lại

245 assertions Java hiện có + 22 assertions bố cục mới qua; 6 kiểm tra ghép dòng và 7 kiểm tra cổng số liệu Python qua. Toàn bộ source/tests biên dịch JDK17/JavaFX17 thành công ở môi trường hỗ trợ. Lifecycle test vẫn lỗi `overflow process terminated` trên môi trường này; không bỏ hoặc sửa kiểm tra để báo xanh. Windows CI phải xem riêng ở commit mới.

Môi trường nhận dạng: Tesseract 5.3.4, vie+eng khóa hash như hồ sơ trước; Python 3.12.14, PaddleOCR 3.3.2, PaddlePaddle 3.2.2, PaddleX 3.3.13, các model cục bộ khóa hash. Không thay cấu hình nhận dạng trong bản sửa này. Windows mục tiêu JDK21/JavaFX21, Python theo hướng dẫn repo.

Trung chạy:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\tests\run-multiline-real-windows.ps1
```

Lệnh yêu cầu đúng 5 ảnh/hash nhãn, bật OCR bổ sung và preflight engine, ghi SHA/môi trường/kết quả. Cổng cuối trả lỗi nếu bất kỳ ca nào chưa đạt số liệu; giữ ảnh lỗi và log. Tên/danh mục, lưu/lịch sử/thống kê/mở lại và chạy đúng laptop vẫn cần xác nhận riêng. Không merge/chốt bộ nộp dựa vào việc đã tải được ảnh hoặc unit test qua.

## Hồi quy native 12 ảnh cũ đã hoàn tất

Ảnh `00000131.jpg` tăng từ 3 dòng (thiếu 1 món) lên đủ **4/4 món đúng số lượng/thành tiền, tổng 65500đ và ngày đúng**, tên/cửa hàng còn cần sửa nhẹ. Đây là cải thiện chạy từ ảnh thật qua extractor, không chỉ replay. 11 ảnh còn lại giữ nguyên các chỉ số CSV trước/sau; MINISTOP vẫn 3/3 món. 00006284 vẫn sai ngày/số liệu, không báo đạt toàn bộ bộ cũ. Xem `comparison.csv` để phân biệt đúng số học với `exact_items` (có cả tên/danh mục).

Phần cần cải thiện tiếp là nhận dạng chữ số/cột của ảnh siêu thị, ảnh xa, và cách chọn giữa hai kết quả cân tổng nhưng khác số lượng. Không có cơ sở kết luận mọi hóa đơn nhiều món đã ổn hoặc máy Trung đã nghiệm thu.

Log OCR thô không đẩy lên GitHub: bộ duyệt tự động chặn do chứa thông tin nhận diện/mã giao dịch/Wi-Fi. Báo cáo công bố giữ số lượng/thành tiền/tổng/ngày và trạng thái chấm; tên/cửa hàng thay bằng [REDACTED TEXT], cảnh báo chỉ giữ số lượng. Nhãn gốc và ảnh công khai có nguồn/giấy phép ở bộ fixture. Có thể tự chạy script Windows để tạo lại log cục bộ.
