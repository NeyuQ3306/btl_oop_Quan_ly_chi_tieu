# Kết quả kiểm thử tuần 1 — 08/10/2026

Môi trường đã chạy: Linux, OpenJDK 21, JavaFX 21.0.2; giao diện qua Monocle headless, software rendering. Dữ liệu hoàn toàn giả trong thư mục tạm. Không chạy với dữ liệu ngân hàng thật.

| Bộ kiểm thử | Kết quả | Phạm vi |
|---|---:|---|
| TrungUiLogicTest | PASS 31 | Tổng, lọc, kiểm tra UI, lifecycle lưu |
| TrungWeek1IntegrationTest | PASS 26 | Adapter giữ ID/null, shared sample, lưu thật, idempotency, Unicode/phẩy/nháy/newline, tiền 0, CSV lỗi |
| DataLayerTest (Quyền, nguyên bản) | PASS 30 | Contract và lưu dữ liệu |
| TrungWeek1UiTest | PASS 41 | Thao tác JavaFX, sửa trực tiếp ô, thêm/xóa, lỗi/retry giả, nhập tay thật, lưu hóa đơn thật, lịch sử/thống kê, món tặng |
| TrungWeek1ReopenCheck | PASS | Sau UI thoát, JVM mới đọc 10 dòng và tổng 307530.50 VND |
| Biên dịch src/*.java | PASS | JDK21 với JavaFX, không biên dịch legacy |

Số 128 là số assertion của bốn bộ test, không phải 128 người dùng hay 128 màn hình. Test lỗi lưu/retry sử dụng callback giả; ca lưu thật sử dụng ReceiptService và file CSV. Nhập tay giữ ghi chú có khoảng trắng, tiếng Việt, dấu phẩy, nháy và xuống dòng; bảo toàn danh mục có dấu phẩy. Báo cáo phân bổ hóa đơn đúng 80.000/120.000, không cộng tổng hóa đơn thêm lần nữa.

## Ảnh bằng chứng

- 01: UI mẫu riêng 95.000 VND.
- 02: lưu GIẢ phục vụ kiểm thử lỗi/retry; không phải bằng chứng lưu đĩa.
- 03–04: lọc tháng 10 trên fixture cũ.
- 05: nhập tay Unicode/phẩy/nháy/newline trước lưu.
- 06–07: mẫu chung 200.000 đã sửa, trước và sau lưu THẬT.
- 08–09: lịch sử và báo cáo sau hai lần ghi thật.

Tổng sau thoát: fixture 95.030 + khoản tay 12.500,50 + hóa đơn 200.000 + món tặng 0 = 307.530,50 VND. Không đưa spendings.csv của lần chạy vào gói bàn giao.

## Tái hiện trên Windows

Từ gốc repo, đặt JAVA_HOME/JAVAFX_LIB rồi chạy `tests/run-trung-tests.ps1`, `tests/run-trung-week1-ui.ps1`. Script UI tạo thư mục dữ liệu mới mỗi lần. Không tác động chuột/phím trong lúc kiểm tra tự động. Script chưa được thực thi trên Windows ở môi trường này; ảnh đính kèm là Linux.

Cần Trung ghi kết quả thực tế cho: run-team.cmd trên Windows; đóng/mở app bằng menu; danh mục/mục tiêu tiết kiệm; xuất TXT; màn hình với DPI máy thật. Chưa kiểm thử OCR thật, FileChooser native, ghi đồng thời nhiều app. Một thành viên khác cần review code và hợp đồng trước merge.
