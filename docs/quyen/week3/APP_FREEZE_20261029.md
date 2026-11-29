# Chốt mã ứng dụng tuần 3 — 29/10/2026

## Bản dùng chung
SHA ứng dụng: `1d35c3fb6c8e01fc773db794862cba99b5daacf8`.
Bản CI đã chạy trực tiếp: `1a0db46a700cd90cd6c7483b7d5c2911ece6e3c4`.
PR #13 ghép OCR vào main đã có UI PR #15. Tree của commit merge và bản CI được đối chiếu; các cập nhật hồ sơ sau mốc này chỉ thay tài liệu.
Dùng SHA ứng dụng này cho ảnh và demo cuối, không dùng HEAD của mỗi nhánh riêng.

## Phạm vi đã chốt
- UI của Quyền: theme chung, form cuộn, nút/tổng dễ tiếp cận, lịch sử/thống kê có kích thước tối thiểu, Bỏ lọc hiện prompt. [Biên bản UI](UI_ACCEPTANCE_20261029.md).
- OCR của Đại: phục hồi dòng barcode/VAT có nhiễu hẹp; CP heo gợi ý Food; giữ tên có dấu mà không ghi đè danh mục đã chọn; giữ metadata còn thiếu với cảnh báo nguồn; không chạy OCR bổ sung sau lỗi đầu vào/tiến trình xác định.
- Giữ runner PowerShell 5.1 đã kiểm tra trên main khi giải quyết xung đột; không thay hợp đồng CSV hay công thức thành tiền.

## Kiểm chứng trên bản kết hợp
- [Windows OCR/integration 40888891538](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40888891538): 800/2500 ms thành công; bộ runner có 546 kiểm tra đếm được, model contract và kiểm tra JVM mới.
- [UI 40888904487](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40888904487): cả hai cấu hình thành công, thêm 18 kiểm tra viewport/prompt.
- [UI Trung 40888904785](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40888904785): hai cấu hình thành công.
- CI pull_request checkout merge thử `b09edb8417716d67de18c122e9272207147f61ef`, có cùng tree `a5d0eab44c8f9538975e73273c18600a0cb24928` với bản CI trực tiếp.
- CI không thay nghiệm thu laptop. Minh chứng tuần 2 và thử UI 03a6acd giữ nguyên SHA lịch sử, không đổi nhãn thành đã chạy OCR mới.

## Kết quả OCR trước sửa trên bản CI
Nguồn: [artifact 12904284052](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40888891538/artifacts/12904284052), ZIP SHA256 `97ba56aeca5e2f24e54f7d7e86cf3d182c92bdf9ab88ccb40fe0b469de17d6dd`. Đã đọc CSV, fields và COMPLETE trong artifact, không suy ra độ đúng từ trạng thái CI.

| Cấu hình / tập | Cửa hàng | Ngày | Tổng | Món đủ trường | Sửa trường / thêm dòng / xóa dòng |
| --- | --- | --- | --- | --- | --- |
| Tesseract / 12 ảnh | 2/12 | 10/12 | 10/12 | 4/19 | 40 / 0 / 3 |
| OCR bổ sung / 12 ảnh | 3/12 | 11/12 | 11/12 | 8/19 | 30 / 0 / 1 |
| OCR bổ sung / demo 4 ảnh | 2/4 | 4/4 | 4/4 | 5/6 | 3 / 0 / 0 |

Demo còn sửa cửa hàng ở hai ảnh MINISTOP và tên DASANI; SL6/thành tiền26400 đã đúng. Đây là kết quả trước sửa, không phải số click hay kết quả lưu sau sửa. 00001878 vẫn sai tổng và dư dòng. Bộ 12 là tập phát triển, không chứng minh độ đúng trên ảnh mới.
CSV/TSV/COMPLETE và environment được giữ tại [evidence/app-freeze-20261029](evidence/app-freeze-20261029/README.md). Cấu hình CI: Windows Server 2025, Temurin21.0.12.1, JavaFX21.0.2, Tesseract5.5.3, Python3.11 với bộ OCR cục bộ được setup của repo ghim phiên bản. Lượt đo có thư mục tests/__pycache__ không được track, không có sửa source.

## Điều chỉnh người chạy demo cuối — 02/11/2026

Theo quyết định mới của Quyền, Trung nhận phần chạy thử demo cuối còn chờ Quyền để luyện trình bày: **Trung chiếu slide và trực tiếp thao tác demo khi báo cáo**. Không còn yêu cầu thêm lượt demo máy 1 riêng của Quyền để chốt tuần 3. Quyền giữ review và duyệt bộ nộp; Đại đối chiếu báo cáo/OCR. Xem [phân công cập nhật](../../WEEK3_REPORT_SLIDES_ASSIGNMENT.md).

Giữ nguyên minh chứng hai máy tuần 2; không đổi người chạy hoặc gán kết quả cũ cho lượt mới. Trung đã có lượt máy 2 ngày 31/10 trong PR #18; còn rà mục thiếu, luyện PowerPoint/chuyển sang app và ghi nhận diễn tập. Không yêu cầu video theo quyết định ngày 31/10.

## Việc còn lại của nhóm
| Người | Việc tiếp theo | Điều kiện bàn giao |
| --- | --- | --- |
| Quyền | Cung cấp/review phần dữ liệu/OOP; review slide/báo cáo, điều phối đóng gói và duyệt bộ nộp | Source/ảnh/tài liệu khớp; review minh chứng Trung, không ghi kết quả chạy thay người thực hiện |
| Trung | Nhận phần demo cuối còn chờ Quyền; luyện chiếu slide và thao tác app trên máy báo cáo; hoàn thiện slide, kịch bản, ảnh và minh chứng | PPTX + PDF + kịch bản/README tại docs/trung/week3; ghi SHA; kể tuần 1 → 2 → 3 và mục tiêu chốt từng tuần |
| Đại | Cập nhật báo cáo PR #16 theo SHA/ảnh/số liệu mới; đối chiếu OCR và nguồn | DOCX + PDF + nội dung nguồn/danh mục minh chứng; đủ báo cáo toàn nhóm, không chỉ OCR; giữ README bàn giao OCR khi cập nhật nhánh |

### Chạy thử cuối và diễn tập do Trung thực hiện
Dùng dữ liệu thử và ghi baseline; không xóa CSV cá nhân. Không yêu cầu lặp lại toàn bộ hồ sơ tuần 2 chỉ để chụp ảnh.
1. Trên SHA chung, chọn Hako 00003116, MINISTOP 00002140, Co.op 00005659; ảnh dự phòng 00002906. Lưu ảnh OCR trước sửa và form sau sửa. Chú trọng CP heo/Food, DASANI SL6/thành tiền26400 và ngày/cửa hàng.
2. Sau sửa theo đáp án, 3 ảnh chính cộng thêm 5 dòng/64400đ Food; nếu lưu cả dự phòng thì 6 dòng/90400đ Food. Đây là mức tăng từ baseline, không phải số dư bắt buộc của CSV có sẵn.
3. Đối chiếu lịch sử/thống kê, đóng hẳn và mở lại; thử một ảnh lỗi để xác nhận vẫn nhập tay được. Ghi sai khác thực tế nếu có; không sửa đáp án theo OCR.
4. Chụp ảnh rõ menu, form trước/sau sửa, lịch sử/thống kê từ cùng bản, kiểm tra Bỏ lọc/cửa sổ nhỏ khi chuẩn bị trình bày. Ghi SHA, môi trường và đường dẫn minh chứng.
Nếu lỗi ảnh hưởng dữ liệu xuất hiện, dừng chốt bộ nộp, sửa trên PR riêng và xác định ca cần chạy lại.

## Giới hạn và trạng thái tuần 3
Chốt mã để hoàn thiện hồ sơ/demo, chưa tuyên bố mọi nhiệm vụ tuần 3 đã xong. OCR còn cần sửa tay, danh mục là gợi ý, tổng khớp không chứng minh đúng toàn bộ hóa đơn. VAT/phí/giảm giá chưa tự phân bổ; chống retry theo ID không phải phát hiện cùng ảnh với ID mới.
Phạm vi demo giữ 3 ảnh chính + 1 dự phòng theo quyết định Quyền. Bộ 12 là tập phát triển; chưa có phép đo holdout độc lập, không ghi yêu cầu đó đã đạt.
Báo cáo PR #16 và slide/demo cần review, diễn tập rồi Quyền mới chốt bộ nộp. [Phân công chi tiết](../../WEEK3_REPORT_SLIDES_ASSIGNMENT.md).
