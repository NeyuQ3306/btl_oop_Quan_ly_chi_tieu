# Nghiệm thu tuần 1 — cập nhật cuối 22/10/2026

Các mục thiếu log và đối chiếu demo trong bản review đầu ngày đã được giải quyết. Xem [biên bản chốt](WEEK1_ACCEPTANCE_20261022.md) và [bảng demo Đại](../dai/evidence/week1-20261022/DOI_CHIEU_ANH_DEMO.md). Log cũ giữ đúng SHA; OCR thực tế chưa đạt vẫn được ghi nhận cho tuần 2.

---

## Bản review đầu ngày — lịch sử, không phải danh sách việc hiện tại

# Đối chiếu nghiệm thu tuần 1 — 22/10/2026

## Kết luận
Chưa ký chốt v0.1 và chưa merge main. Đại đã bổ sung báo cáo laptop và rà soát bộ ảnh; không còn đúng khi ghi “chưa có log laptop/chưa xem lại ảnh mới”. Tuy nhiên hồ sơ trên repo hiện là bản chép log và tóm tắt môi trường, chưa có đầy đủ hai thư mục log gốc để đối chiếu độc lập; bảng đối chiếu ảnh thật chưa có merchant và từng món. Không gán PASS cho các mục chưa được chứng minh.

## Các nguồn đã đối chiếu
- Bản ứng dụng chung đã kiểm thử: `6337fd7272bcc9ff202ec7e1a8c4f32cc39314f1`. Báo cáo này chỉ sửa tài liệu, không thay phạm vi SHA của các log.
- [Đại: hồ sơ tại commit 4b78d21](https://github.com/NeyuQ3306/expense-tracker-oop/tree/4b78d21a39eb7350b84d5d021ff25012556b9bbf/docs/dai/evidence/week1-20261021).
- [Trung: laptop và thủ công](https://github.com/NeyuQ3306/expense-tracker-oop/blob/feat/trung-week1-ui/docs/trung/evidence/windows-6337fd7-20261020/README.md).
- Quyền xác nhận trong hội thoại đã đạt các bước được hướng dẫn tại 6337fd7. Đây là xác nhận do thành viên cung cấp, không phải lần chạy mới của trợ lý.
- Trung và Đại đã APPROVED PR #1/#5; không gọi các review COMMENT cũ là phê duyệt.
- [Run SROIE15 39555293324](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/39555293324): API xác nhận completed/success, SHA `8b75ed1526a98e692074e821efbf316ceb82ad5b`, artifact `12325266541` còn hạn.

## Bằng chứng Đại đã nộp
| Hạng mục | Kết quả và phạm vi |
| --- | --- |
| Laptop tại SHA chung | Theo log chép và tóm tắt môi trường: JDK 21.0.12.1, JavaFX 21.0.2, Windows, 283 assertions PASS; model contract và JVM restart PASS |
| Hai thư mục gốc | Tóm tắt ghi 01-trung-windows-21660-25015 và 02-quyen-contract-1439-30957, cùng SHA256 log/ZIP gốc; repo chỉ có log chép, chưa có environment/compile log đầy đủ của hai thư mục |
| Tesseract ảnh thật | 5.5.3, vie/eng; 1 ảnh; ngày 2015-11-04 đúng; total null so với 435000 VND; 1/6 món; 2 warnings. Script chạy thành công không chứng minh độ chính xác |
| SROIE mới | Nhật ký bàn giao xác nhận đã xem 15/15 ảnh, hash khớp 15/15, kiểm tra kỹ lại 001/002/004/007/009/011 |
| Manifest | Kiểm tra cấu trúc trong lần review này: 15 ID duy nhất 000–014, 15 hash SHA256 hợp lệ, 15 dòng ghi đã rà soát; OCR thô 8/15 ngày và 11/15 tổng RM |
| Giới hạn | Malaysia/RM không suy thành độ chính xác VND; không dùng lại số 13/15 ngày của artifact cũ; giữ ảnh trong artifact riêng |

Trợ lý đã đọc hồ sơ, đối chiếu API workflow và kiểm tra cấu trúc manifest. Không trực tiếp mở laptop Đại, không tải ZIP gốc của Đại, không tự tái xác nhận hash từng PNG hoặc tuyên bố đã xem ảnh thay thành viên. Không chạy lại Java/Windows trong lần review này: môi trường hiện có Java17 runtime, không có javac; không sửa mã ứng dụng nên không phát sinh kết quả kiểm thử ứng dụng mới.

## Việc Đại cần bổ sung để kết thúc đối chiếu
1. Cung cấp riêng cho nhóm hai thư mục log gốc (hoặc bản đã lược dữ liệu riêng có ghi rõ phần lược): environment, compile, ui/contract logs, đúng SHA 6337fd7. Không cần chạy lại 283 test nếu vẫn giữ log gốc. SHA256 ghi trong tóm tắt chỉ là tham chiếu, không thay file nguồn để đối chiếu.
2. Bổ sung bảng ảnh demo: merchant, ngày, tổng, từng món với giá trị đúng / OCR thực tế / đúng-sai hoặc chưa đánh giá. Hồ sơ hiện xác nhận được ngày, tổng thiếu và số món; không chứa tên/giá từng món hoặc merchant để trợ lý hoàn thiện trung thực. Không cần OCR hoàn hảo ở tuần 1; ghi rõ lỗi là đủ. Không đưa ảnh gốc/thông tin cá nhân lên Git.

Không đặt ngưỡng OCR hoàn hảo làm điều kiện tuần 1. Cải thiện parser, phân loại và nối nút chọn ảnh GUI thuộc tuần 2 theo docs/ROADMAP.md.

## Lộ trình tích hợp sau khi đủ minh chứng
- PR #5 là đường tích hợp duy nhất vào main; giữ merge commit, không squash/rebase hay force push.
- Bản #5 đã chứa OCR tới 1174cc1; so sánh với #4 HEAD 4b78d21 có thêm 8 commit, không đổi src Java: privacy script, workflow, tài liệu/minh chứng và bỏ pipeline 5 ảnh cũ.
- Ghép hậu duệ mới của #4 và tài liệu/minh chứng mới của Trung vào nhánh #5 bằng merge thật, xử lý từng xung đột, giữ source đã nghiệm thu.
- Kiểm tra diff source với 6337fd7; nếu source/test chạy thay đổi thì kiểm thử lại phù hợp trước khi chốt.
- Sau đủ minh chứng và kiểm tra: merge #5 một lần. Không merge tiếp #1/#4 như các bộ tính năng độc lập; đối chiếu ancestry rồi xử lý PR thành phần.
