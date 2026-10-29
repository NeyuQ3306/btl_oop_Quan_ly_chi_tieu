# Review kỹ thuật OCR cho PR #8 — 28/10/2026

Bản được đọc: **6edd02a5108f831b4fe8c116363e046b69acde97** trên feat/quyen-week2-integration.
Tài liệu do trợ lý hỗ trợ Đại đối chiếu mã và biên bản; không phải chữ ký nghiệm thu máy thật hoặc GitHub APPROVE thay Đại.
Phạm vi: hợp đồng OCR → editor → lưu, nội dung cảnh báo và giới hạn. Không chạy lại 521 kiểm tra, không xác minh lại toàn bộ 90 tệp/ZIP.

## Kết luận để Quyền quyết định

Hợp đồng OCR và tài liệu giới hạn phù hợp cách vận hành có sửa/xác nhận thủ công trong phạm vi demo 3+1. Tuy nhiên còn các phát hiện bên dưới; không kết luận OCR chính xác hoàn toàn hoặc tất cả phát hiện đã được sửa trong PR #8. Quyền cần ghi nhận chấp nhận các giới hạn hoặc chọn sửa và kiểm tra ảnh hưởng trước khi chốt. PR #13 được review/tích hợp riêng.

## Phát hiện

| Mức | Vị trí | Điều kiện và ảnh hưởng | Hướng xử lý |
| --- | --- | --- | --- |
| Trung bình | LocalReceiptOcr.choose, items.set(i,a) | Khi hai dòng khớp lượng/tiền và tên gần nhau, giữ tên có dấu bằng cách thay cả đối tượng; danh mục của bản được chọn cũng bị thay. Có thể đổi phân bố chi tiêu theo danh mục nếu người dùng không sửa. | Chỉ sao chép tên; sửa đã nằm riêng trong PR #13. Cần đối chiếu danh mục trước lưu ở bản #8. |
| Trung bình | LocalReceiptOcr.choose, tạo ReceiptDraft cuối | Bản bổ sung có điểm cao hơn nhưng thiếu ngày/cửa hàng sẽ thay mất trường Tesseract đã đọc được. Ngày khác nhau cũng chưa có cảnh báo riêng. | Giữ trường còn thiếu với thông báo nguồn và cảnh báo ngày bất đồng; sửa riêng trong #13. Bản #8 yêu cầu kiểm tra/nhập lại các trường. |
| Thấp | TesseractReceiptExtractor.extract + LocalReceiptOcr.run | File tồn tại nhưng OCR chính thất bại vẫn có thể gọi engine bổ sung. Nhiều lỗi bổ sung dùng chung lời khuyên chạy lại cài đặt, dù chưa xác định nguyên nhân. | Không suy ra model hỏng. Dừng fallback khi lỗi đầu vào/tiến trình đã xác định; thay lời khuyên cài lại bằng hướng dẫn trung lập ở phần giao diện tuần 3. |
| Thấp | ReceiptWarningPolicy.current | Chỉ xóa đúng cảnh báo lệch tổng khi đã tính lại khớp. Các cảnh báo nguồn/Hako/VAT có thể còn sau sửa. | Phân biệt “cảnh báo lúc đọc ảnh” và “lỗi dữ liệu hiện tại” trong trình bày tuần 3; không xóa mọi cảnh báo chỉ vì tổng khớp. |

Các phát hiện là kết quả đọc mã; không khẳng định cả hai laptop đã gặp từng tình huống trên.

## Những điểm đã đối chiếu

- ReceiptOcrBindings chuyển ReceiptDraft sang editor; đường đọc OCR không trực tiếp gọi saver.
- ReceiptStorageAdapter giữ ID, ngày, cửa hàng, tổng, tên/lượng/thành tiền/danh mục và warnings khi chuyển đổi.
- ReceiptService.validate yêu cầu cửa hàng/ngày/tên/danh mục, số lượng dương, tiền không âm; cộng lineAmountVnd bằng Math.addExact, kiểm tra giới hạn số và tổng bằng tổng bill. Không nhân lại thành tiền với số lượng.
- LocalReceiptOcr có timeout 90 giây, giới hạn stdout 2 MB; lỗi giữ bản Tesseract với cảnh báo. Kiểm tra tổng món cân bằng chỉ là nhất quán số học.
- Tesseract có giới hạn ảnh 20 MB, timeout và giới hạn output; thiếu dữ liệu trả trường null với cảnh báo.
- UI có TextArea cảnh báo xuống dòng; hủy OCR có thông báo giữ dữ liệu cũ. Biên bản hai máy ghi nhận nhập tay sau ảnh lỗi, không coi việc đọc mã là nghiệm thu UI mới.

## Số liệu và giới hạn dùng khi báo cáo

Theo TWO_MACHINE_REVIEW_20261028.md: mỗi máy PASS 521 checks; OCR demo trước sửa món đủ trường 4/6, ngày/tổng 4/4, cửa hàng 2/4. Đây là kết quả từ hồ sơ của Quyền/Trung, không phải lượt chạy mới của người review.

Quyền chạy c32120e, Trung b3d8af8; biên bản ghi khác SHA và runner PowerShell. Không gán log hai máy cho HEAD mới. Không đưa 8/19 của PR #13 vào bản nghiệm thu #8. Bộ ảnh có chủ đích, chưa có holdout; VAT/phí/giảm giá chưa tự phân bổ; ID chống retry cùng yêu cầu không phải dò ảnh nhập trùng với ID khác.

## Nội dung Đại giải thích khi vấn đáp

1. OCR tạo bản nháp; người dùng đối chiếu ảnh và xác nhận trước lưu.
2. null biểu thị chưa đọc được; không thay bằng 0 hoặc ngày hiện tại.
3. lineAmountVnd là thành tiền cả dòng: SL6, thành tiền 26400 thì lưu 26400.
4. Phân loại theo từ khóa chỉ là gợi ý có thể sửa; không học tự động từ người dùng.
5. Tổng khớp không bảo đảm đúng tên/ngày/món; các lỗi có thể bù nhau.
6. Tesseract và OCR bổ sung chạy cục bộ; chuẩn bị thư viện/model cần tải trước.
7. Nêu đúng bộ ảnh, cấu hình và SHA của số đo; không suy rộng tỷ lệ của demo.

## Nguồn đọc

Các file tại SHA trên: src/TesseractReceiptExtractor.java, src/LocalReceiptOcr.java, src/ReceiptOcrBindings.java, src/ReceiptStorageAdapter.java (đã đọc ở mốc 602a677), src/ReceiptService.java, src/ReceiptWarningPolicy.java; phần cảnh báo/callback trong src/ReceiptConfirmationWindow.java; docs/quyen/week2/TWO_MACHINE_REVIEW_20261028.md.
