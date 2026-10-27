# Hồ sơ lỗi và kết quả tuần 3

Nguồn baseline: [đánh giá 12 ảnh](../week2/OCR_LOCAL_20261027.md), [demo4 handoff](../week2/DEMO4_HANDOFF_20261027.md), [CSV demo4 cũ](../week2/evidence/demo4-20261027/windows-accuracy.csv). Kết quả bản sửa mới ở [nhật ký W3](PROGRESS_20261027.md). Không trộn số của các SHA, môi trường hay tập ảnh khác nhau.

## Lỗi được chọn

| Ảnh / lỗi | Bằng chứng trước | Thay đổi | Giới hạn sau |
| --- | --- | --- | --- |
| 00005659 / rơi dòng DASANI | Tổng 26.400đ đúng nhưng không tạo được dòng DASANI SL6 từ bố cục tên sản phẩm barcode ở dòng trước và số lượng/đơn giá/thành tiền ở dòng kế tiếp có tiền tố VAT, hậu tố nhiễu `| j=`. | Chỉ trong nhánh tiếp nối barcode, nhận ba cột số và cho phép hậu tố nhiễu rất hẹp gồm dấu phân cách với 1–2 chữ; bỏ nhiễu nhưng phát cảnh báo. | Đã tạo dòng: SL6, thành tiền 26.400đ và tổng 26.400đ đúng. Tên OCR vẫn sai nhẹ và cần sửa tay; cảnh báo so lệch tổng giữa các lượt OCR vẫn hiện. |
| 00002140 / phân loại | Món thứ 3 là Other; trường tên/số lượng/thành tiền cần hiệu chỉnh theo scorer. | Không đổi luật phân loại trong bản sửa này. | Chưa xử lý; không gán Food chỉ để khớp đáp án đơn lẻ. |
| 00002140, 00002906 / cửa hàng | OCR có sai chữ trong MINISTOP ở các kết quả cũ. | Không dùng danh sách đoán thương hiệu hoặc ánh xạ theo ảnh. | Chưa sửa tự động; đối chiếu ảnh và sửa tay an toàn hơn. |
| 00003116 / cảnh báo | Các trường chấm điểm đúng nhưng có cảnh báo các lượt OCR đọc tổng khác nhau. | Không xóa cảnh báo. | Còn cần đối chiếu ảnh trước khi lưu. |
| 00001878 / sai tổng, dư dòng | Lỗi thuộc lịch sử bộ12, không có trong demo4. | Không đổi bộ demo. | Cần giữ trong phép đo lại bộ12 để phát hiện hồi quy. |

## So sánh demo4, cùng lượt Windows

Run 40517891782 trên Windows; dữ liệu sau sửa có trong artifact của job 800ms. Accuracy rows có bốn ảnh, sáu món kỳ vọng:

| Ảnh | Món kỳ vọng / nhận ra / khớp hoàn toàn | Trường cần hiệu chỉnh | Cửa hàng / ngày / tổng |
| --- | --- | --- | --- |
| 00002140 | 3 / 3 / 2 | 2 | Sai / đúng / đúng |
| 00002906 | 1 / 1 / 1 | 1 | Sai / đúng / đúng |
| 00003116 | 1 / 1 / 1 | 0 | Đúng / đúng / đúng |
| 00005659 | 1 / 1 / 0 | 1 | Đúng / đúng / đúng |

Tổng: 4/6 món khớp toàn bộ trường, tổng hóa đơn đúng 4/4; không có dòng thêm/xóa trong phép đo sau sửa. Tên món DASANI được tính là cần hiệu chỉnh. Trước sửa, riêng 00005659 là 0/1 dòng, có một dòng phải thêm; sau sửa là 1/1 dòng, không cần thêm dòng. Vì tên vẫn sai, đây là giảm một thao tác thêm dòng cho ảnh đó, không phải tăng độ khớp tên hay cải thiện tổng thể demo4. Các ảnh demo được tuyển chọn có chủ đích, không thay thế kết quả 12 ảnh.

## Baseline 12 ảnh và việc cần đo tiếp

| Môi trường / source cũ | Tập | Món đủ trường | Tổng đúng | Giới hạn |
| --- | --- | --- | --- | --- |
| Windows, `f05d16b`, Tesseract | 12 ảnh / 19 món | 4/19 | 10/12 | Tập phát triển |
| Windows, `f05d16b`, OCR bổ sung | 12 ảnh / 19 món | 7/19 | 11/12 | Cùng đáp án/scorer; không phải holdout |
| Windows, `ffcb76c`, OCR bổ sung | 4 ảnh / 6 món | 4/6 | 4/4 | Demo chọn lọc |
| Tuần3, `0285ba6`, OCR bổ sung | Đo lại 4 ảnh demo | 4/6 | 4/4 | Một dòng thiếu được phục hồi; tên còn sai |
| Tuần3, `0285ba6`, cả bộ12 | Chưa chạy | Chưa có | Chưa có | Không tuyên bố tăng độ chính xác |

Bốn trên sáu món demo khớp toàn bộ trường: Hako 1, MINISTOP chính 2, món dự phòng 1; Co.op có một món cần sửa tên. Thành tiền đúng không chứng minh tên hoặc danh mục đúng. Việc đo lại 12 ảnh cần chạy trên Windows với cùng đáp án/scorer, ghi SHA trước/sau, JDK/Tesseract/Python/model, hash ảnh/đáp án, `accuracy.csv`, `fields.tsv`, `warnings.tsv`, `timings.csv` và `COMPLETE`. Báo riêng món, tổng, ngày, cửa hàng, trường hiệu chỉnh, dòng thêm/xóa, và thời gian. Không đổi đáp án theo OCR, không gọi số trường hiệu chỉnh là số click.
