# Rà soát trực quan bộ SROIE-15 — 21/10/2026

Nguồn: [SROIE mirror](https://github.com/metatatt/sorie/tree/master/data). Artifact v1: [GitHub Actions run 39427693019](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/39427693019), ID `12265449929`, tạo từ SHA `f94a98e220afa888e90d343c8b4039429756950a`. Đã tải ZIP và xem **cả 15 ảnh thực tế** trong artifact v1. Không công bố ảnh gốc hay nội dung nhận dạng nhạy cảm trong tài liệu này.

| ID | Rà soát v1 | Xử lý |
| --- | --- | --- |
| 000 | Không thấy ID cá nhân/giao dịch rõ ràng | Giữ pixel whitelist |
| 001 | Dòng ngày có mã register/ca | Che phần mã còn sót |
| 002 | Dòng ngày chứa shop/register ID | Che phần mã còn sót |
| 003 | Không thấy ID cá nhân/giao dịch rõ ràng | Giữ pixel whitelist |
| 004 | Dòng ngày chứa shop/register ID | Che phần mã còn sót |
| 005 | Không thấy ID cá nhân/giao dịch rõ ràng | Giữ pixel whitelist |
| 006 | Không thấy ID cá nhân/giao dịch rõ ràng | Giữ pixel whitelist |
| 007 | Có nhãn người in/cashier ở cuối dòng ngày | Che phần thông tin nhân viên |
| 008 | Không thấy ID cá nhân/giao dịch rõ ràng | Giữ pixel whitelist |
| 009 | Có số thứ tự đơn và mã quầy | Che tiền tố dòng chứa mã |
| 010 | Không thấy ID cá nhân/giao dịch rõ ràng | Giữ pixel whitelist |
| 011 | Có **mã hóa đơn** còn rõ | Che vùng mã và dòng lân cận, giữ phần ngày nếu an toàn |
| 012 | Không thấy ID cá nhân/giao dịch rõ ràng | Giữ pixel whitelist |
| 013 | Không thấy ID cá nhân/giao dịch rõ ràng | Giữ pixel whitelist |
| 014 | Không thấy ID cá nhân/giao dịch rõ ràng | Giữ pixel whitelist |

**Đã kiểm tra v1, chưa xác nhận v2 cho đến khi tải artifact mới và xem lại cả 15 ảnh.** Những nhận định "không thấy" không phải bảo đảm ẩn tuyệt đối dữ liệu nhạy cảm. Pixel-mask + vùng che thứ cấp là phòng ngừa, không thay kiểm duyệt thủ công khi xuất bản. Việc sử dụng hay tái phân phối hình ảnh SROIE còn phụ thuộc giấy phép dữ liệu gốc.

Script `tests/prepare_sroie15.py` có denylist vùng che cho 6 ảnh kèm assert độ phân giải để không âm thầm dùng sai tọa độ khi nguồn thay đổi. Manifest mới phải có SHA256 khác tại các ảnh chỉnh sửa; báo cáo số đo OCR thô cần tạo lại từ chính file ảnh v2. Giữ v1 dưới dạng lịch sử đối chiếu, **không coi là chứng cứ privacy PASS**.
