# Bàn giao phần Quyền để chốt tuần 1

**Có bản OCR cập nhật tối 20/10:** xem [bản nghiệm thu hiện tại](quyen/ACCEPTANCE_CURRENT.md). Các số liệu và SHA trong tài liệu này ghi nhận lượt ghép đầu tiên, không thay thế kết quả bản mới.

Cập nhật ngày 20/10/2026. Phạm vi: dữ liệu, hợp đồng giữa module, kiểm tra tích hợp và chuẩn bị bản dùng chung. Chưa đánh dấu nghiệm thu toàn nhóm.

## Phần đã hoàn tất

- Model bất biến và schema CSV từ PR #1, source Java tại 3886a1629f7276fc7ce0cfcef1672df147d174ea.
- Quyền đã chạy 30 test dữ liệu và nhập tay, lưu, đóng/mở lại trên Windows/JDK21.0.11/JavaFX21.0.12 ngày 19/10. Bằng chứng này thuộc commit 3886a16, không tự chuyển thành nghiệm thu bản ghép mới.
- Đã cập nhật tài liệu tiếng Việt từ main vào nhánh dữ liệu và UI, giữ nội dung hợp đồng; các merge commit chỉ đổi tài liệu, không sửa source Java.
- Dựng nhánh tích hợp riêng từ UI ed574c509d8bfcf5ccbc3195b01040eb21b797d3 và OCR 982e619c6f705fb00be348a326a3686b340b01da. Hai bên dùng cùng model của Quyền.
- Thêm QuyenWeek1ContractTest: parser OCR → adapter UI → dịch vụ lưu CSV; số lượng 0.5, món 0 đồng, giữ UUID/cảnh báo, lưu lại không trùng, dữ liệu thiếu bị từ chối và CSV không đổi.
- Có runner tests/run-quyen-week1.cmd để thành viên ghi bằng chứng từ cùng bản source trên Windows.

## Kiểm chứng độc lập bản ghép

Môi trường Linux, Zulu OpenJDK21.0.6, JavaFX21.0.2 Linux, Monocle21.0.2. Source được lấy qua GitHub theo SHA, không clone được bằng Git ở môi trường kiểm thử. Manifest SHA256 kèm theo ghi nhận snapshot source và test dùng cho bàn giao. Không dùng kết quả Linux thay cho Windows.

| Nhóm kiểm tra | Kết quả |
| --- | --- |
| Logic UI | 31 PASS |
| Adapter và dữ liệu dùng chung | 26 PASS |
| Dữ liệu CSV | 30 PASS |
| JavaFX UI headless | 43 PASS |
| Hồi quy JavaFX | 26 PASS |
| Parser OCR và bảo vệ tiến trình | 42 PASS trên Linux |
| Hợp đồng OCR → UI → CSV của Quyền | 16 PASS |
| Kiểu model OCR | PASS |
| Đọc lại bằng JVM mới | 10 dòng, 307530.50 VND |

Tổng 214 assertion, thêm kiểm tra kiểu model và JVM restart. Test OCR bỏ qua 4 ca shell Linux trên Windows, vì vậy số assertion trên Windows khác. Log tại docs/quyen/verification-20261020.txt; manifest tại docs/quyen/source-sha256-20261020.txt. Bộ CMD mới đã rà soát nhưng chưa được chạy trên Windows.

Đây là kiểm tra hợp đồng và UI mẫu; chưa nối Tesseract vào nút chọn ảnh của giao diện. OCR ảnh → sửa → lưu đầu cuối thuộc tuần 2. Không phát sinh thay đổi vào main từ bản tích hợp này.

## Nghiệm thu Windows cùng một phiên bản

Dùng thư mục clone riêng để tránh ảnh hưởng dữ liệu và công việc đang làm. Tất cả thành viên chọn cùng SHA đầy đủ của nhánh feat/quyen-week1-integration trước khi chạy; không chỉ so tên nhánh. Nếu nhánh có commit mới trong lúc thử, tiếp tục dùng SHA đã thống nhất hoặc cả nhóm chạy lại trên SHA mới.

```powershell
git clone --branch feat/quyen-week1-integration https://github.com/NeyuQ3306/expense-tracker-oop.git expense-tracker-week1-acceptance
cd expense-tracker-week1-acceptance
git rev-parse HEAD
```

Đặt JAVA_HOME tới JDK21 và JAVAFX_LIB tới thư mục lib của JavaFX SDK21 Windows theo máy. Cần hai lệnh Test-Path đều True; không copy đường dẫn của người khác.

```powershell
Test-Path "$env:JAVA_HOME\bin\javac.exe"
Test-Path "$env:JAVAFX_LIB\javafx.controls.jar"
.\tests\run-quyen-week1.cmd
```

Không tương tác với cửa sổ test tự động. Runner của Trung lưu log UI/dữ liệu trong build/trung-windows-*; runner của Quyền lưu log hợp đồng trong build/quyen-contract-*. Giữ cả hai thư mục, đặc biệt environment.txt, compile-log.txt, ui-log.txt, contract-log.txt và ảnh kết quả cuối. Các file test dùng thư mục tạm/riêng, không dùng sổ chi tiêu thật.

Sau đó chạy run-team.cmd và xác nhận thủ công nhập tay → lưu → đóng/mở → lịch sử; sửa mẫu ít nhất 3 món/2 danh mục, lệch tổng bị chặn, lưu thật và không cộng trùng. Mỗi người ghi kết quả và đúng SHA, không ký hộ người khác.

## Những việc cần thành viên phối hợp

| Việc | Người thực hiện | Điều kiện xong |
| --- | --- | --- |
| Review hợp đồng PR #1 | Trung hoặc Đại | Review được gửi chính thức, ghi rõ xác nhận API/schema hoặc yêu cầu sửa |
| Review bản tích hợp | Trung và Đại | Xem diff, log và kiểm tra model của module mình |
| Cùng bản trên 3 máy | Quyền, Trung, Đại | Cùng SHA, có kết quả chạy và nhận xét mỗi máy |
| Bộ ảnh OCR tuần 1 | Đại | Xác nhận 10–15 ảnh đã xử lý thông tin riêng và cách truy cập, demo độc lập ít nhất 5 ảnh rõ có output/lỗi |
| Chốt v0.1 | Quyền điều phối | Đủ các điều kiện ROADMAP và review trước khi merge |

ROADMAP tuần 1 không bắt buộc ảnh Việt Nam hay tích hợp OCR vào GUI. Năm ảnh Malaysia đã dùng để demo OCR thật chỉ chứng minh việc nhận dạng thô; không suy ra độ đúng parser tiền VND. Tập ảnh 10–15 và bảo vệ thông tin cá nhân vẫn cần Đại xác nhận. Đánh giá hóa đơn VND thực tế là phần cần hoàn thiện theo mục tiêu bản nộp tuần 2.

## Giới hạn giữ nguyên

CSV chưa khóa nhiều tiến trình; chỉ chạy một app trên một thư mục dữ liệu. Chưa có sửa/xóa hóa đơn đã lưu hoặc dò ảnh trùng. Không coi lưu lặp theo UUID là nhận ra hai ảnh cùng hóa đơn. Không phê duyệt hay tự review PR #1 bằng tài khoản tác giả. Các kết quả thử cũ trên máy Quyền/Trung thuộc SHA riêng, chưa đủ cho điều kiện ba máy cùng bản.
