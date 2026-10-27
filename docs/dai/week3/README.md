# Đại — tuần 3, cập nhật 27/10/2026

Theo mục 5 ROADMAP: sửa lỗi OCR/parser/phân loại dựa trên lỗi đo được; ghi trước/sau, giới hạn bố cục và nội dung vấn đáp. Phạm vi giữ nguyên demo 3+1 của Quyền; không mở rộng engine hoặc bộ ảnh.

## Mốc nguồn và baseline

Nhánh công việc: `docs/dai-week3-ocr`, xuất phát từ `feat/quyen-week2-integration` tại `ebda9eea14764686ed2e813147b11a2a807885ff`. Source tích hợp Quyền chốt: `b3d8af893866698f485e814d4475c8c4f0df6b7b`.

Baseline cũ 12 ảnh tại `f05d16b` (Windows): Tesseract đủ trường 4/19 món, tổng đúng 10/12; OCR bổ sung đủ trường 7/19 món, tổng đúng 11/12. Đây là tập phát triển, không phải holdout. Kết quả đo lại trên code tuần 3 được ghi riêng bên dưới.

## Tiến độ tuần 3

| Việc | Trạng thái | Bằng chứng / giới hạn |
| --- | --- | --- |
| Chốt hồ sơ lỗi, baseline và giải thích module | Đã cập nhật | Xem [hồ sơ lỗi](ERROR_BASELINE.md), [OCR/vấn đáp](OCR_EXPLANATION.md) và [nhật ký kết quả](PROGRESS_20261027.md). |
| Sửa lỗi rơi dòng DASANI ở ảnh 00005659 | Đã sửa và đo | Trước: 0/1 dòng món, phải thêm dòng. Sau: 1/1, SL6, thành tiền/tổng 26.400đ đúng, không phải thêm dòng. Tên OCR vẫn cần hiệu chỉnh. |
| Sửa phân loại tên gọn CP heo | Đã sửa và đo | Quy tắc nhận dạng cụm `CP heo` viết liền/viết tách; không dùng ID ảnh hoặc substring rộng `heo`. Ảnh 00002140 có 3/3 món khớp đủ trường sau bổ sung, gồm món `XXRedCPheo40gr`. |
| Đo lại bộ 12 ảnh với cùng toolchain/scorer | Đã hoàn thành | Run 40522490143, SHA `d5e7f7c55f7a5e558949318e5474ca7ec566fc50`: OCR bổ sung 8/19 món, tổng đúng 11/12. Baseline cũ 7/19 và 11/12: tăng một món khớp đủ trường, không tăng tỷ lệ tổng. Tesseract thuần trên SHA mới: 4/19, 10/12. |
| Hồi quy và tích hợp Windows | Đã đạt CI | Run 40522490143: hai job 800ms/2500ms xanh; 42 assertion OCR/layout/preprocessing và 23 assertion category ở job 2500ms. Artifact CSV/hash/timing được đính kèm trong run. |
| Nghiệm thu hai laptop | Chờ Quyền và Trung | CI không thay thế nghiệm thu trên máy của hai bạn. |
| Báo cáo/slide cuối | Chờ app và ảnh cuối | Quyền ghép Word, Trung ghép UI/slide; dùng ảnh ứng dụng từ SHA cuối đã được chốt. |

Bộ 12 ảnh vẫn là tập phát triển, không phải ảnh holdout. Còn lỗi 00001878 sai tổng và dư một dòng; nhiều tên cửa hàng/món cần sửa, ảnh 00006284 thiếu ngày/cửa hàng. Toàn bộ kết quả và giới hạn ở [hồ sơ lỗi](ERROR_BASELINE.md).

Phần mã, hồi quy, đo trước/sau và tài liệu của Đại đã hoàn tất trên PR. Chờ Quyền review/tích hợp và Quyền + Trung nghiệm thu máy thật; không tự merge main hoặc tuyên bố app đã được hai laptop nghiệm thu.

## Bàn giao

1. Quyền review PR và tích hợp theo quy trình nhóm.
2. Quyền + Trung xác nhận trên hai laptop, ghi SHA và lỗi còn lại nếu có.
3. Sau khi app chốt, cập nhật ảnh giao diện trong báo cáo/slide từ đúng SHA cuối.

