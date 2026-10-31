# Nhiệm vụ tuần 3 — Minh Quyền

Quyết định của Quyền ngày 28/10/2026: bổ sung hoàn thiện thẩm mỹ giao diện vào phần việc của Quyền, sau khi Trung và Đại review/xác nhận chốt tuần 2. Tuần 2 đã chốt qua PR #8 tại cd5f6fe; giao diện đã bắt đầu trên nhánh riêng, xem [bản đầu và kết quả CI](UI_POLISH_20261028.md). PR #15 đã merge vào main tại `7ffb67030624edef7a3ee805cb1210473a2c30f9`; xem [biên bản chốt UI](UI_ACCEPTANCE_20261029.md).

## Công việc được giao
- Chủ trì thống nhất giao diện: màu xanh đậm/nền sáng, font, khoảng cách, kích thước cửa sổ, phân cấp nút chính/phụ.
- Chỉnh menu, form xác nhận hóa đơn, lịch sử và thống kê theo cùng phong cách; làm bảng/biểu đồ dễ đọc, kiểm tra tiếng Việt.
- Dùng tiêu đề chức năng chung thay tên cá nhân trên cửa sổ xác nhận.
- Cải thiện cách trình bày cảnh báo dài, phân biệt lỗi/cảnh báo/thành công, giữ đủ nội dung để người dùng đối chiếu và sửa dữ liệu.
- Tiếp tục trách nhiệm dữ liệu/OOP, tổng hợp báo cáo và đóng gói theo ROADMAP.

## Phối hợp và tiêu chí xong
Quyền chủ trì UI thẩm mỹ; Trung review bố cục/luồng dùng, hỗ trợ thử trên máy 2 và chuẩn bị slide/demo. Đại review nội dung cảnh báo OCR và giải thích giới hạn. Không chuyển toàn bộ nhiệm vụ UI của Trung sang Quyền; không mặc định thêm ngân sách hoặc chức năng lớn.

Sau chốt tuần 2, làm trên nhánh riêng từ bản đã chốt. Giữ hợp đồng ReceiptDraft/CSV, công thức tổng và cơ chế lưu/retry; không ghép PR OCR #13 chỉ vì sửa hình thức. Nếu buộc phải đổi hành vi, tách phạm vi và nêu ca cần kiểm tra.

Hoàn thành khi các màn hình thống nhất, chữ/nút/bảng/cảnh báo đọc được trên cấu hình Quyền 2560×1600/150% và Trung1920×1080/125%; kiểm tra lại các luồng UI bị ảnh hưởng gồm chọn ảnh, sửa, xác nhận, lưu/khóa form, lịch sử/thống kê. Chạy kiểm thử phù hợp thay đổi; không gán minh chứng cũ cho code mới, cũng không mặc định yêu cầu nhập lại toàn bộ bộ nghiệm thu chỉ vì sửa màu/khoảng cách.

Chốt giao diện tuần 3 rồi mới chụp ảnh báo cáo/slide cuối, đồng bộ ảnh/demo/source. Minh chứng tuần 2 vẫn giữ theo SHA đã chạy.

## Trạng thái tuần 2
Hai hồ sơ laptop đã được đối chiếu ở [biên bản](../week2/TWO_MACHINE_REVIEW_20261028.md). PR #8 đã merge main sau review COMMENTED của Trung/Đại ngày28/10. Không gọi các xác nhận đó là GitHub APPROVED. Phần UI tuần3 đã được triển khai sau mốc chốt; đã chốt PR #15 sau thử lại của Quyền và review Trung; giới hạn minh chứng ghi trong biên bản UI ngày 29/10.
