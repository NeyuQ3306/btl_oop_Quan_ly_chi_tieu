# Kiểm tra và nghiệm thu kỹ thuật tuần 1 — Phan Trọng Trung
Ngày 18/10/2026. Nền nhánh `feat/trung-week1-ui`: `68f49ba7925dd6a32e9cb24fbb58bfb0436ab8d9`.

## Kết luận
Đạt các ca kiểm thử tự động được liệt kê bên dưới trên Linux/JDK21/JavaFX21 headless sau sửa.
Chưa đủ điều kiện tuyên bố nghiệm thu v0.1 toàn nhóm: còn chạy cùng phiên bản trên 3 máy, review độc lập, chốt hợp đồng và demo OCR riêng của Đại.
Đối chiếu docs/ROADMAP.md: Trung tuần 1 làm UI hóa đơn mẫu; nối OCR thật là việc tuần 2, không phải điều kiện để viết UI mẫu.

## Lỗi/điểm sai đã sửa
| Phát hiện | Sửa và kiểm tra |
|---|---|
| MyAlertsWindow dùng $, trong khi dữ liệu là VND | Nhãn/tổng/ngưỡng dùng VND |
| Nhãn Monthly nhưng tổng cộng mọi tháng | Ghi rõ ngưỡng cảnh báo toàn bộ lịch sử; sửa nhãn nhập và hộp thoại; không tự thêm ngân sách tháng tuần 3 |
| Màu đỏ không xuất hiện vì so progress > 1 sau khi chặn tối đa 1 | So tổng tiền với ngưỡng trước; thanh tiến độ vẫn giới hạn 0–1 |
| Cộng double có thể báo vượt sai với 0.1 + 0.2 và ngưỡng 0.3 | Dùng tổng BigDecimal chung ở các cửa sổ UI và so ngưỡng bằng BigDecimal.valueOf |
| Danh mục xóa bằng phần văn bản bôi đen, có thể chọn nhầm chuỗi con | ListView chọn toàn bộ tên; ghi bằng AtomicFiles hiện có; báo lỗi và giữ giao dịch cũ |
| Nhãn/ô bộ lọc bị rút gọn | Tăng chiều rộng điều khiển; FlowPane xuống dòng theo cửa sổ |
| Tài liệu ghi chưa có nhánh OCR | Đã có feat/dai-ocr, nhưng mới MockReceiptExtractor và model chưa tương thích |

## Minh chứng
- Bộ cũ: 31 logic + 26 adapter + 30 dữ liệu + 41 UI = 128 assertion.
- Bộ hồi quy mới TrungWeek1RegressionTest: 26 assertion, gồm danh mục, I/O lỗi, đọc lại danh mục, VND, toàn bộ lịch sử, ngưỡng tắt/bằng/vượt, số thập phân.
- Tổng 154 assertion, cộng kiểm tra đọc lại bằng JVM mới: 10 dòng, 307530.50 VND.
- Log: verification-20261018.txt. Danh sách SHA256 các file đã chạy: source-sha256-20261018.txt.
- Ảnh mới: screenshots/20261018/; ảnh số 09 chụp trước món tặng 0 VND, nên có 9 dòng; JVM cuối có 10 dòng và cùng tổng.
- Chạy: tests/run-trung-headless.sh. Windows: tests/run-trung-tests.ps1 và tests/run-trung-week1-ui.ps1; script Windows đã cập nhật nhưng chưa thực thi trên Windows.

## Đối chiếu tiêu chí tuần 1
| Tiêu chí | Tình trạng và phạm vi |
|---|---|
| UI sửa ngày/cửa hàng/tối thiểu 3 món/2 danh mục từ mẫu | PASS tự động Linux |
| Nhập tay Unicode/phẩy/nháy/xuống dòng, tổng/lịch sử | PASS tự động Linux |
| Lưu và đọc lại sau khi tiến trình thoát, không cộng trùng | PASS JVM mới; chưa thay cho thao tác Windows bằng menu |
| Sơ đồ lớp, báo cáo, test, ảnh, PR | Có; PR #2 vẫn Draft |
| Windows/JDK21 trên 3 máy, không sửa đường dẫn trong source | CHƯA CÓ MINH CHỨNG |
| Review bởi thành viên khác; PR dữ liệu #1 trước UI #2 | CHƯA XONG |
| OCR độc lập của Đại | Nhánh hiện chỉ có mock, chưa có minh chứng engine thật |
| Xuất TXT/native FileChooser, DPI Windows | Chưa kiểm chứng ở môi trường này |

Không đánh dấu thay review của Quyền/Đại. Dùng WINDOWS_ACCEPTANCE.md để ghi kết quả thực tế trước khi nhóm chốt v0.1.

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
