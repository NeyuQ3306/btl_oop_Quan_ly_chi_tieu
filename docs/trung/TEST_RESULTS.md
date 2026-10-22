# Kết quả kiểm thử tuần 1 — cập nhật 18/10/2026

Lần chạy lại 13/10/2026: Linux, OpenJDK 21.0.2, JavaFX 21.0.2; giao diện qua Monocle headless, software rendering. Dữ liệu hoàn toàn giả trong thư mục tạm. Không chạy với dữ liệu ngân hàng thật.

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

## Minh chứng chạy lại ngày 13/10/2026

Source, test và categories.txt được đối chiếu Git blob SHA, trùng từng byte với nhánh GitHub tại commit `5b77c225db3f03ea6f2e7cd11b93fe415dd8a6ba`.
Biên dịch và cả 128 assertion đạt; JVM thứ hai xác nhận 10 dòng / 307530.50 VND.
[Log lần chạy](verification-20261013.txt). Script tái hiện: `tests/run-trung-headless.sh`.

```bash
export JAVA_HOME=/path/to/jdk-21
export JAVAFX_LIB=/path/to/javafx-21-linux/lib
export MONOCLE_JAR=/path/to/openjfx-monocle-21.jar
bash tests/run-trung-headless.sh
```

Runner lưu log và ảnh vào thư mục build/trung-headless-* riêng, timeout UI 90 giây; cần bash, tee, mktemp và timeout.
Ảnh lần 08/10 được lưu trong screenshots/. Năm ảnh trùng byte (01, 02, 05, 06, 07) đã được gộp về screenshots/20261018/; các ảnh 03, 04, 08, 09 khác nội dung vẫn giữ trong screenshots/. Lần 13/10 cũng sinh lại 9 ảnh trong thư mục chạy cục bộ. Việc gộp bản trùng không đổi ngày hay nguồn của minh chứng.
Ảnh báo cáo 09 chụp trước ca món tặng: 9 dòng. Sau ca món tặng 0 VND là 10 dòng, cùng tổng tiền.
Có cảnh báo biên dịch deprecated API, không phải lỗi test. Một số nhãn bộ lọc bị rút gọn ở kích thước ảnh headless; bố cục/DPI Windows cần kiểm tra thực tế.
Đầu ngày 13/10 lần chạy bị chặn bởi JDK cục bộ lỗi; kết quả trên được tạo sau khi dùng bản JDK21.0.2 sạch.

Windows chưa chạy: dùng [phiếu nghiệm thu](WINDOWS_ACCEPTANCE.md). OCR thật chưa có module: xem [bàn giao OCR](OCR_HANDOFF.md).

## Kiểm tra sau sửa ngày 18/10/2026
PASS 154 assertion = 128 bộ cũ + 26 hồi quy danh mục/cảnh báo; JVM mới PASS 10 dòng / 307530.50 VND.
Bộ cũ cũng được chạy trước khi sửa và đạt 128; điều đó không bao phủ các lỗi cảnh báo/danh mục mới tìm thấy.
Log: [verification-20261018.txt](verification-20261018.txt); chi tiết và phạm vi nghiệm thu: [ACCEPTANCE_WEEK1.md](ACCEPTANCE_WEEK1.md).
Ảnh 18/10 trong screenshots/20261018/. Windows/native FileChooser vẫn chưa chạy; OCR nhánh Đại mới mock và lệch model, xem OCR_HANDOFF.md.

## Sự cố Windows và bản sửa ngày 19/10/2026
Trung chạy commit 086fce2 trên Windows, JDK21.0.12 + JavaFX SDK21.0.12 x64. Đã xác nhận 87 assertion logic/adapter/dữ liệu PASS bằng ảnh PowerShell. Test UI dừng ở hộp thoại "Đã lưu", chưa có PASS cuối; không ghi nhận toàn bộ kiểm thử Windows đạt.
Thread dump ngày 19/10 18:09:46 cho thấy JavaFX Application Thread nằm trong AlertError.showInfo -> Dialog.showAndWait từ callback thành công của AddEntryWindow. Không thấy worker ghi CSV còn hoạt động trong snapshot này. Dump xác định vị trí chờ, không tự chứng minh deadlock JVM hay nguyên nhân duy nhất của cửa sổ trắng.
Bản sửa: thông báo lưu có owner, dùng show() thay cho showAndWait() trong callback; gộp cảnh báo mục tiêu vào thông báo đã lưu, không đổi thành lỗi lưu khi đọc mục tiêu thất bại. Test dùng timer độc lập với animation pulse, chờ hộp thoại có giới hạn và watchdog 60 giây. Giữ nguyên các assertion cũ, thêm 2 assertion owner/đóng form.
Sau sửa: Linux OpenJDK21.0.2 + JavaFX21.0.2/Monocle: 31 + 26 + 30 + 43 + 26 = **156 assertion PASS**; JVM mới đọc 10 dòng, tổng 307530.50 VND. Log: verification-20261019.txt.
Cần chạy lại bản sửa trên Windows; không chuyển kết quả Linux thành PASS Windows. tests/run-trung-windows-ui.cmd biên dịch/chạy trong dữ liệu riêng và lưu ui-log.txt; CMD runner mới đã rà soát nhưng chưa thực thi trong môi trường Windows của trợ lý.

## Windows máy Trung — đã chạy thành công ngày 19/10/2026

Bổ sung lúc 18:25 giờ Việt Nam, thay thế trạng thái “cần chạy lại bản sửa” ở phần lịch sử phía trên.
Commit thực tế được pull và kiểm thử: `19daf1fd7e2670d9b82e4a8198b582789ac220a0`.
Windows, Eclipse Adoptium JDK 21.0.12 và JavaFX SDK 21.0.12 Windows x64.
Trung chạy `tests/run-trung-windows-ui.cmd` trực tiếp trên máy của mình; ảnh PowerShell xác nhận:
- Biên dịch thành công (còn cảnh báo deprecated API).
- PASS 43 week-1 JavaFX UI checks.
- PASS restart: 10 rows, 307530.50 VND, read in a new JVM.
- PASS 26 week-1 regression checks.
- Runner kết thúc và trả về dấu nhắc PowerShell.

87 assertion logic/adapter/dữ liệu đã PASS trong lần chạy trước trên commit 086fce2. Tổng bằng chứng trên máy Trung là 156 assertion qua hai lần chạy và kiểm tra mở lại JVM; không khẳng định cả 156 được chạy cùng một lần hoặc cùng commit.
Ảnh gốc và bản chép các dòng kết quả: [minh chứng Windows](evidence/windows-20261019/README.md).
Các file log gốc trong build trên máy Trung chưa được tải lên; bản chép từ ảnh được ghi rõ nguồn, không giả làm log thô.
Chưa thay thế review độc lập, chạy cùng phiên bản trên 3 máy, kiểm tra native FileChooser/DPI hoặc OCR thật.

## Cập nhật công cụ nghiệm thu 20/10/2026
Runner tests/run-trung-windows-ui.cmd đã gộp đủ 156 assertion và JVM restart, ghi commit/working tree/môi trường và log biên dịch; classes riêng mỗi lần. Chỉ rà soát tĩnh runner mới, chưa có kết quả Windows mới. Minh chứng 19/10 được giữ nguyên. Trạng thái hiện tại và các mục cần xác nhận: [WINDOWS_ACCEPTANCE.md](WINDOWS_ACCEPTANCE.md), [WEEK1_REMAINING.md](WEEK1_REMAINING.md). Không đổi source Java trong lần này.

## Xác nhận chạy đủ bộ trên máy Trung ngày 20/10
Commit 6238412cb7a6ff4eda788d4b97b7f5ea84ab2f09: PASS 31 logic + 26 adapter + 30 dữ liệu + 43 UI + 26 hồi quy = 156 assertion trong một lần; JVM mới đọc 10 dòng / 307530.50 VND. Runner trả lại PowerShell. [Ảnh gốc và phạm vi](evidence/windows-20261020/README.md). Cập nhật này thay thế trạng thái chờ chạy runner mới phía trên. Hai máy khác/review độc lập và OCR thật vẫn chờ.
