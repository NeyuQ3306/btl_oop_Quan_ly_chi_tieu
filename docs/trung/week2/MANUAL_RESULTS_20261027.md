# Trung — kết quả bổ sung thủ công 27/10/2026

Minh chứng do Trung chạy trên laptop Windows; đối chiếu ảnh thao tác và ZIP, không phải chạy lại app trên máy reviewer. SHA app: `b3d8af893866698f485e814d4475c8c4f0df6b7b`. Bộ 521 kiểm tra đã đạt trước đó giữ nguyên; không chạy lại trong đợt bổ sung này.

## Kết quả quan sát

Ảnh nằm trong [screenshots](evidence/manual-supplement-20261027/screenshots), log/CSV nguyên byte trong [raw](evidence/manual-supplement-20261027/raw).

| Ca | Kết quả và minh chứng |
|---|---|
| Chặn lệch tổng | 145519: tổng hóa đơn 71000, món 70000; bấm lưu báo yêu cầu sửa, không báo thành công. |
| Sửa, SL lẻ, hai danh mục | 145648: Cà phê, "đã sửa", SL 0.5, thành tiền 55000/Food; Bút bi SL 3, thành tiền 15000/Education; tổng 70000. |
| Lưu và khóa form | 145749: lưu thành công, controls bị khóa. CSV tăng đúng 2 dòng cùng ReceiptId, không nhân thành tiền với SL, không thêm dòng tổng hóa đơn. |
| Lịch sử/thống kê | 145835/145843: 10 dòng, 157400; Food 136400, Education 15000, Other 6000. |
| Lọc tháng 10/2026 | 145944/145951: 2 dòng, 70000; Food 55000, Education 15000. Unicode/dấu phẩy/dấu nháy đọc lại đúng. |
| Mở lại | 150317: gọi launcher sau đặt JAVA_HOME/JAVAFX_LIB; 150331: lịch sử vẫn 10 dòng/157400. after-final.csv chụp cuối phiên khớp after-save.csv. |
| Hủy chọn ảnh | 150504: bản nháp THU-HUY-OCR/Giữ nguyên/1/1000 vẫn còn, trạng thái đã hủy. |
| Hủy OCR đang chạy | 150817 đang đọc, 150821 đã hủy và giữ nháp; 151004 sau hơn 60 giây vẫn sửa được tên món, không thấy kết quả muộn ghi đè. |
| Ảnh hỏng và nhập tay | broken.png là dữ liệu cố ý không hợp lệ. 151146 báo Tesseract exit 1/ảnh hỏng; 151248 vẫn nhập tay được. Không lưu bản nháp lỗi. |
| Không ghi CSV khi hủy/lỗi | after-save.csv và after-final.csv giống nguyên byte; không xuất hiện món thử hủy/lỗi trong CSV cuối. |
| Java trên PS5 | java-version-exit.txt: exit 0, Temurin 21.0.12. Xác nhận mẫu Start-Process thu phiên bản hoạt động với đường dẫn có khoảng trắng; chưa chạy lại toàn bộ runner demo4 đã vá. |

## Đối chiếu dữ liệu và môi trường

- before.csv: 8 dòng/87400; 8 dòng này được giữ nguyên trong CSV cuối.
- Thêm ReceiptId `d7f33b26-d959-4caf-be2e-b63f54418f78`, merchant TRUNG-W2-MANUAL-27, ngày 2026-10-27, 2 món/70000.
- SHA-256 after-save.csv = after-final.csv = `2fd084abf202fa7107951420fb9b54f05fbc2877956fb05659b0e39030525a7b`.
- after-restart.csv cũng cùng hash nhưng được copy trước lần khởi chạy thành công sau sửa JAVA_HOME; không dùng riêng file này để chứng minh restart. Dùng chuỗi ảnh 150317/150331 và snapshot cuối.
- PowerShell 5.1.26100.9711; Java 21.0.12; JAVAFX_LIB chỉ đến SDK 21.0.12. Display 1920×1080, Scale 125% (151418).
- Tesseract v5.5.3.20260724; `--version` và `--list-langs` đều exit 0; ngôn ngữ eng/osd/vie. TESSERACT_PSM trống trong environment-final.txt.
- source.txt ghi SHA app trên và untracked tests/__pycache__/; không có tracked source sửa đổi trong status đã cung cấp.
- Hai lần lưu MINISTOP ở phiên trước vẫn giữ nguyên: đây là dữ liệu demo đã giải thích trong báo cáo gốc, không xóa để làm đẹp kết quả.

## Giới hạn và việc còn lại

1. Chưa có ảnh trước/sau thao tác thêm rồi xóa món tạm: không đánh dấu PASS thủ công cho ca này chỉ vì form cuối có hai dòng.
2. Khi thử ảnh hỏng, app đã đóng/mở lại và form ban đầu trống. Đã chứng minh nhập tay sau lỗi; chưa chứng minh giữ một bản nháp không rỗng qua lỗi ảnh hỏng.
3. Ảnh lỗi có cảnh báo OCR bổ sung chưa sẵn sàng. Log Tesseract chứng minh executable/ngôn ngữ sẵn sàng, không chứng minh backend bổ sung; nguyên nhân cảnh báo chưa được xác minh, không kết luận cần cài lại hoặc đã sửa.
4. Quyền/người review cần đối chiếu laptop 1 cùng SHA và duyệt PR. Hồ sơ này không tự chốt nghiệm thu hai máy, không merge main. Kết quả OCR ảnh thật và giới hạn phải sửa tay ở báo cáo gốc vẫn có hiệu lực.

## Nguồn và tính toàn vẹn

ZIP nhận: Trung-manual-20261027-221649.zip. 16 file ZIP được giữ nguyên byte; 17 ảnh bổ sung giữ nguyên byte. [SHA256SUMS.txt](evidence/manual-supplement-20261027/SHA256SUMS.txt) chứa hash của 33 file này. Minh chứng đợt trước không bị thay thế.

SHA-256 ZIP: `80bfb96683a71c4ca538046af7c8fccd5d227d90582ea17a2cad96b3dadd4710`.
