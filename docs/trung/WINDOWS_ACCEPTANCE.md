# Nghiệm thu Windows — cập nhật 20/10/2026

## Minh chứng đã có
- Trung: commit 086fce2, 31 logic + 26 adapter + 30 dữ liệu PASS trên Windows.
- Trung: commit 19daf1f, 43 UI + 26 hồi quy PASS; JVM mới đọc 10 dòng / 307530.50 VND. JDK21.0.12, JavaFX SDK21.0.12 Windows x64. [Ảnh gốc](evidence/windows-20261019/README.md).
- Quyền: bốn ca thủ công trên 086fce2, JDK21.0.11/JavaFX21.0.12: sửa mẫu, chặn lệch tổng, lưu/lịch sử/thống kê và đóng/mở lại. Ghi trong PR #2.
Đây là kết quả trên những commit khác nhau; chưa đủ chứng minh ba máy chạy cùng bản.

## Chạy đủ bộ trong một lần
Runner CMD đã bổ sung cả ba test logic/adapter/dữ liệu, cùng UI, restart và hồi quy. Không phụ thuộc quyền chạy PowerShell script.
Dùng clone thử, working tree sạch, JDK21 và JavaFX SDK21 Windows cùng kiến trúc. Cả ba người thống nhất một commit đầy đủ sau khi nhận thay đổi 20/10; ghi SHA thực tế vào bảng dưới, không dùng “latest” để thay SHA.

Tại PowerShell gốc repo, đặt JAVA_HOME/JAVAFX_LIB theo máy rồi chạy:
```powershell
git pull --ff-only
git rev-parse HEAD
git status --porcelain
.\tests\run-trung-windows-ui.cmd
```
Dừng nếu git pull thất bại hoặc working tree có thay đổi ngoài ý muốn. Không tương tác cửa sổ test.
Runner biên dịch vào classes riêng mỗi lần, dừng ngay khi một bộ thất bại, chỉ in hoàn tất sau cả sáu tiến trình thành công.
Kỳ vọng: 31 + 26 + 30 + 43 + 26 = 156 assertion; thêm JVM mới đọc 10 dòng / 307530.50 VND.
Runner mới chưa được thực thi Windows bởi trợ lý; giữ nguyên bằng chứng 19/10, chờ lần chạy đủ bộ thực tế.

## Bằng chứng cần đưa lên nhánh
Runner in thư mục build/trung-windows-*. Lấy environment.txt, compile-log.txt, ui-log.txt và ảnh màn hình cuối; chép vào docs/trung/evidence/ với tên người/ngày riêng rồi commit.
Không commit thư mục classes, CSV, backup hoặc toàn bộ build.
environment.txt ghi commit, working tree, phiên bản Java/javac/JavaFX và Windows; kiểm tra thông tin trước khi chia sẻ.

| Người | SHA đầy đủ của bản chung | 156 assertion + restart | Log | Review |
|---|---|---|---|---|
| Trung | 6238412cb7a6ff4eda788d4b97b7f5ea84ab2f09 | PASS 156 + restart, 20/10 | Ảnh gốc trong evidence/windows-20261020; log thô chưa nhận | Cần Quyền/Đại review PR #2 |
| Quyền | Chờ chạy bản chung | Chờ | Có xác nhận thủ công 086fce2 | Điều phối merge |
| Đại | Chờ chạy bản chung | Chờ | Chưa có | Review hợp đồng trước ghép OCR |

## Ca thủ công bổ sung
| Thao tác | Kỳ vọng | Trạng thái |
|---|---|---|
| Menu/cửa sổ trên DPI máy thật | Nhãn/nút/ô nhập đọc được | Cần xác nhận |
| Xuất TXT qua FileChooser | TXT UTF-8 mở đúng nội dung; hủy không báo thành công | Cần xác nhận |
| Danh mục/mục tiêu/cảnh báo | Đúng VND, giữ dữ liệu sau mở lại | Có test tự động; cần thao tác Windows |
| Hóa đơn mẫu/lệch tổng/lưu/mở lại | Không mất dữ liệu, không cộng bill hai lần | Quyền đã xác nhận 086fce2; cần bản chung |

Review mã nguồn do thành viên khác thực hiện. OCR thật của Đại chưa đạt; UI mẫu tuần 1 và nghiệm thu toàn nhóm là hai phạm vi khác nhau.

## Xác nhận chạy đủ bộ trên máy Trung ngày 20/10
Commit 6238412cb7a6ff4eda788d4b97b7f5ea84ab2f09: PASS 31 logic + 26 adapter + 30 dữ liệu + 43 UI + 26 hồi quy = 156 assertion trong một lần; JVM mới đọc 10 dòng / 307530.50 VND. Runner trả lại PowerShell. [Ảnh gốc và phạm vi](evidence/windows-20261020/README.md). Cập nhật này thay thế trạng thái chờ chạy runner mới phía trên. Hai máy khác/review độc lập và OCR thật vẫn chờ.
