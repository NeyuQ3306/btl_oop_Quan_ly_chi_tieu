# Kết luận bổ sung 22/10/2026

Đã giải quyết mục thiếu ảnh và chi tiết Java bằng ZIP Quyền gửi. [Đối chiếu cuối](DOI_CHIEU_ANH_DEMO.md). Đủ nghiệm thu module/kiểm thử tuần 1, ghi nhận OCR ảnh thực tế chưa đạt. Không sửa log lịch sử, không tự chạy trên laptop Đại. Phần review cũ dưới đây là lịch sử trước khi nhận ZIP; các câu “còn thiếu ảnh” đã được thay thế.

---

# Review phần Đại tuần 1 — 22/10/2026

## Kết luận

Module OCR và bộ kiểm thử đã có bằng chứng hoạt động trong phạm vi tuần 1; đã đủ log laptop để review. Chưa thể xác nhận hoàn tất toàn bộ hai yêu cầu trong ảnh: bảng merchant/từng món của demo còn thiếu ảnh gốc và dữ liệu chi tiết. Không ký thay reviewer, không merge main.

## Phạm vi đã kiểm tra

- PR #4 tại 0c5318799688701ddd0df008581402b46e0f1bd4; PR #5 tại ea9b166c816027b909a14746b87d2cd2d6c7051b.
- Đọc extractor, parser, classifier, model/hợp đồng, các test OCR/layout/fixture và script Windows; đối chiếu tree nguồn với bản tích hợp. Các lớp OCR và model của Đại trùng blob với #5. UI của nhánh Đại cũ hơn bản tích hợp; không dùng nguyên nhánh Đại để ghi đè giao diện nhóm.
- [Java21 CI 39718713035](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/39718713035) tại 0c53187: đọc log job 119626933750, PASS 42 OCR + 23 layout + 30 parser fixture + 20 category = 115 assertions, thêm model contract. 30 fixture assertions không phải 30 ảnh.
- Đọc lại 8 log từ GitHub, so SHA256 với log gốc. 7/8 giữ nguyên byte; 1 environment chỉ che đường dẫn Tesseract như REDACTION.md. Bổ sung REPOSITORY_SHA256.json để tách hash bản repo khỏi hash nguồn.
- Manifest SROIE: 15 ID duy nhất, đếm lại 8 YES ngày/11 YES tổng RM; đã đọc nhật ký rà soát có sẵn. Lần review này không tái xem 15 PNG và không tự nhận đã chạy trên laptop.

## Đối chiếu công việc

| Hạng mục | Kết quả | Giới hạn |
| --- | --- | --- |
| Tesseract độc lập | Có implementation và demo laptop | CLI mặc định vie+eng, PSM4, 20 giây, output 2MB, ảnh 20MB |
| Hợp đồng nhóm | Giữ UUID, LocalDate, Long nullable, BigDecimal và extract(Path) | OCR không ghi CSV; người dùng xác nhận trước lưu |
| Thiếu/lỗi dữ liệu | Có null và warnings; test âm/ngoại tệ/timeout/output lớn | Chưa bảo đảm mọi bố cục OCR, các số tiền do OCR đọc sai vẫn cần đối chiếu |
| Parser/phân loại | CI PASS; có test bảng/VAT/fixture/từ khóa | Parser theo dòng; tên món xuống dòng và dấu chấm cuối số của demo chưa ổn; phân loại là gợi ý |
| Bộ ảnh | Có 15 mẫu và nhật ký/manifest | Malaysia/RM; không suy thành độ chính xác VND |
| Laptop | Đủ hai thư mục log, 283 assertions + contract + restart | Log tại 6337fd7, không phải chạy mới ở HEAD; git status có cache untracked |
| Đối chiếu demo | Ngày/tổng/số món có số liệu, sáu dòng OCR thô đã ghi | Merchant và từng món Java chưa đủ nguồn để kết luận đúng/sai |
| GUI nhập ảnh | Chưa nối Tesseract trong bản tích hợp | Thuộc tuần 2; không nhầm đây là việc OCR độc lập tuần 1 còn chưa làm |

## Sửa trong lần review này

1. Cập nhật các tài liệu phần Đại còn ghi “chưa có log/chưa review ảnh mới”.
2. Làm rõ hash bản nguồn và bản repo đã che đường dẫn.
3. Thêm tùy chọn --details cho DaiOcrSummary và -IncludeDetails cho runner Windows để lần demo mới có merchant, từng món, cảnh báo và SHA256 ảnh. Mặc định tiếp tục bỏ thông tin riêng; log chi tiết chỉ lưu cục bộ, cần xem trước khi chia sẻ.
4. Thêm test định dạng đầu ra: không lộ tên ở mặc định; giữ null, số lượng thập phân và thành tiền cả dòng; escape xuống dòng/nháy. CI kiểm tra code hỗ trợ này. Không sửa src ứng dụng hoặc log kết quả cũ.

Không coi thay đổi công cụ thu log là bằng chứng đã hoàn tất đối chiếu ảnh. Cần ảnh hoadon_moi.png và dữ liệu demo chi tiết để điền những ô còn thiếu. Không cần chạy lại bộ UI 283 chỉ để nộp log đã có.
