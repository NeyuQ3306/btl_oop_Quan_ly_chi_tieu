# OCR nhiều món: đọc lại ô số và kiểm tra trước/sau

## Phạm vi và phiên bản

Mã chạy tại `f2d635c9df57df26f6c3e7804174bbd2d3b54158`; commit `99be2c54eea665bb630f1046148a790709fe01e4` chỉ bổ sung CI và tiến độ bộ đo. So với baseline `7cc693aa5c1bd241ba4bcb6b9d2d58d1ba0771ee`. Chưa merge main, chưa xác nhận máy trình chiếu của Trung.

Lỗi đang xử lý: OCR đọc sai các ô tiền (ví dụ dấu và ký tự chen vào số), khung chữ cao/thấp làm lệch ghép dòng, và dòng tổng số lượng bị hiểu là món. Phần chọn kết quả chỉ dựa vào dữ liệu đọc được và cấu trúc/số học; không dùng tên ảnh hoặc nhãn kỳ vọng.

## Thay đổi

- Giữ ứng viên OCR ban đầu; bổ sung ứng viên phát hiện chữ ở độ phân giải cao hơn.
- Chỉ đọc lại ô số sai định dạng từ vùng ảnh gốc. Dùng ảnh xám/nhị phân và hai cách cắt ảnh; mỗi cách phải có ít nhất hai lượt đọc thống nhất, không hòa phiếu. Không gộp phiếu giữa hai cách cắt. Số hợp lệ không bị thay bởi bước đọc lại này.
- Giới hạn 24 ô, ngân sách 18 giây, mỗi tiến trình tối đa 2 giây; thời hạn worker 90 giây. Giữ kết quả dự phòng khi lỗi. Ngân sách có thể hết trên máy chậm hoặc khi nhiều tiến trình OCR cùng chạy.
- Giao thức V2 kiểm tra số dòng, base64 và UTF-8; Java chỉ cân nhắc ứng viên đủ số lượng/thành tiền và cân tổng, so điểm trước khi thêm cảnh báo, giữ ứng viên trước khi hòa điểm. Cân tổng không chứng minh mọi dòng đúng.
- Khôi phục thuật toán ghép dòng dựa trên phần giao nhau theo chiều dọc, trung vị và kiểm tra trùng cột. Bản checkpoint `688f1ea` đã vô tình thay phần này bằng bản cũ; `f2d635c` sửa lại và CI mới kiểm tra hồi quy phần ghép dòng.
- Bộ kiểm tra lưu hỗ trợ nhiều danh mục thay vì mặc định tất cả là Food.

## Kết quả trên 17 ảnh thật

Đạt số liệu nghĩa là đúng số dòng, số lượng và thành tiền của từng dòng theo thứ tự, cùng tổng hóa đơn; không dùng tên món/danh mục để tính tỷ lệ này. Ngày được chấm riêng.

| Bộ ảnh | Trước | Sau |
|---|---:|---:|
| 12 ảnh cũ | 11/12 | 11/12 |
| 5 ảnh nhiều món mới | 0/5 | 1/5 |
| Tổng | 11/17 | 12/17 |

ANAN `00000337` từ 1 dòng sai lên đủ 4 dòng, đúng 8/8 trường số lượng/thành tiền, tổng 148.000đ và ngày. Các chỉ số số liệu/ngày của 12 ảnh cũ giữ nguyên; MINISTOP vẫn đủ 3 món. Đây là một lượt đo toàn bộ trên môi trường hỗ trợ, không phải độ chính xác trên mọi hóa đơn.

Vẫn FAIL: `00000600`, `00001068`, `00002124`, `00004635`, `00006284`. Riêng `00000600` số dòng xuất ra đổi từ 4 sang 3, số trường số liệu đúng từ 0/8 lên 1/8; vẫn thiếu/sai món và tổng. Không gọi ca này là cải thiện hoàn chỉnh hoặc tuyên bố tất cả ảnh đều không đổi. Hai ảnh nhà sách còn sai tiền/thiếu dòng; Phúc Long còn sai số lượng; ca cũ `00006284` vẫn sai số liệu/ngày.

Thời gian đo 17 ảnh: nhỏ nhất 19.8s, trung vị 27.8s, lớn nhất 59.3s/ảnh trên môi trường hỗ trợ. Không dùng số này làm cam kết tốc độ laptop Trung.

## Hóa đơn ANAN 4 món

Ảnh `tests/fixtures/multiline-real/00000337.jpg` là ảnh thật từ ReceiptVQA, nguồn/giấy phép/hash theo manifest đã có. OCR đọc trực tiếp ảnh; nhãn chỉ được bộ đo đọc sau khi trích xuất để chấm.

| Dòng | Số lượng | Thành tiền |
|---|---:|---:|
| 1 | 1 | 32.000đ |
| 2 | 2 | 62.000đ |
| 3 | 1 | 38.000đ |
| 4 | 2 | 16.000đ |
| Tổng | | 148.000đ |

Ba lượt chạy tuần tự trên bản đã khôi phục ghép dòng đều đúng số lượng, số dòng, thành tiền, tổng và ngày. Bộ kiểm tra chỉ sửa tên/cửa hàng/danh mục theo nhãn sau khi xác nhận số liệu OCR đúng; không thêm/xóa món hoặc sửa tiền/số lượng. Lưu đủ 4 món, thử lưu lại cùng ID không nhân đôi, lịch sử và thống kê theo danh mục đúng; tiến trình Java mới đọc lại CSV và xác nhận kết quả. Đây là kiểm tra tự động tầng lưu/projection, không phải ảnh chụp UI hay xác nhận laptop Trung.

Ở lượt tuần tự đầu, 3 tên món và 2 danh mục cần sửa; mọi số lượng/thành tiền/tổng được giữ nguyên từ OCR. Không coi đây là đọc đúng nguyên văn toàn bộ hóa đơn.

Có lượt lỗi ở bản trung gian và một lượt sau khôi phục ghép dòng khi chạy cùng bộ đo khác; vẫn giữ minh chứng lỗi đã lược bỏ thông tin nhận diện. Ba lượt tuần tự qua không đủ để kết luận mọi cấu hình đều ổn định. Chưa xác định riêng tác động của tải máy và ngân sách đọc số; không bỏ các lượt lỗi để báo đạt.

## Môi trường và tái hiện

Linux, Java 17; Tesseract 5.3.4 với eng/vie; Python 3.12.14, PaddleOCR 3.3.2, PaddlePaddle 3.2.2, PaddleX 3.3.13. Model PP-OCRv5 mobile det và latin rec được kiểm tra hash bằng `--check`; không tải model khi suy luận. Không ép TESSERACT_PSM. `RECEIPT_OCR_PYTHON` phải trỏ đúng Python đã cài bộ OCR bổ sung; `TESSDATA_PREFIX` phải chứa eng/vie.

Chạy bộ 5 ảnh: `tests/run-multiline-real-windows.ps1`. Lệnh này giữ cổng đánh giá toàn bộ số liệu, vẫn phải báo FAIL khi còn ảnh sai. Kiểm tra riêng lưu/lặp: `java -cp build DaiMultilineStorageCheck tests/fixtures/multiline-real/00000337.jpg <thu-muc-moi>` sau khi biên dịch các lớp phụ trợ.

CI tại `99be2c54`: Dai OCR reading order and numeric gate, Trung week2 OCR UI Windows, Quyen week3 UI polish đều success.

282 assertions Java đã qua; 21 kiểm tra Python (6 ghép dòng, 8 đọc số, 7 cổng số liệu) qua. Các lớp OCR và lớp kiểm tra lưu dùng trong lượt đo đã biên dịch; kiểm tra UI trên GitHub có phạm vi riêng. Không suy diễn kiểm thử lifecycle Linux trước đó hoặc kiểm thử UI ở SHA cũ là nghiệm thu bản này.

## Minh chứng và việc còn lại

[Đối chiếu số liệu](evidence/numeric-20261104/comparison.csv), [ba lượt lưu/mở lại](evidence/numeric-20261104/repeat-storage/run.log). Các bảng bỏ tên món/cửa hàng; chỉ công bố số liệu, trạng thái và hash. Không đẩy OCR thô, CSV chứa nội dung hóa đơn hoặc thông tin nhận diện.

Cần tiếp tục sửa các ảnh còn sai, nhất là tách cột số lượng/đơn giá và chọn ứng viên có số lượng xung đột. Trung cần chạy đúng SHA/cấu hình trên máy trình chiếu, lưu ảnh trước/sau và kiểm tra UI/lịch sử/thống kê/mở lại; Quyền duyệt bộ nộp. Chưa chốt tuần 3.
