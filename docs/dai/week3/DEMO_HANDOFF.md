# Bàn giao phần trình bày OCR tuần 3 — Đại

## Kịch bản trình bày 3–4 phút

1. Mở ảnh và bản nháp trên ứng dụng ở SHA tích hợp đã chốt. Giới thiệu đường đi: ReceiptExtractor → ReceiptDraft → sửa/xác nhận → lưu. OCR không trực tiếp ghi CSV.
2. Dùng ảnh 00005659 để giải thích lỗi bố cục: barcode/tên nằm khác dòng số liệu. Bản sửa tạo được dòng DASANI với SL6, thành tiền 26.400đ. Đối chiếu tên với ảnh và sửa thủ công; không trình bày đây là món đã đúng toàn bộ.
3. Dùng ảnh 00002140 để giải thích phân loại CP heo. Quy tắc nhận cụm viết liền/tách; không dùng ID ảnh. Danh mục chỉ là gợi ý và cho phép sửa.
4. Trình bày bảng dưới, rồi chuyển cho Trung thực hiện luồng xác nhận và Quyền giải thích lưu dữ liệu.

Kịch bản này là tài liệu tập demo, chưa phải biên bản đã chạy demo. Ảnh UI/video phải được ghi từ bản ứng dụng cuối.

## Bảng dùng trong báo cáo

| Cấu hình | Mốc | Món khớp đủ trường | Tổng hóa đơn đúng |
| --- | --- | --- | --- |
| Tesseract | Baseline f05d16b | 4/19 | 10/12 |
| Tesseract | d5e7f7c | 4/19 | 10/12 |
| Có OCR bổ sung | Baseline f05d16b | 7/19 | 11/12 |
| Có OCR bổ sung | d5e7f7c | 8/19 | 11/12 |

Nguồn: [nhật ký đo](PROGRESS_20261027.md). Đây là 12 ảnh phát triển. Mẫu số 19 là số món được chấm, mẫu số 12 là số hóa đơn; không gọi 8/19 là tỷ lệ hóa đơn đúng. Kết quả chưa chứng minh khả năng tổng quát trên ảnh mới.

Commit 69e4a955e6ee30b796c4ecff5861a2708b282093 tối ưu đối chiếu tên bằng tái sử dụng hai hàng khoảng cách chỉnh sửa, xử lý sớm tên giống nhau hoặc độ dài không thể đạt ngưỡng. Không đổi ngưỡng 25%. Chưa có benchmark tốc độ hoặc phép đo độ đúng mới cho commit này; không gắn số đo d5e7f7c cho commit mới.

## Câu hỏi bổ sung khi vấn đáp

- **Vì sao loại sớm khi chênh lệch độ dài vượt ngưỡng?** Khoảng cách chỉnh sửa ít nhất bằng chênh lệch độ dài; vì vậy trường hợp đó không thể đạt ngưỡng chấp nhận.
- **Tái sử dụng bộ nhớ có làm tăng độ đúng?** Không. Nó giảm số lần cấp phát mảng; không thay quy tắc nhận dạng hoặc ngưỡng chọn tên.
- **Vì sao tăng từ 7 lên 8 món?** Sửa phân loại CP heo giúp một món khớp đủ trường. Dòng DASANI được phục hồi nhưng tên còn sai nên không được cộng thành một món đúng toàn bộ.
- **Vì sao không tự sửa tổng sai theo tổng món?** Các món có thể thiếu hoặc thừa, chưa kể phí/giảm giá. Phép cộng nhất quán không chứng minh đúng ảnh.
- **Nếu bị hỏi độ đúng trên ảnh chưa gặp?** Chưa có kết quả holdout được xác nhận trong hồ sơ này. Không dùng lại 12 ảnh phát triển để trả lời câu hỏi đó.

## Phần chưa hoàn tất cần giữ rõ

ROADMAP mục 5 và 8 yêu cầu thử ảnh chưa dùng chỉnh thuật toán (ít nhất 5 ảnh). README tuần 3 đang giới hạn không mở rộng bộ ảnh, và bộ 12 ảnh hiện có là tập phát triển. Vì vậy không đánh dấu yêu cầu holdout đã đạt. Cần Quyền chốt phạm vi: dùng tập độc lập có nguồn/đáp án và ghi nhận chưa từng dùng chỉnh parser, hoặc ghi rõ hoãn yêu cầu này trong bản nộp. Không lấy ảnh đã xem lỗi và chỉnh mã rồi gọi là holdout.

Nghiệm thu hai laptop thuộc Quyền và Trung. Đại cung cấp ảnh, đáp án, lỗi còn lại; biên bản phải ghi SHA tích hợp, môi trường, kết quả thực tế. Word/slide cuối và ảnh giao diện chờ ứng dụng chốt theo điều chỉnh ROADMAP ngày 24/10.

Lỗi còn biết: 00001878 sai tổng/dư dòng; 00006284 thiếu ngày/cửa hàng; nhiều tên còn phải sửa. Không tuyên bố OCR hoàn hảo hoặc toàn bộ tuần 3 đã nghiệm thu.
