# Báo cáo và bàn giao tuần 3 — Văn Đại

Phiên bản **1.2**, ngày **31/10/2026**, [PR #16](https://github.com/NeyuQ3306/expense-tracker-oop/pull/16). Đại tổng hợp báo cáo; Trung chủ trì slide/demo; Quyền review và chốt bộ nộp.

## Tệp bàn giao

- [Word](Bao_cao_Expense_Tracker_OOP.docx), [PDF](Bao_cao_Expense_Tracker_OOP.pdf), [nội dung Markdown](REPORT_CONTENT.md).
- [Danh mục nguồn](EVIDENCE_INDEX.md), [review bản tích hợp](INTEGRATED_REVIEW_20261030.md), [minh chứng và ảnh](evidence/final-20261030/README.md).

## Cập nhật theo review ngày 31/10

Đồng bộ main `d2abaca18bfb78440e4de9647186ec2b75dac9a3` sau PR #17. Mốc app vẫn là `1d35c3f`. [Đối chiếu yêu cầu và kịch bản chính/dự phòng](REVIEW_FOLLOWUP_20261031.md).

- **3 ảnh chính**: Hako 00003116, MINISTOP 00002140, Co.op 00005659; sau sửa/lưu tăng **5 dòng/64400 VND Food**. Theo CI: sửa một tên cửa hàng MINISTOP và tên DASANI.
- **Cả 4 ảnh**: chỉ khi lưu thêm dự phòng 00002906, sửa thêm tên cửa hàng MINISTOP; mức tăng tổng **6 dòng/90400 VND Food**. Dự phòng không bắt buộc chạy trong demo chính.

## Đã hoàn thành

PR #15 UI và PR #13 OCR đã merge. Mốc ứng dụng: **1d35c3fb6c8e01fc773db794862cba99b5daacf8**. Bản đo OCR 1a0db46 và bản chụp UI b09edb8 cùng cây nguồn ứng dụng 1d35c3f: `a5d0eab44c8f9538975e73273c18600a0cb24928`.

Đã đọc trực tiếp artifact12904284052: bộ12 ảnh phát triển đạt **8/19 món**, tổng/ngày **11/12**, cửa hàng **3/12**,30 trường cần sửa, thêm/xóa **0/1**. Demo3+1 đạt **5/6 món**, tổng/ngày **4/4**, cửa hàng **2/4**,3 trường cần sửa, thêm/xóa **0/0**. Đây không phải holdout hoặc nghiệm thu laptop.

Đã đối chiếu mã OCR, hồi quy và phép đo; cập nhật báo cáo ba tuần, trạng thái merge, ảnh JavaFX, nguồn số liệu. Word/PDF/Markdown cùng nội dung. Ảnh CI là dữ liệu mẫu/sổ trống từ cùng cây nguồn ứng dụng, không phải ảnh OCR thật hoặc ảnh laptop.

Giữ hồ sơ lịch sử: [baseline](ERROR_BASELINE.md), [nhật ký](PROGRESS_20261027.md), [vấn đáp](OCR_EXPLANATION.md), [demo](DEMO_HANDOFF.md), [review cũ](REVIEW_FOLLOWUP_20261028.md). Các dòng chờ tích hợp/phân công cũ trong hồ sơ không thay trạng thái mới ở đây.

## Phần nhóm cần chốt

1. Quyền/Trung xác nhận demo ngắn trên laptop với bản tích hợp có OCR; không cần làm lại toàn bộ nghiệm thu tuần2.
2. Trung đồng bộ slide/video và ảnh demo: 8/19 thuộc bộ12;5/6 thuộc demo4;90400 là tiền sau sửa/lưu.
3. Cả nhóm đối chiếu tài liệu–source và diễn tập; Quyền review bộ nộp.

Báo cáo sẵn sàng review, chưa ký thay xác nhận laptop, diễn tập hoặc duyệt cuối. Biên bản UI đã được trích đúng giới hạn: Trung chưa có log SHA riêng lượt cuối.

Hồ sơ bàn giao OCR từ main sau PR #17 được giữ tại [OCR_HANDOFF_HISTORY.md](OCR_HANDOFF_HISTORY.md); trạng thái hiện tại theo README này.

## Lịch sử

- 1.0:15trang, main feeeee3; PR13/15 chưa merge tại lúc biên soạn.
- 1.1: cập nhật main1d35c3f, phép đo mới, ảnh giao diện và minh chứng; giữ số liệu tuần1–2 theo SHA lịch sử.

- 1.2: phân biệt demo 3 ảnh chính với cả 4 ảnh; đồng bộ hồ sơ main sau PR #17, giữ SHA app và số đo CI.
