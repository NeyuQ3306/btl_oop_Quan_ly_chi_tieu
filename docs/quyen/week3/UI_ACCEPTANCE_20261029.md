# Chốt phần giao diện của Quyền — 29/10/2026

Theo yêu cầu Quyền tổng hợp và chốt phần việc giao diện, đủ căn cứ chốt PR #15 trong phạm vi dưới đây. Đây không phải chốt toàn bộ tuần 3 hoặc SHA ứng dụng cuối có OCR mới.

## Bản đã kiểm tra

Source: `03a6acddb63b483151919c473c4ecf13a41b2672`. Commit bổ sung biên bản này chỉ sửa tài liệu.

Giao diện dùng theme chung, menu chia nhóm, form hóa đơn cuộn và giữ tổng/nút hành động ngoài vùng cuộn. Bản sửa 03a6acd khắc phục prompt danh mục trống sau Bỏ lọc, đặt kích thước tối thiểu lịch sử/thống kê, thêm vùng cuộn và tăng chiều cao chi tiết danh mục. Giữ cơ chế tính tiền, OCR và lưu CSV.

## Máy Quyền

Quyền cung cấp log checkout đúng SHA trên, git status sạch, JDK21.0.11/JavaFX21.0.12 và mở app trong worktree riêng expense-tracker-week3-ui-check. Cấu hình màn hình trước đó ghi 2560×1600/150%; không có phép đo DPI mới trong lượt này.

Ảnh hội thoại ngày29/10 cho thấy:
- Chế độ hóa đơn mẫu không lưu: lịch sử vẫn0. Hướng dẫn ban đầu nhầm rằng mẫu lưu được đã được đính chính; đây không phải lỗi ứng dụng.
- Sau đó nhập hóa đơn Test bộ lọc trong form có lưu: Sữa40000, Bánh mì25000 thuộc Ăn uống; Vở30000 thuộc Học tập. Tổng95000, sau lưu khóa form; lịch sử3dòng/95000.
- Lịch sử và thống kê: lọc Học tập1dòng/30000; Bỏ lọc3dòng/95000 và hiện ngay Tất cả danh mục. Ăn uống65000/Học tập30000.
- Thu nhỏ lịch sử vẫn đọc đủ bảng/nút; thống kê cuộn tới biểu đồ và hai dòng chi tiết, nút Đóng nằm ngoài vùng cuộn.
- Quyền xác nhận cả hai cửa sổ không kéo nhỏ thêm được và cuộn lên thấy đủ tiêu đề/bộ lọc.

Nguồn ảnh đã xem: image(20261029-122008),122017,122028,122210,122218,122247,122954,123008,123018,123029 (.png). Ảnh hiện ở hội thoại, chưa đính kèm trong commit này. Xác nhận cuối của Quyền trong hội thoại; không tạo chữ ký/review GitHub thay người dùng.

## Máy Trung

[Review thử lại của ptt172](https://github.com/NeyuQ3306/expense-tracker-oop/pull/15#pullrequestreview-5697868289) xác nhận các lỗi đã báo được xử lý trên laptop: lịch sử/thống kê nhỏ nhất không mất toàn bộ nội dung, nút hành động tiếp cận được, cuộn tới chi tiết, Bỏ lọc hiện prompt ngay và khôi phục3dòng/95000, hai danh mục65000/30000.

Review là COMMENTED, không phải GitHub APPROVED. Nguồn ảnh124112/124157/124320 thuộc hội thoại của Trung, chưa đính kèm GitHub. Phiên bản được hướng dẫn là03a6acd; Trung chưa cung cấp log git SHA riêng cho lượt cuối. Giữ rõ giới hạn này, không tuyên bố hai log HEAD đã được đối chiếu byte.

## Kiểm thử tự động và kết luận

- [CI UI nhánh40868528567](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40868528567): Windows800/2500 thành công, bộ hồi quy và18kiểm tra viewport/prompt; log800 đã được đọc, có PASS18.
- [CI UI PR40868537259](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40868537259) và [CI Trung40868537241](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40868537241): success.
- Không gọi CI là nghiệm thu laptop. Lượt thủ công này không chạy lại OCR thật hoặc restart và không chứng minh mọi DPI.

**Chốt phần triển khai và sửa lỗi UI của Quyền trong PR #15** theo ảnh máy Quyền, xác nhận người chạy và review thử lại của Trung. Không cần chạy lại toàn bộ nghiệm thu tuần2 chỉ cho các sửa hiển thị này.

## Việc tiếp theo

1. Review/tích hợp PR #13 OCR riêng, kiểm tra phần bị ảnh hưởng rồi chốt SHA app cuối; không ghép ngầm vào PR UI.
2. Trung hoàn thiện slide/kịch bản/video và ảnh app cuối theo phân công.
3. Đại cập nhật báo cáo PR #16 với ảnh và kết quả đúng bản cuối.
4. Quyền review hồ sơ, điều phối diễn tập/đóng gói. Phần UI hoàn tất không đồng nghĩa mọi nhiệm vụ điều phối của Quyền hoặc tuần3 đã hoàn thành.

[Phân công báo cáo/slide](../../WEEK3_REPORT_SLIDES_ASSIGNMENT.md)
