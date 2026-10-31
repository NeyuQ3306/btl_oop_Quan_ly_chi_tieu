# Demo máy 2 của Trung — 31/10/2026

## Phạm vi và nguồn

Người thao tác: Phan Trọng Trung, trên Windows. Minh chứng là ảnh gốc người chạy gửi trong phiên hướng dẫn và file TXT xuất trực tiếp từ ứng dụng. Không phải ảnh CI hoặc ảnh dựng. Tên ảnh gốc chứa giờ hệ thống tải lên; không dùng chúng để suy thời gian OCR.

App: `1d35c3fb6c8e01fc773db794862cba99b5daacf8`. Ảnh 01 thể hiện checkout detached SHA này và `git status --short` không có đầu ra. Thư mục chạy: `C:\Users\Admin\expense-tracker-ui-review-20261029-175123`. Ảnh 02 cho thấy đường dẫn JDK 21.0.12.8. Chưa có log mới đầy đủ phiên bản JavaFX/Tesseract/Python hoặc xác nhận OCR bổ sung đã bật; không coi cấu hình máy này tương đương CI có OCR bổ sung.

Baseline đã có 3 dòng dữ liệu mẫu / 95.000đ: Ăn uống 65.000đ, Học tập 30.000đ. Không lưu thêm mẫu trong lượt này. Chỉ lưu 3 hóa đơn chính, không lưu ảnh dự phòng.

## Kết quả quan sát

| Ca | OCR trước sửa trên máy 2 | Sau kiểm tra và lưu |
| --- | --- | --- |
| Hako 00003116 | Đúng cửa hàng, ngày 11/10/2022, Bánh tráng trộn, SL1, 15.000đ, Ăn uống | +1 dòng/15.000đ; lịch sử 4 dòng/110.000đ |
| MINISTOP 00002140 | Ngày đúng; cửa hàng và tên món lỗi; thiếu tổng bill; nhận 5 dòng, cộng 136.018đ; có tiền 13.009 thay 13.000 và danh mục Khác | Sửa cửa hàng, tổng, tên/tiền/danh mục, xóa 2 dòng thừa; còn 3 món 4.000+13.000+6.000=23.000đ, đều Ăn uống; lịch sử 7 dòng/133.000đ |
| Co.op 00005659 | Đúng Saigon Co.op, 07/01/2023, SL6, thành tiền cả dòng 26.400đ, Ăn uống; tên món lỗi ký tự | Sửa tên `Nuoc tkhiet DASANI pet 5`; +1 dòng/26.400đ, không nhân thêm 6 |

Tổng tăng **5 dòng / 64.400đ**, tất cả Ăn uống. Cuối lượt **8 dòng / 159.400đ**; Ăn uống **129.400đ**, Học tập **30.000đ**. Lịch sử và thống kê khớp.

Sau hướng dẫn đóng toàn bộ và chạy lại launcher, người dùng gửi ảnh 12 vẫn 8 dòng/159.400đ. Đây là ghi nhận bước khởi động lại do người dùng thực hiện và ảnh sau bước đó; không có video hay log tiến trình JVM liên tục để kiểm chứng độc lập việc đóng/mở.

File `trung-week3-demo-history.txt` đã đọc và kiểm tra đủ 8 dòng, tổng 159400 VND, tiếng Việt và dấu ngoặc kép giữ đúng. Tổng các Amount khớp file và UI.

## Danh mục minh chứng

- [01-source-sha.png](01-source-sha.png): ảnh gốc `image(20261031-130936).png`.
- [02-jdk-path.png](02-jdk-path.png): ảnh gốc `image(20261031-131134).png`.
- [03-baseline-history.png](03-baseline-history.png): ảnh gốc `image(20261031-131234).png`.
- [04-hako-ocr-before-save.png](04-hako-ocr-before-save.png): ảnh gốc `image(20261031-133057).png`.
- [05-hako-history.png](05-hako-history.png): ảnh gốc `image(20261031-133607).png`.
- [06-ministop-ocr-before-correction.png](06-ministop-ocr-before-correction.png): ảnh gốc `image(20261031-134009).png`.
- [07-ministop-partial-correction.png](07-ministop-partial-correction.png): ảnh gốc `image(20261031-134151).png`.
- [08-ministop-history-after-correction.png](08-ministop-history-after-correction.png): ảnh gốc `image(20261031-134237).png`.
- [09-coop-ocr-before-correction.png](09-coop-ocr-before-correction.png): ảnh gốc `image(20261031-134617).png`.
- [10-final-history.png](10-final-history.png): ảnh gốc `image(20261031-134714).png`.
- [11-final-statistics.png](11-final-statistics.png): ảnh gốc `image(20261031-134918).png`.
- [12-history-after-restart.png](12-history-after-restart.png): ảnh gốc `image(20261031-135112).png`.

Ảnh 07 là bước sửa dở: dòng CP heo vẫn Khác. Ảnh 08 sau lưu xác nhận dòng đó đã thành Ăn uống. Không dùng ảnh 07 làm kết quả cuối đã sửa đủ.

## Kết luận và giới hạn

Đạt luồng máy 2 trong phạm vi đã thực hiện: ảnh → bản nháp OCR → chỉnh sửa → lưu → lịch sử → thống kê → mở lại theo thao tác người dùng → xuất TXT. Đây không phải kết luận OCR tự động đạt 3/3 hoàn toàn. Kết quả MINISTOP khác CI; phải giữ minh chứng ban đầu, không thay số đo CI hoặc suy nguyên nhân khi chưa có log môi trường.

Theo yêu cầu trực tiếp của Trung trong phiên 31/10: bàn giao kịch bản và ảnh, **không làm video**. Không có MP4 và không coi video đã hoàn thành. Nếu tiêu chí nhóm bắt buộc video, Quyền cần xác nhận thay đổi hình thức bàn giao.

Chưa ghi nhận lượt chạy mới về hủy OCR/ảnh hỏng/chặn lệch tổng trong demo này; minh chứng các ca tuần 2 giữ nguyên nguồn lịch sử. Chưa ghi nhận thử Slide Show bằng PowerPoint trên máy Trung, demo máy 1, diễn tập nhóm hay phê duyệt cuối của Quyền.
