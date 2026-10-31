# Đại review OCR đã tích hợp — 30/10/2026

PR #13 đã merge sau PR #15 vào main **1d35c3fb6c8e01fc773db794862cba99b5daacf8**. Review này đối chiếu mã và minh chứng CI đã chạy, không ký GitHub APPROVE hoặc xác nhận laptop thay Quyền/Trung.

## Đối chiếu mã

- ReceiptTextParser: phục hồi dòng barcode/tên nối lượng/đơn giá/thành tiền; chỉ chấp nhận hậu tố nhiễu hẹp và vẫn cảnh báo. Không điền tên DASANI theo đáp án.
- KeywordClassifier: nhận cụm CP heo/SKU viết liền, không dựa ID ảnh. Danh mục vẫn là gợi ý.
- LocalReceiptOcr.choose: khôi phục tên có dấu nhưng giữ quantity/amount/category của bản chọn; giữ ngày/cửa hàng còn thiếu từ primary kèm cảnh báo; ngày bất đồng có cảnh báo.
- TesseractReceiptExtractor.hasTerminalFailure chặn engine bổ sung sau lỗi đầu vào/tiến trình đã nhận diện.
- So tên tái sử dụng hai hàng, giữ ngưỡng25%; không có benchmark để nêu phần trăm tăng tốc.
- Giới hạn: thông báo LocalReceiptOcr.run còn có trường hợp cài lại quá chung; tổng cân bằng không chứng minh đúng tên/ngày/món; VAT/phí/giảm giá chưa tự phân bổ.

## Bằng chứng

Run40888891538: Windows800/2500 success. Log800 có29 kiểm tra chọn/fallback,16 vòng đời tiến trình,26 lưu bộ demo đã sửa thành6dòng/90400VND và các bộ hồi quy. Độ đúng ảnh đọc riêng từ CSV, không suy từ PASS.

Run40888904487 và40888904785 success. LogUI800 có18 viewport/prompt checks. UI checkout b09edb8417716d67de18c122e9272207147f61ef; OCR checkout1a0db46a700cd90cd6c7483b7d5c2911ece6e3c4. Hai commit này và main1d35c3f cùng tree **a5d0eab44c8f9538975e73273c18600a0cb24928**.

| Tập | Món đúng đủ trường | Tổng | Ngày | Cửa hàng | Trường sửa | Thêm/xóa |
| --- | --- | --- | --- | --- | --- | --- |
| 12 ảnh phát triển | 8/19 | 11/12 | 11/12 | 3/12 | 30 | 0/1 |
| Demo3+1 | 5/6 | 4/4 | 4/4 | 2/4 | 3 | 0/0 |

Demo còn sửa cửa hàng MINISTOP00002140/00002906 và tên DASANI00005659. DASANI đã có SL6/26400/Food; Hako không cần sửa trường nhưng cảnh báo nguồn có thể còn. Bộ12 vẫn có00001878 sai tổng/dư dòng,00006284 thiếu ngày/cửa hàng. Chưa có holdout mới.

Nguồn và dữ liệu trích nguyên byte: [evidence](evidence/final-20261030/README.md). Đây là đọc lại minh chứng có sẵn, không phải lượt chạy mới của Đại. Báo cáo đã cập nhật đúng bản tích hợp; Quyền/Trung xác nhận demo laptop bản cuối, Trung đồng bộ slide/video và Quyền duyệt bộ nộp.
