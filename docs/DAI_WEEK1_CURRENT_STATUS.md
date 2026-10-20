# Bàn giao & đối chiếu tiến độ tuần 1 — Văn Đại
**Cập nhật:** 20/10/2026. **Trạng thái:** Code delivered; acceptance pending (v0.1 chưa nghiệm thu toàn nhóm).

## Kiểm chứng nguồn
- Báo cáo review mà nhóm vừa gửi dẫn PR #4 SHA `982e619` (cũ); nhánh OCR hiện là commit `31641cd1f61317b9dc662ad10bd9d6ca668f002c`. Không sử dụng báo cáo/bảng số của commit cũ làm kết quả của HEAD mới.
- PR #4 vẫn Draft, base `feat/quyen-week1-data`, chưa merge main. Quyền đã gửi review trạng thái COMMENT, không phải APPROVE.
- `docs/DAI_OCR_WEEK1_RESULTS.md` là **snapshot lịch sử** cho lần chạy 5 ảnh SROIE ở commit cũ và parser cũ; không cập nhật âm thầm số liệu cũ.
- [Java Actions cho head 31641cd1](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/39423620843): **PASS 42 kiểm tra OCR, 23 kiểm tra text bố cục, 30 kiểm tra parser từ ảnh người dùng, 20 kiểm tra danh mục, cùng kiểm tra hợp đồng model**.
- [OCR image benchmark CI](https://github.com/NeyuQ3306/expense-tracker-oop/actions/workflows/dai-ocr-benchmark.yml): thử 5 ảnh quét Malaysia SROIE, không thể coi là kiểm thử độ chính xác VND Việt Nam hoặc đầu-cuối trên Windows.

## Phạm vi nhiệm vụ tuần 1 của Đại theo docs/ROADMAP.md
| Yêu cầu | Bằng chứng và trạng thái |
| --- | --- |
| Cài, gọi Tesseract độc lập | **Đã có code, CI và hướng dẫn**; Tesseract CLI làm việc trên Linux runner. Chưa chứng minh chạy trên Windows máy Đại |
| Thử ít nhất 5 ảnh rõ, có output và danh sách lỗi | **Đã thử 5 ảnh SROIE** qua CI (Malaysia, chữ eng), có log và artifact; thêm 1 ảnh hóa đơn Việt Nam do người dùng cung cấp được chạy Tesseract riêng. Không suy ra độ chính xác VND trên 5 SROIE |
| Tách ngày, tổng tiền, thử từng món | **Có parser, cảnh báo và test**. Trên 1 ảnh Việt Nam nhận ra ngày 13/11/2011, 9 dòng số lượng/tiền, tổng 537.000 VND từ nhãn TIEN MAT khi khớp tổng món. OCR vẫn sai một số chữ món |
| Phân loại từ khóa | **Đã cải thiện và test** 20 ca danh mục, dùng đúng các nhãn trong categories.txt: Food, Transportation, Entertainment, Shopping, Bills, Healthcare, Education, Other. Gợi ý, không phải phân loại chắc chắn |
| Chuẩn bị 10–15 ảnh có ẩn dữ liệu riêng | **CHƯA ĐẠT/CHƯA CÓ BẰNG CHỨNG**: có 5 ảnh SROIE từ nguồn ngoài (bộ nguồn đã làm mờ một số thông tin) và 1 ảnh Việt Nam user gửi; chưa có manifest 10–15 ảnh độc lập đã che/kiểm tra privacy, không khai khống |
| Review PR | Quyền đã COMMENT review PR #4. Đại đã COMMENT review phần hợp đồng PR #1, xem link GitHub; chưa có APPROVE và chưa merge |
| Cùng SHA chạy trên 3 máy | **CHƯA ĐẠT**: bản ghép PR #5 tại `722903e87c7de8dee5cf4e1923cc80cf5e36034c` cũ hơn OCR hiện tại. Không thể lấy kết quả máy Quyền ở SHA đó chứng minh OCR head mới trên máy Đại/Trung |

### Bằng chứng ảnh đầu tiên
- [Báo cáo chi tiết ảnh Việt Nam đầu tiên](DAI_OCR_VIETNAM_RECEIPT_01.md).
- [Bản text OCR đã ẩn thông tin](../tests/fixtures/receipt-thien-tan-psm4-redacted.txt), [test parser](../tests/ReceiptOcrPhotoTest.java). Không commit ảnh gốc.
- Giữ chính xác tên món theo OCR; người dùng vẫn cần sửa. Không tự lưu nếu trường thiếu hoặc tổng lệch.
- Không dùng kết quả test text giả lập làm bằng chứng chất lượng nhận dạng từ ảnh.

## Mở blocker đúng vai
1. **Đại:** Bổ sung 4–9 ảnh để bộ ảnh đạt ít nhất 10–15 ảnh (không tính một ảnh nhiều lần), rà soát thông tin nhạy cảm trước khi chia sẻ; lưu bảng ảnh/loại hóa đơn/nguồn, expected/actual, lỗi. Demo trên Windows Đại và nộp JDK, tesseract --version, --list-langs, log và video/ảnh kết quả.
2. **Quyền + Trung:** Xác nhận chính sách VAT/phí/giảm giá, rà soát PR #4 và nghiệm thu module; không tự gán APPROVED.
3. **Nhóm:** Chốt 1 SHA tích hợp **mới có các sửa mới của OCR** (không dùng `722903e` để tuyên bố đã chứa commit `31641cd1`), chạy tại ba máy và lưu kết quả riêng mỗi người. Luồng OCR → GUI → lưu CSV là mục tiêu tuần 2, không phải blocker riêng làm hỏng UI mẫu tuần 1.
4. **Quyền:** Gộp chứng cứ; chỉ ký v0.1 khi các điều kiện nghiệm thu v0.1 đều đạt.

**Không nhận v0.1 là đã nghiệm thu chỉ vì GitHub Actions PASS.**
