# Trung tuần 3 — slide và demo OOP

Cập nhật 31/10/2026. Đã bổ sung [demo máy 2 thực tế](evidence/machine2-20261031/README.md), 12 ảnh gốc và TXT xuất từ app. Chờ review cuối; nhóm demo trực tiếp theo quyết định của Quyền ngày 31/10/2026; không yêu cầu quay/nộp video.

## Tệp dùng ngay

- [Slide PowerPoint chỉnh sửa được](Expense_Tracker_OOP_Slides.pptx) — 29 slide, sơ đồ kiến trúc/lớp/luồng, bảng số liệu và speaker notes.
- [Slide PDF](Expense_Tracker_OOP_Slides.pdf).
- [Kịch bản Word](Kich_ban_bao_cao_OOP_Trung.docx), [PDF](Kich_ban_bao_cao_OOP_Trung.pdf), [bản văn bản](KICH_BAN.md).
- [Nội dung slide và lời dẫn](SLIDES.md), [quyết định bỏ yêu cầu video](VIDEO_DEMO.md), [checklist chạy cuối](FINAL_DEMO_CHECKLIST.md), [đối chiếu yêu cầu](REQUIREMENTS.md).
- [Nguồn ảnh](assets/README.md), [SHA256 các tệp](SHA256SUMS.txt). Nguồn dựng slide trong source/; PPTX là bản dùng để chỉnh trực tiếp bằng PowerPoint. Dựng lại nguồn mjs cần môi trường @oai/artifact-tool và Latin Modern Sans; không cần môi trường này để mở PPTX.

## Phiên bản đối chiếu

- App chốt: **1d35c3fb6c8e01fc773db794862cba99b5daacf8**.
- Main hồ sơ khi bắt đầu bàn giao: d2abaca18bfb78440e4de9647186ec2b75dac9a3, sau PR #17. Chỉ bổ sung tài liệu; không sửa src/tests/runtime.
- Báo cáo Đại: v1.2 ở [PR #16](https://github.com/NeyuQ3306/expense-tracker-oop/pull/16), head 20af05978d49763772751d345b5480e4894217ad. PR này chưa merge lúc đối chiếu ban đầu; sau đó đã merge theo hồ sơ review nhóm.
- CI OCR trực tiếp 1a0db46 và CI UI b09edb8 có cùng tree a5d0eab44c8f9538975e73273c18600a0cb24928 với app 1d35c3f. CI không thay nghiệm thu laptop.

## Demo và số liệu

**Chính:** Hako 00003116, MINISTOP 00002140, Co.op 00005659. Sau sửa/lưu mỗi ảnh một lần: **tăng 5 dòng / 64400 VND / Food**. Theo lần CI tích hợp, sửa cửa hàng MINISTOP và tên DASANI; kiểm tra lại thực tế trên máy.

**Dự phòng:** 00002906 không bắt buộc chạy. Chỉ khi lưu thêm ảnh này mới có **cả 4 ảnh: tăng 6 dòng / 90400 VND / Food**. Nếu thay một ảnh chính bằng dự phòng phải tính lại tổng, không dùng mặc định 90400.

Ca mẫu 95000 có Food65000/Education30000. Nếu chạy thêm sau ba ảnh chính từ dữ liệu trống: 8 dòng/159400; Food129400/Education30000. Tiền dòng đã gồm số lượng, không nhân lần nữa.

OCR trước sửa bản tích hợp: bộ4 đạt5/6món, ngày/tổng4/4, cửa hàng2/4; bộ12phát triển đạt8/19món, ngày/tổng11/12, cửa hàng3/12. Số4/6 ở slide16 được ghi rõ là tuần2. Chưa có holdout độc lập. Sửa tay rồi lưu đúng không chứng minh OCR ban đầu đúng.

## Phạm vi đóng góp

Trung: UI form xác nhận, trạng thái chờ/lỗi/hủy, ports/adapter và snapshot/retry, bộ lọc/lịch sử/thống kê, kiểm thử và review laptop2, slide/demo. Quyền: model/CSV/tích hợp và chủ trì thẩm mỹ UI tuần3. Đại: OCR/parser/phân loại và chủ trì báo cáo. Không nhận phần kế thừa là tự viết toàn bộ.

## Trạng thái cần nhóm chốt

| Việc | Trạng thái |
| --- | --- |
| PPTX/PDF và kịch bản | Đã chuẩn bị, kiểm tra bố cục; bàn giao trong PR này |
| Đồng bộ báo cáo Đại v1.2 và SHA app | Đã đối chiếu |
| Ảnh CI cùng tree app cuối | Có trong assets, ghi rõ dữ liệu mẫu/sổ trống |
| Ảnh laptop reviewUI03a6acd | Giữ nguồn lịch sử, không gán thành app cuối |
| Ảnh demo 3 hóa đơn trên laptop1d35c3f | Đã có: baseline3/95000 → cuối8/159400; xem evidence/machine2-20261031 |
| Video demo ứng dụng thật | Không yêu cầu theo quyết định Quyền ngày 31/10/2026; không chặn review/chốt tuần 3 |
| Quyền/Trung diễn tập, review bộ nộp | Chờ nhóm thực hiện và ghi nhận |

Không merge thay nhóm trưởng. PR còn Draft để nhóm review cuối. Quyền đã bỏ tiêu chí video cho cả nhóm. Các chỗ còn nhắc video trong PPTX/PDF/Word và kịch bản bàn giao cũ chỉ là phương án cũ, không phải việc bắt buộc hoặc điều kiện chốt. Không xóa minh chứng lịch sử hay CSV cá nhân. Nguồn kế thừa MIT; ảnh ReceiptVQA ghi Thanh-Phong Le và cộng sự, CC BY-NC-SA4.0 riêng.


## Kết quả máy 2 mới nhất

Hako không cần sửa; MINISTOP phải sửa nhiều trường và xóa 2 dòng thừa; Co.op sửa tên món. Đây là kết quả thực tế khác CI, xem [biên bản và ảnh](evidence/machine2-20261031/README.md). Tổng sau lưu và sau mở lại theo thao tác người dùng: 8 dòng/159400 VND. Không lưu lại hóa đơn để chụp ảnh vì có thể tạo bản ghi trùng.
