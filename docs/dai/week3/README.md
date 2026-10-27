# Đại — khởi động tuần 3, 27/10/2026

Theo mục 5 ROADMAP: cải thiện ảnh/parser/từ khóa từ lỗi đo được; đánh giá trước/sau; ghi bố cục chưa hỗ trợ và tập vấn đáp. Yêu cầu demo 3+1 của Quyền vẫn là phạm vi bản bàn giao. Không mở rộng engine hoặc bộ ảnh lớn.

## Mốc nguồn
Nhánh xuất phát: feat/quyen-week2-integration tại ebda9eea14764686ed2e813147b11a2a807885ff.
Source tích hợp được Quyền chốt: b3d8af893866698f485e814d4475c8c4f0df6b7b.
Bằng chứng đo ảnh Windows gần nhất: ffcb76c, workflow40478616546, 4 ảnh demo.
Bộ12 tại f05d16b: Tesseract4/19 món, OCR bổ sung7/19; tổng10/12→11/12. Đây là dữ liệu phát triển, không phải holdout và không gán cho source tích hợp mới.

## Công việc và điều kiện hoàn thành
| Việc | Trạng thái | Điều kiện |
| --- | --- | --- |
| Chốt hồ sơ lỗi, baseline và giải thích module | Đã soạn | Có liên kết bằng chứng, không trộn môi trường/SHA |
| Điều tra thiếu dòng DASANI do bố cục tên và SL/tiền tách dòng | Chưa triển khai thay đổi | Tái hiện đầu ra; quy tắc tổng quát; không dò tên ảnh/đáp án |
| Rà phân loại tên viết tắt như XXRedCPheo40gr | Chưa triển khai thay đổi | Không ép Food chỉ vì đó là đáp án; giữ Other khi không đủ ngữ nghĩa |
| So sánh trước/sau nếu sửa nhận dạng | Chờ bản thử nghiệm | Cùng ảnh, đáp án, môi trường; đo thêm thời gian và trường bị giảm chất lượng |
| Đánh giá độc lập theo ROADMAP | Chưa thực hiện | Tập nhỏ chưa dùng chỉnh thuật toán, có đáp án được người khác duyệt; không mở bộ lớn lúc này |
| Vấn đáp OCR, dữ liệu thiếu và phân loại | Đã có bản nháp | Đại đối chiếu code và tập diễn giải |
| Báo cáo/slide cuối | Chờ bản app cuối | Quyền ghép Word, Trung ghép UI/slide; không gắn ảnh cũ cho bản mới |

Nghiệm thu hai laptop: Quyền và Trung. Đại hỗ trợ ảnh/đáp án/môi trường và sửa lỗi OCR được báo. Không đánh dấu v1.0 hoặc hoàn tất tuần3 từ hồ sơ khởi động.

## Thứ tự xử lý
1. Giữ nguyên bản demo3+1 và các bằng chứng12 ảnh.
2. Ưu tiên lỗi thiếu dòng hơn việc mở rộng engine; chỉ chọn sửa có thể giải thích và kiểm tra hồi quy.
3. Bản thử nghiệm không đạt hoặc làm sai tiền/dư dòng thì không đưa vào bản nộp.
4. Quyền review/tích hợp; không tự merge main.

Đọc [hồ sơ lỗi](ERROR_BASELINE.md) và [phần OCR/vấn đáp](OCR_EXPLANATION.md).
