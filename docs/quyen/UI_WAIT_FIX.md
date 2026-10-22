# Sửa lỗi chờ tác vụ trong kiểm thử UI tuần 1

Ngày 20/10/2026. Bản sửa chỉ thay test và bổ sung CI, không sửa src/*.java.

## Bằng chứng và nguyên nhân
CI Windows tại run 39430501905, SHA 722903e, JavaFX21.0.2 dừng ở AssertionError failure visible, TrungWeek1UiTest.java:135.
Test cũ dùng later() đợi cố định 220 ms sau khi bấm lưu; bộ lưu giả ngủ 150 ms nhưng thời gian tạo/sắp lịch worker và callback JavaFX không có giới hạn 220 ms. Vì vậy test có thể đọc trạng thái đang lưu trước callback onFailed.
Đã tái hiện đúng AssertionError failure visible trên Linux/JavaFX21.0.2 bằng bản test cũ, chỉ đổi thời gian bộ lưu giả từ 150 sang 800 ms. Đây là bằng chứng về race trong test; không tự suy ra mọi lỗi Windows đều cùng nguyên nhân.

## Thay đổi
- Sau lưu thất bại, retry, lưu thật và lưu hóa đơn miễn phí: chờ ProgressIndicator hết bận trên FX thread rồi chạy nguyên các assertion.
- Nhập tay: chờ form đóng và hộp thông báo đã được xác nhận trước khi đọc CSV.
- Giữ timeout từng điều kiện 10 giây và watchdog toàn bộ 60 giây.
- Bộ lưu giả mặc định 800 ms để vượt xa khoảng chờ cũ. Có thể thử -Dui.test.saveDelayMillis=2500.
- Không bỏ assertion failure visible, freeze snapshot, double-click, retry identity, callback hay lưu CSV. Số kiểm tra UI vẫn 43.

## Kiểm chứng tại môi trường sửa
Linux/Zulu JDK21.0.6/JavaFX21.0.2/Monocle21.0.2:
- Bộ test cũ với saver 800 ms: FAIL đúng failure visible (ca tái hiện, kết quả mong đợi).
- Bộ UI/dữ liệu sau sửa: 156 assertion PASS và JVM restart 10 dòng / 307530.50 VND.
- Saver 2500 ms: 43 UI checks PASS.
- Cố ý đổi thông báo lỗi của ứng dụng trong bản thử tạm: test vẫn FAIL failure visible.
- Saver treo 20000 ms: test FAIL Timed out waiting for failed save completion sau khoảng 10 giây, không đợi treo vô hạn.
Log: ui-wait-fix-20261020.txt. Các thay đổi ứng dụng cố ý tạo lỗi chỉ dùng kiểm tra âm ở thư mục tạm, không đưa vào commit.

## Windows CI
Workflow week1-integration-windows.yml chạy đúng commit được push lên feat/quyen-week1-integration, không ghim lại 722903e.
Hai job dùng saver 800 ms và 2500 ms; Java21/JavaFX21.0.2; mỗi job chạy đầy đủ tests/run-quyen-week1.cmd và lưu log kể cả khi thất bại.
Kết quả Windows phải đối chiếu Actions thực tế; tài liệu này không tự ghi PASS trước khi job hoàn tất. CI không thay thế chạy trên laptop của từng thành viên.

## Nguồn đối chiếu
- CI cũ: https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/39430501905
- Bản nghiệm thu: PR #5, mục SHA nghiệm thu hiện tại.
