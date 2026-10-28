## Bản chung hiện hành — 27/10/2026

SHA nghiệm thu: **b3d8af893866698f485e814d4475c8c4f0df6b7b**. Đã tích hợp PR #10 và lịch sử PR #11; giữ kiểm thử bảo toàn toàn bộ draft của Trung cùng các tình huống lỗi của Đại. CI tích hợp [40481980486](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40481980486) và UI [40481988230](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40481988230) PASS cả 800/2500 ms. Đọc log hai job tích hợp: 521 kiểm tra có số đếm mỗi job, thêm model contract/JVM restart; 60 kiểm tra UI tuần 2.

Quyền máy 1, Trung máy 2; Đại hỗ trợ ảnh/đáp án/môi trường và đo thời gian. Phạm vi thủ công 3 ảnh chính 00003116, 00002140, 00005659; dự phòng 00002906. Giữ báo cáo 12 ảnh lịch sử, chỉ đo lại khi đổi nhận dạng hoặc chốt bản cuối. Bộ demo có chủ đích, không chứng minh độ chính xác tổng quát. Hai máy cài Python 3.11 64-bit và OCR local trước khi đo. Sau sửa: 3 ảnh tăng 5 dòng/64400 VND Food; cả dự phòng 6 dòng/90400 VND. Giữ ca mẫu hai danh mục/SL 0.5 riêng.

Checkout SHA trên rồi chạy tests/run-quyen-week2.cmd và tests/run-demo4-windows.ps1 sau chuẩn bị ảnh/model theo DEMO4_HANDOFF_20261027.md. Lưu đủ log, ảnh trước/sau sửa, CSV trước/sau, timings và minh chứng tiến trình mới. Chưa có kết quả hai laptop trên SHA này. CI tích hợp lần này không đo lại ảnh thật; kết quả demo4 trên ffcb76c là bằng chứng trước tích hợp, không gán cho SHA mới.

Các mục ngày 24–26/10 bên dưới là lịch sử, không dùng SHA/phân công/phạm vi cũ thay mục này. PR #8 giữ Draft, chưa merge main. Word/slide cuối sau nghiệm thu chức năng/giao diện.

