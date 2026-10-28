# Đối chiếu nghiệm thu hai laptop — 28/10/2026

## Kết luận
Đã kiểm tra ZIP máy Quyền, đối chiếu hồ sơ máy Trung và lịch sử code. Hồ sơ kỹ thuật đã sẵn sàng nhận review chốt tuần 2 trong phạm vi 3 ảnh chính + 1 dự phòng, OCR hỗ trợ sửa tay. Chưa merge main; PR #8 giữ Draft đến quyết định chốt và review độc lập. Không ký thay Trung/Đại hoặc coi CI là laptop.

## Phiên bản và ngoại lệ SHA
- Quyền: c32120e9482580fa9b67a94cfb20569dfc9dc7e2.
- Trung: b3d8af893866698f485e814d4475c8c4f0df6b7b.
- So sánh hai mốc: src/, tests Java, launcher và workflow không thay đổi; ngoài docs chỉ có tests/run-demo4-windows.ps1 sửa thu java -version bằng Start-Process. Không tuyên bố hai HEAD giống hệt. Chấp nhận đối chiếu code app/test tương đương cho đợt này; nếu nhóm yêu cầu literal SHA giống nhau, cần quyết định riêng, không gán log cũ cho SHA mới.
- Quyền đã chạy toàn runner đo ảnh sau vá trên Windows PowerShell 5.1 exit 0, đủ bốn ảnh/COMPLETE. Trung đo qua workaround và chỉ smoke bước thu phiên bản sau vá; giữ đúng khác biệt.
- PR #13 parser/classifier/OCR mới chưa thuộc bản nghiệm thu, không nhập chung các số đo 8/19.

## Đối chiếu hai máy
| Nội dung | Quyền máy 1 | Trung máy 2 |
| --- | --- | --- |
| Ngày | 28/10/2026 | 27/10/2026 |
| Tự động | 521 checks, model contract/JVM restart, exit 0 | 521 checks, model contract/JVM restart, exit 0 |
| Màn hình | 2560×1600, 150% | 1920×1080, 125% |
| JDK/JavaFX | Oracle 21.0.11 / 21.0.12 | Temurin 21.0.12 / 21.0.12 |
| OCR demo trước sửa | ngày/tổng 4/4; cửa hàng 2/4; món đủ trường 4/6 | cùng tỷ lệ |
| Thời gian bốn ảnh | 26,221–35,745 giây | 19,124–41,107 giây |
| Dữ liệu cuối | 7 dòng / 134400; Food119400 Education15000 | 10 dòng / 157400; Food136400 Education15000 Other6000 |
| Restart | ảnh trước/sau và Quyền xác nhận đóng toàn bộ rồi chạy launcher mới | chuỗi launcher/history, xác nhận người chạy trong hồ sơ |
| Hủy/ảnh lỗi | có dữ liệu trước/sau, sửa tiếp; CSV không đổi | ảnh, CSV/hash, kết quả trong MANUAL_RESULTS |
| Thêm/xóa | ảnh có món tạm và trạng thái hai món; thao tác theo chuỗi hướng dẫn | xóa được ghi nhận theo xác nhận người chạy; không suy từ timestamp |

Quyền bắt đầu từ UI trống (0 giao dịch); ZIP không có before.csv riêng. Ba ảnh chính sau sửa tăng đúng 5 dòng/64400; ca mẫu 2 danh mục tăng 2 dòng/70000. SL6 lưu Amount26400; SL0.5 lưu Amount55000, SL3 lưu Amount15000. CSV bảo toàn Unicode/phẩy/nháy, có 4 ReceiptId cho 4 hóa đơn, không thêm dòng tổng bill. after-save.csv, after-final.csv và spendings-final.csv cùng SHA256 774fff0c61b3e3516dfd734b3ca5036e7943d515df6acd995188a0cf9d3f91b3.
Trung có thêm một hóa đơn MINISTOP nhập lại với ID khác ở phiên đầu, đã giải thích và giữ nguyên. Không dùng chênh lệch hai tổng để kết luận sai dữ liệu; chưa có chống nhập lại cùng ảnh bằng ID mới.
Khóa form sau lưu được quan sát ở các ảnh lưu; cơ chế retry mất phản hồi được kiểm tra tự động, không gọi ảnh khóa form là mô phỏng mọi tình huống retry.

## Nguồn
- [Máy Quyền](evidence/machine1-final-20261028/README.md): 90 tệp nguyên byte chọn từ ZIP; gồm 39 ảnh thao tác. Không đưa class, sources.txt hay transcript PowerShell đầy đủ lên Git; ZIP giữ nguyên.
- ZIP machine1-final-20261028-104037.zip: SHA256 95093ff90d94128515fef6d5646baa630aef1a708fab676b6f8f4c092ba6c145, CRC hợp lệ, 434 entries.
- [Máy Trung](../../trung/week2/MACHINE2_FINAL_20261027.md), [bổ sung thủ công](../../trung/week2/MANUAL_RESULTS_20261027.md); đã ghép qua PR #14.
- Bộ 4 ảnh chọn có chủ đích; giữ báo cáo 12 ảnh phát triển riêng. Chưa có đánh giá holdout; không ghi độ đúng phổ quát.

## Giới hạn còn biết
Cảnh báo Hako/tổng, VAT Co.op có thể còn sau người dùng đã sửa. Ảnh hỏng báo thêm “OCR bổ sung chưa sẵn sàng; chạy lại cài đặt”; đây là thông báo tổng quát, chưa có chẩn đoán exit/stderr của backend bổ sung. Không suy ra model bị hỏng hoặc cần cài lại. Máy thật xác nhận lỗi không xóa bản nháp và vẫn nhập được; báo cáo ảnh thật đã chạy với supplemental=True. OCR tên cửa hàng/món còn cần đối chiếu tay. VAT/phí/giảm giá chưa tự phân bổ.

## Công việc tiếp theo
- Quyền: kiểm tra biên bản, lấy review độc lập Trung/Đại cho PR #8 tại bản cuối, quyết định merge main; chưa cần chạy lại các ca đã đạt khi chỉ bổ sung hồ sơ.
- Trung: review bản tích hợp/phần lưu; chuẩn bị demo UI và nội dung slide sau khi app chốt. Không yêu cầu chụp lại toàn bộ hoặc chạy lại 521 checks.
- Đại: review hợp đồng OCR và giới hạn; bàn giao phần giải thích. PR #13 xử lý riêng ở giai đoạn tiếp theo; nếu tích hợp source mới thì xác định kiểm thử ảnh hưởng và SHA mới. PR #12 đính chính người nghiệm thu có phần trùng tài liệu đã sửa, cần dọn sau đối chiếu.
- Cả nhóm: sau quyết định chốt app, hoàn thiện Word/slide, lấy ảnh bản cuối, diễn tập 3 ảnh chính + 1 dự phòng, chuẩn bị sẵn model/venv.
