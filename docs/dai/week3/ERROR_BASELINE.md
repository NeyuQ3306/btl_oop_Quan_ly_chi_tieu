# Hồ sơ lỗi làm căn cứ tuần 3

Nguồn: [đánh giá12 ảnh](../week2/OCR_LOCAL_20261027.md), [demo4](../week2/DEMO4_HANDOFF_20261027.md), [CSV Windows demo4](../week2/evidence/demo4-20261027/windows-accuracy.csv).
Các số dưới đây thuộc lượt đo đã lưu, không phải lần chạy mới.

| Ảnh / lỗi | Dữ kiện | Hướng điều tra, chưa phải kết luận nguyên nhân |
| --- | --- | --- |
| 00005659 / thiếu món | Tổng26400 đúng, thiếu dòng DASANI SL6 | Đối chiếu dòng tên với dòng SL/đơn giá/thành tiền phía dưới; phân biệt nhãn VAT và dữ liệu món |
| 00002140 / phân loại | Món thứ3 bị Other; tên/SL/thành tiền đã đúng khi bật bổ sung | Kiểm tra ngữ nghĩa tên viết tắt; không sửa bằng ánh xạ riêng ID ảnh |
| 00002140,00002906 / cửa hàng | Nhận sai chữ trong MINISTOP | Không tự đổi mọi tên gần giống thành thương hiệu; ưu tiên sửa tay có ảnh đối chiếu |
| 00003116 / cảnh báo | Các trường đúng nhưng còn cảnh báo dòng tổng | Rà điều kiện hiển thị cảnh báo; không xóa cảnh báo chỉ để demo đẹp |
| 00001878 / sai tổng, dư dòng | Có trong bộ12 lịch sử, không thuộc demo4 | Chưa thêm vào demo; giữ làm hồi quy nếu parser thay đổi |

## Bảng mốc
| Môi trường / source | Tập | Món đủ trường | Tổng đúng | Giới hạn |
| --- | --- | --- | --- | --- |
| Windows f05d16b, Tesseract | 12 ảnh/19 món | 4/19 | 10/12 | Tập phát triển |
| Windows f05d16b, bổ sung | 12 ảnh/19 món | 7/19 | 11/12 | Cùng đáp án/scorer |
| Windows ffcb76c, bổ sung | 4 ảnh/6 món | 4/6 | 4/4 | Tuyển chọn demo có chủ đích; không thay kết quả12 ảnh |
| Bản thử nghiệm tuần3 | Chưa chạy | Chưa có | Chưa có | Không suy ra mức tăng trước khi đo |

4/6 món demo đúng đủ trường gồm Hako1, MINISTOP chính2, dự phòng1; Co.op thiếu1. Thành tiền đúng không có nghĩa tên/danh mục đúng.

## Ghi nhận khi có sửa
Ghi SHA trước/sau, JDK/Tesseract/Python/model, hash ảnh/đáp án, accuracy.csv, fields.tsv, warnings.tsv, timings.csv và COMPLETE. Báo riêng món, tổng, ngày, cửa hàng, trường cần sửa, dòng thêm/xóa. Không gọi số trường sửa là số click. Không đổi đáp án theo OCR. Nếu sửa nhận dạng, đo lại bộ12 đã có; không coi bộ này là ảnh mới độc lập.
