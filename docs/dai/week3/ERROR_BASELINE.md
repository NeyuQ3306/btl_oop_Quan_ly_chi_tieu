# Hồ sơ lỗi và kết quả tuần 3

Nguồn baseline: [đánh giá 12 ảnh](../week2/OCR_LOCAL_20261027.md), [demo4 handoff](../week2/DEMO4_HANDOFF_20261027.md), [CSV demo4 cũ](../week2/evidence/demo4-20261027/windows-accuracy.csv). Kết quả mới: [nhật ký W3](PROGRESS_20261027.md), [run CI và artifact](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40522490143). Không trộn số giữa các SHA, cấu hình hoặc tập ảnh khác nhau.

## Lỗi được chọn

| Ảnh / lỗi | Bằng chứng trước | Thay đổi | Giới hạn sau |
| --- | --- | --- | --- |
| 00005659 / rơi dòng DASANI | Tổng 26.400đ đúng nhưng không tạo được dòng DASANI SL6 từ bố cục tên barcode ở dòng trước và số liệu ở dòng kế tiếp có tiền tố VAT, hậu tố nhiễu `| j=`. | Chỉ trong nhánh tiếp nối barcode, nhận ba cột số và cho phép hậu tố nhiễu rất hẹp gồm dấu phân cách với 1–2 chữ; bỏ nhiễu nhưng phát cảnh báo. | Đã tạo dòng: SL6, thành tiền/tổng 26.400đ đúng. Tên OCR vẫn sai nhẹ và cần sửa tay; cảnh báo so lệch tổng giữa các lượt OCR còn hiện. |
| 00002140 / phân loại `XXRedCPheo40gr` | Tên, SL và thành tiền đã đọc được; từ trước gợi ý danh mục là Other trong khi đáp án Food. | Nhận cụm sản phẩm CP heo viết liền như SKU hoặc viết tách. Không ánh xạ theo tên ảnh, không phân loại chỉ theo substring rộng `heo`. | Với OCR bổ sung, cả 3/3 món trên ảnh khớp đủ trường; ảnh vẫn có tên cửa hàng cần sửa. |
| 00002140, 00002906 / cửa hàng | OCR sai chữ trong MINISTOP. | Không đoán/ép thương hiệu bằng ảnh hoặc đáp án. | Chưa sửa tự động; cần hiệu chỉnh theo ảnh. |
| 00003116 / cảnh báo | Có lượt OCR không đọc được một tổng duy nhất dù các trường món đúng. | Không xóa cảnh báo để làm đẹp demo. | Đối chiếu ảnh trước khi lưu. |
| 00001878 / sai tổng, dư dòng | Lỗi lịch sử bộ12. | Không sửa bằng quy tắc nhận diện riêng ảnh. | Sau cập nhật vẫn sai tổng, có 2 dòng cho 1 món kỳ vọng; còn một dòng phải xóa. |
| 00006284 / thiếu metadata | OCR không lấy được ngày/cửa hàng đáng tin cậy. | Giữ giá trị thiếu, không suy đoán. | Ngày và cửa hàng cần nhập/đối chiếu tay. |

## So sánh demo4, cùng lượt Windows

Run 40517891782, SHA `0285ba6`, ghi nhận parser trước/sau classifier. Accuracy có bốn ảnh và sáu món kỳ vọng:

| Ảnh | Món kỳ vọng / nhận ra / khớp toàn bộ | Trường cần hiệu chỉnh | Cửa hàng / ngày / tổng |
| --- | --- | --- | --- |
| 00002140 | 3 / 3 / 2 | 2 | Sai / đúng / đúng |
| 00002906 | 1 / 1 / 1 | 1 | Sai / đúng / đúng |
| 00003116 | 1 / 1 / 1 | 0 | Đúng / đúng / đúng |
| 00005659 | 1 / 1 / 0 | 1 | Đúng / đúng / đúng |

Tổng demo4 lúc đó: 4/6 món khớp toàn bộ trường, tổng đúng 4/4, không có dòng thêm/xóa. Riêng 00005659 trước parser fix là 0/1 dòng món, phải thêm một dòng; sau là 1/1 dòng, không cần thêm dòng. Tên sản phẩm vẫn cần sửa, nên không kết luận độ khớp tên hoặc điểm tổng demo4 tăng. Quy tắc category mới cải thiện 00002140 và được đo trong lượt 12 ảnh tiếp theo.

## Đo lại 12 ảnh

Run 40522490143, Windows JDK 21.0.12, Tesseract 5.5.3, Python 3.11/PP-OCRv5 cục bộ, SHA `d5e7f7c55f7a5e558949318e5474ca7ec566fc50`. Artifact: [Windows 800ms](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40522490143/artifacts/12744035919). `COMPLETE.txt` ghi 12 ảnh được đánh giá; đây không phải accuracy PASS hay nghiệm thu hai máy.

| Cấu hình / source | Món khớp đủ trường | Tổng đúng | Ghi chú |
| --- | --- | --- | --- |
| Baseline cũ `f05d16b`, Tesseract | 4/19 | 10/12 | Tập phát triển |
| Baseline cũ `f05d16b`, OCR bổ sung | 7/19 | 11/12 | Cùng tập/đáp án/scorer |
| Tuần3 `d5e7f7c`, Tesseract | 4/19 | 10/12 | Không tăng so với baseline Tesseract |
| Tuần3 `d5e7f7c`, OCR bổ sung | 8/19 | 11/12 | Tăng 1 món đủ trường so với baseline OCR bổ sung; tổng hóa đơn không đổi |

Kết quả OCR bổ sung mới: cửa hàng đúng 3/12, ngày đúng 10/12, tổng đúng 11/12; 20 dòng được nhận ra trên 19 dòng kỳ vọng, không có dòng cần thêm nhưng có 3 dòng cần xóa trên tập. Món `XXRedCPheo40gr` chuyển thành Food và hàng thứ ba ở 00002140 khớp đủ trường, giải thích mức tăng 7/19 lên 8/19. Đây là tập phát triển, không phải kiểm định độc lập; không khẳng định độ chính xác cho mọi loại hóa đơn.

Lỗi còn lại quan trọng: 00001878 tổng sai và dư một dòng; 00005659 tên DASANI vẫn phải hiệu chỉnh; cửa hàng thường sai chữ; 00006284 thiếu ngày/cửa hàng. Chi tiết theo từng ảnh nằm trong `accuracy.csv`, `fields.tsv`, `warnings.tsv`, `timings.csv`, `image-hashes.tsv` của artifact. Không đổi đáp án theo OCR và không gọi số trường hiệu chỉnh là số click.
