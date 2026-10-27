# Bàn giao demo OCR 3 ảnh chính + 1 dự phòng

Theo yêu cầu Quyền ngày 27/10: chốt engine hiện tại, không mở rộng OCR hoặc săn điểm trên mọi ảnh. JavaFX/CSV giữ nguyên. Bộ 12 ảnh và báo cáo OCR_LOCAL_20261027.md được giữ làm bằng chứng/giới hạn; chỉ đo lại bộ 12 khi thay nhận dạng hoặc chốt source cuối. Bộ demo dưới đây được chọn có chủ đích để trình bày nhận tốt, sửa dữ liệu và thêm món; không dùng suy rộng độ chính xác.

## Bốn ảnh và đáp án cố định

Đã đọc lại cả bốn ảnh, giữ nguyên đáp án từ bộ 12. Ảnh/đáp án được khóa SHA256 theo tests/fixtures/receiptvqa-12/manifest.json. Quyền/Trung vẫn cần xác nhận nhãn khi nghiệm thu; không ghi đã được hai người duyệt.

| Vai trò / tệp | Cửa hàng | Ngày | Món / số lượng / thành tiền VND | Tổng VND |
| --- | --- | --- | --- | ---: |
| Chính 1: 00003116.jpg | Hako Food & Drink | 2022-10-11 | Bánh tráng trộn / 1 / 15000 | 15000 |
| Chính 2: 00002140.jpg | CÔNG TY TNHH MINISTOP VIỆT NAM | 2023-05-09 | Chuoi Bolaven (trai) / 1 / 4000; Sandwich lua mach 4M / 1 / 13000; XXRedCPheo40gr / 1 / 6000 | 23000 |
| Chính 3: 00005659.jpg | Saigon Co.op | 2023-01-07 | Nuoc tkhiet DASANI pet 5 / 6 / 26400 | 26400 |
| Dự phòng: 00002906.jpg | CÔNG TY TNHH MINISTOP VIỆT NAM | 2022-12-26 | Keo Play Vi dua hau / 1 / 26000 | 26000 |

Tất cả món dùng Food (giao diện tiếng Việt: Ăn uống). Thành tiền là **cả dòng**, không nhân lại số lượng. 6 chai DASANI là 26400, không phải 158400; VAT đã nằm trong giá, không cộng thêm. Tiền khách đưa/thối lại của MINISTOP không phải chi tiêu.

## OCR hiện tại sai gì và thao tác sửa

Đã đo lại 4 ảnh trên Windows ffcb76c, bật OCR bổ sung; xem workflow 40478616546. Kết quả khớp mốc f05d16b. Kết quả có thể khác theo môi trường, luôn đối chiếu ảnh.

| Ảnh | Đã quan sát | Người demo thực hiện |
| --- | --- | --- |
| 00003116 | Cửa hàng/ngày/tổng/món đúng; vẫn có cảnh báo OCR về dòng tổng | Đối chiếu 15000 và món; chỉ bấm Lưu sau kiểm tra |
| 00002140 | Cửa hàng thành `CONG TY TNHH MINISTOP VIST NAM`; món thứ 3 gợi ý Other; 3 tên/số lượng/thành tiền đúng | Sửa cửa hàng theo bảng; đổi dòng 3 sang Food; kiểm tra 4000+13000+6000=23000 |
| 00005659 | Cửa hàng/ngày/tổng đúng, thiếu toàn bộ dòng món; cảnh báo VAT | Thêm món DASANI, SL 6, thành tiền 26400, Food; không cộng VAT lần nữa |
| 00002906 | Cửa hàng thành `CONG TY TNHH MINKSTOP VIIT NAM`; món/ngày/tổng đúng | Sửa cửa hàng; kiểm tra món 26000 rồi lưu |

Nếu chưa cài OCR bổ sung, 00002140 ở Tesseract còn sai tên/tiền, thiếu tổng và dư dòng. Không dùng bảng trên để khẳng định Tesseract-only nhận giống nhau; lấy fields.tsv của máy đang demo làm bằng chứng.

## Chuẩn bị trước buổi demo

Từ gốc repo, PowerShell. Dùng cùng commit đã được Quyền chốt, JDK 21/JavaFX/Tesseract vie+eng như bản chung; thêm Python 3.11 64-bit.

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File tools\setup-ocr-local.ps1
python tests/prepare-demo4.py build/demo4
powershell -NoProfile -ExecutionPolicy Bypass -File tests\run-demo4-windows.ps1
.\run-team.cmd
```

Setup cần mạng, làm trước buổi demo. Giữ sẵn .venv-ocr và runtime/receipt-ocr-models trên mỗi máy. Không sao chép venv giữa hai laptop. Launcher tự bật môi trường đã cài; để TESSERACT_PSM trống. Worker kiểm tra hash model và không tự tải khi đọc hóa đơn.

prepare-demo4 tạo **build/demo4.zip** gồm đúng 4 ảnh, 4 đáp án cạnh ảnh trong photos/, manifest và hướng dẫn/giấy phép. CI cũng đính kèm ZIP này vào artifact để Quyền/Trung tải sẵn, không phải tải ảnh lúc trình bày. Có ảnh bộ 12 sẵn thì chạy `python tests/prepare-demo4.py build/demo4 --source <thu-muc-anh>` để đóng gói offline. Không sửa đáp án/ảnh theo OCR.

Ảnh ReceiptVQA do Thanh-Phong Le và cộng sự công bố, CC BY-NC-SA 4.0; nguồn https://github.com/phong-lt/LiGT_VQA. ZIP giữ ghi công/giấy phép riêng; MIT của code không áp dụng thay giấy phép ảnh.

## Đo trên hai laptop và demo lưu/thống kê

run-demo4-windows.ps1 xác minh hash 4 ảnh/đáp án, biên dịch, ghi SHA/môi trường và results/timings.csv (mili giây từ trước đến sau extract, gồm Tesseract + bổ sung). Mỗi lần tạo thư mục mới build/demo4-measure-*. COMPLETE.txt mới xác nhận đo đủ; chưa có COMPLETE thì bỏ lần đo. Không ghi đè bằng chứng. Lệnh chỉ đo/ghi báo cáo, không tự lưu chi tiêu.

Quyền và Trung mỗi người chạy một lần trên đúng SHA chung. Điền kết quả thực vào bảng sau; CI không thay laptop:

| Máy / SHA / chế độ | 00003116 ms | 00002140 ms | 00005659 ms | 00002906 ms | Bằng chứng |
| --- | --- | --- | --- | --- | --- |
| Quyền — chờ chạy thực tế | chưa đo | chưa đo | chưa đo | chưa đo | environment.txt + timings.csv |
| Trung — chờ chạy thực tế | chưa đo | chưa đo | chưa đo | chưa đo | environment.txt + timings.csv |

Demo trong bản sao thư mục ứng dụng với CSV riêng, không xóa dữ liệu thật. Ghi tổng và số dòng ban đầu. Với từng ảnh: đọc → đối chiếu → sửa như bảng → kiểm tra chưa lưu thì thống kê chưa đổi → bấm Lưu → kiểm tra tăng đúng số dòng/tiền → thử bấm lại không nhân đôi → đóng/mở ứng dụng để kiểm tra dữ liệu còn đúng.

- Chỉ 3 ảnh chính: tăng **5 dòng món, 64400 VND**, toàn bộ Food.
- Nếu lưu cả ảnh dự phòng: tăng **6 dòng món, 90400 VND**, toàn bộ Food.
- Ảnh có ngày 2022/2023: chọn thống kê toàn thời gian hoặc đúng khoảng ngày; không dùng bộ lọc tháng hiện tại để kết luận mất dữ liệu.

## Ổn định và tiêu chí nghiệm thu

Demo4ConfirmedSaveTest đưa bốn trạng thái đã sửa đúng theo đáp án qua adapter lưu thật: kiểm tra từng tên/ngày/cửa hàng/số lượng/thành tiền, tổng sau 3 ảnh là 64400 và sau 4 ảnh là 90400, Food và retry không trùng. Đây là test trạng thái sau sửa, không mô phỏng thao tác sửa tay trên laptop.

Tests bổ sung: tiến trình con thật bị timeout/hủy/đầu ra quá lớn/sai protocol/thoát lỗi trên Windows; thiếu executable giữ draft. UI dùng engine giả lập để kiểm tra thông báo quá thời gian, ảnh hỏng, thiếu Python/model: dữ liệu đang sửa còn nguyên, vẫn sửa/lưu tay được, không tự lưu. Kiểm thử native Tesseract→UI→CSV hiện có kiểm tra sửa dữ liệu, retry và đọc lại JVM. Đây là các lớp kiểm thử riêng, không đánh đồng lỗi giả lập với OCR ảnh thật.

Trên mỗi laptop, nhập sẵn một dòng thủ công rồi thử Hủy OCR, chọn ảnh hỏng, thiếu Python hoặc model trong bản sao demo; kiểm tra dữ liệu cũ còn nguyên, có thông báo, sửa tay/lưu hoạt động. Khôi phục môi trường và thử lại ảnh trước buổi demo. Timeout native được kiểm tra bằng subprocess có thời hạn ngắn trong suite, không cần đợi 90 giây mỗi buổi.

Chưa đánh dấu nghiệm thu hai laptop hoặc đã đo thời gian máy thật khi chưa có log. Quyền và Trung thực hiện nghiệm thu trên hai laptop cùng SHA; Quyền điều phối review/tích hợp/chốt SHA chung. Không bắt buộc OCR cả 4 ảnh đúng 100%; sau sửa phải lưu/thống kê đúng. Giữ PR Draft cho đến quyết định của Quyền.

## Kết quả CI đã xác minh

Source ffcb76c31fb07470565ba551f50c2daa75f75a40: cả hai job Windows 800/2500 ms đạt 516 checks/assertions mỗi job; UI workflow đạt. Lệnh đo laptop đã chạy thành công trên Windows CI. [Bằng chứng và CSV](evidence/demo4-20261027/VERIFICATION.md).

| Ảnh | Thời gian extract trên Windows CI |
| --- | ---: |
| 00003116.jpg | 42,585 giây |
| 00002140.jpg | 26,825 giây |
| 00005659.jpg | 73,927 giây |
| 00002906.jpg | 25,270 giây |

Đây là một lần chạy CI, không phải thời gian laptop hoặc cam kết tốc độ. Ảnh Co.op có thể chờ lâu; chuẩn bị môi trường và chạy thử trước buổi demo. Thời gian sửa tay/UI chưa nằm trong bảng.

[Tải artifact chứa build/demo4.zip](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40478616546/artifacts/12722176131), cần đăng nhập GitHub có quyền repo. Giải nén artifact rồi mở demo4.zip; bên trong có photos/ và hướng dẫn. Artifact hết hạn thì dùng prepare-demo4.py tạo lại cùng 4 ảnh.
