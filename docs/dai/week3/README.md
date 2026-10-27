# Đại — tuần 3, cập nhật 27/10/2026

Theo mục 5 ROADMAP: sửa lỗi OCR/parser/phân loại dựa trên lỗi đo được; ghi trước/sau, giới hạn bố cục và nội dung vấn đáp. Phạm vi giữ nguyên demo 3+1 của Quyền; không mở rộng engine hoặc bộ ảnh.

## Mốc nguồn và baseline

Nhánh công việc: `docs/dai-week3-ocr`, xuất phát từ `feat/quyen-week2-integration` tại `ebda9eea14764686ed2e813147b11a2a807885ff`. Source tích hợp Quyền chốt: `b3d8af893866698f485e814d4475c8c4f0df6b7b`.

Baseline 12 ảnh tại `f05d16b` (Windows): Tesseract đủ trường 4/19 món, tổng đúng 10/12; OCR bổ sung đủ trường 7/19 món, tổng đúng 11/12. Đây là tập phát triển, không phải holdout và không phải phép đo trên source tuần 3.

## Tiến độ tuần 3

| Việc | Trạng thái | Bằng chứng / việc còn lại |
| --- | --- | --- |
| Chốt hồ sơ lỗi, baseline và giải thích module | Đã cập nhật | Xem [hồ sơ lỗi](ERROR_BASELINE.md), [OCR/vấn đáp](OCR_EXPLANATION.md) và [nhật ký kết quả](PROGRESS_20261027.md). |
| Sửa lỗi rơi dòng DASANI ở ảnh 00005659 | Đã sửa và đo trên demo4 | Bản sửa nối dòng barcode với dòng số liệu kế tiếp, chấp nhận hậu tố OCR rất hẹp trong ngữ cảnh đó và giữ cảnh báo. Trên cùng ảnh: trước 0/1 dòng món, sau 1/1; SL6, thành tiền/tổng 26.400đ đúng. Tên vẫn cần chỉnh tay. |
| Hồi quy parser và tích hợp Windows | Đã đạt CI | Run 40517891782, cả Windows 800ms và 2500ms thành công; 42 kiểm tra OCR/layout/preprocessing trên cấu hình 2500ms. Xem PR để biết log/artifact. |
| Đo lại cả 12 ảnh với cùng baseline | Chưa hoàn thành | CI lần này đo bốn ảnh demo. Cần chạy chế độ `measure_twelve` trên Windows và lưu đủ CSV/hash/môi trường; chưa được tuyên bố mức cải thiện trên bộ12. |
| Kiểm tra phân loại tên viết tắt XXRedCPheo40gr | Chưa sửa | Giữ nguyên hành vi an toàn; chưa đủ bằng chứng để đổi luật chung mà không ép sai danh mục. |
| Nghiệm thu hai laptop | Chờ Quyền và Trung | CI không thay thế kiểm tra trên máy của hai bạn. |
| Báo cáo/slide cuối | Chờ app và ảnh cuối | Quyền ghép Word, Trung ghép UI/slide; cập nhật ảnh ứng dụng từ đúng SHA cuối. |

Nghiệm thu của Quyền và Trung là bước của hai bạn. Đại phụ trách sửa OCR, ảnh/đáp án, bằng chứng đo và giải thích giới hạn. PR chưa merge; không đánh dấu xong toàn bộ tuần 3 cho tới khi hoàn thành đo 12 ảnh và nhận xét các mục nghiệm thu còn lại.

## Thứ tự hoàn tất

1. Chạy lại bộ 12 ảnh hiện có trên Windows cùng toolchain, đáp án và scorer đã ghi ở baseline; lưu artifact đầy đủ.
2. So sánh riêng độ đúng món/trường, tổng, dòng thêm/xóa và thời gian; không gộp số trường sửa thành số click.
3. Kiểm tra lỗi rơi dòng không làm sai tổng, phát sinh dòng thừa hoặc thay đổi ảnh khác.
4. Gửi Quyền review/tích hợp; không tự merge main.

