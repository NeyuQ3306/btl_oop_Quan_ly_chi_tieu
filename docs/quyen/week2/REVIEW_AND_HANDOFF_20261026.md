# Review và bàn giao tuần 2 — 26/10/2026

## Hồ sơ máy 1
Đã kiểm tra ZIP machine1-acceptance-20261026-135552.zip: CRC hợp lệ, 18 ảnh, biên bản, log 4 runner, batch có COMPLETE. SHA chạy: 34f0088261446b8eb64501ace62e4bf2741f9584. Windows 11 Home build 22631, JDK 21.0.11, JavaFX 21.0.12, Tesseract 5.5.3.20260724 eng/vie; Scale 150%, 2560×1600.

387 kiểm tra PASS. CSV trước/sau được đọc bằng parser CSV (có trường nhiều dòng): giữ nguyên các dòng ban đầu, thêm đúng ba dòng trong hai hóa đơn thử. Form lưu/khóa lưu, tổng theo danh mục và lưu bền sau restart khớp các ca đã thử. Lần restart ca mẫu cuối chỉ có xác nhận của Quyền trong chat, chưa có ảnh riêng. Không nâng kết quả đó thành minh chứng ảnh.

Batch trên laptop: cửa hàng 3/12, ngày 8/12, tổng 4/12, món đủ trường 0/19. Chỉ ảnh 00003116 đã đối chiếu trong phiên; chưa duyệt đủ nhãn độc lập. Ghi nhận metadata bị nhận thành món, cảnh báo tổng/status cũ, thông báo ảnh hỏng dài và lỗi CRLF đáp án. Đã khôi phục đáp án nguyên byte HEAD để chạy bộ đo; git cuối buổi vẫn báo M, không ghi clean.

Cập nhật sau khi Quyền cho phép công bố trong repo nội bộ nhóm: đã bổ sung 62 tệp log kiểm thử/CSV/ảnh tại evidence/machine1-20261026/, giữ nguyên dữ liệu thử từ ZIP. Không đưa transcript PowerShell đầy đủ do bộ xét duyệt tự động từ chối; bản đó vẫn trong ZIP gốc. Không đưa file .class. Xem README bộ minh chứng và REMAINING_WORK_20261026.md.

## Trung / máy 2
Đã review a01402466fa63333eecdd83b91f8cdfbc6ad5113: thêm 8 ảnh và mục lục, không đổi code. Sao chép nguyên các hồ sơ đã tồn tại trên nhánh Trung vào nhánh tích hợp, giữ provenance. Xem docs/trung/week2/ACCEPTANCE_20261025.md. Đã có log 387 kiểm tra trên cùng 34f0088; còn Display Scale/độ phân giải, xác nhận restart, batch laptop đủ 12 ảnh. Không dùng ảnh cũ nghiệm thu code mới.

## PR #9
Reviewed dc0bab593c629b3ad2a8c899872d8533afac1bdf; APPROVE trong phạm vi tích hợp, không nghiệm thu toàn bộ. CI runs 40260479307 và 40260483455 đều PASS hai cấu hình 800/2500ms. Đã tải/đọc artifact Windows 800, SHA256 ZIP khớp 380645237430be7ae2ad4d001efeb0a14a880f63a18257489a475bab3a6795a8.

Windows sau sửa: cửa hàng 2/12; ngày 10/12; tổng 10/12; món đủ trường 4/19. Linux tác giả báo: 2/12, 11/12, 12/12, 7/19 tương ứng. Không tráo số hai môi trường. 00003116 đã đúng món trong artifact Windows. Bộ này đã dùng phát triển, không phải holdout. Chưa xác nhận OCR ảnh mới đạt.

Merge vào nhánh tích hợp: e38c8f2f6e2fef785ddc9b11c34f38404448b2f0; tree trùng head PR #9 đã chạy CI. CI mới trên merge commit cần PASS trước khi chốt bản chạy laptop. Không thay đổi source bằng commit hồ sơ này.

## Chạy lại / còn lại
Theo TWO_MACHINE_ACCEPTANCE.md: hai máy chạy cùng SHA ứng viên sau CI, runner; OCR/hủy nhiều lượt; sửa tổng/cảnh báo/status; lưu/retry/SL thập phân, lịch sử/thống kê và restart có ảnh; batch 12 ảnh. Duyệt độc lập đáp án và bổ sung ảnh chưa dùng phát triển. Cảnh báo lệch tổng OCR được lọc theo giá trị hiện tại nhưng status lỗi từ lần bấm lưu trước chưa được mã PR #9 cập nhật khi sửa; phải thử và ghi riêng. Thông báo ảnh hỏng vẫn cần cải thiện cách trình bày.

Giữ PR #8 Draft, không merge main/chốt tuần 2. Hoãn Word/slide cuối đến khi app hoàn thiện.
