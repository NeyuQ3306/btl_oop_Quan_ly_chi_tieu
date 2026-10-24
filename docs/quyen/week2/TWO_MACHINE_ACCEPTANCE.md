# Nghiệm thu tuần 2 trên hai máy

Quyết định thống nhất ngày 24/10/2026. Tài liệu này quy định phân công và cách ghi minh chứng cho đợt nghiệm thu chung.

## Phân công

| Người | Trách nhiệm |
| --- | --- |
| Minh Quyền — máy 1 | Điều phối bản tích hợp và SHA chung; chạy toàn bộ kiểm thử tự động và luồng thủ công; chú trọng CSV, tổng tiền, lưu lặp và mở lại. Tổng hợp kết quả hai máy. |
| Trọng Trung — máy 2 | Chạy cùng bộ kiểm thử và toàn bộ luồng thủ công trên laptop của Trung; chú trọng chọn ảnh, sửa/thêm/xóa món, lịch sử, thống kê, tiếng Việt và bố cục theo DPI máy. |
| Văn Đại | Cung cấp ảnh thử được phép chia sẻ và đáp án đã đối chiếu; ghi cấu hình OCR, kết quả trước sửa tay, lỗi và mức sửa tay; hỗ trợ xử lý lỗi OCR trên hai máy. |

Cả hai máy đều phải thử đầu-cuối; phần chú trọng không thay thế các bước còn lại. Hai job CI không được tính là hai laptop của nhóm.

## Bản chung trước khi chạy

- Quyền tích hợp các thay đổi đã review của PR #6 và #7 vào PR #8, kiểm tra CI bản tích hợp rồi công bố **SHA đầy đủ** dùng chung.
- Tại lúc lập phân công, bản code nền là d47560998067d6b87d94f54cb52d948b12a3b201; các cập nhật Trung aacf1862ed371abf25e6124608b4d1cfc3c67c7f và Đại 094f724e2c36ff73b7813a5e0ac26ae98e73cab2 chưa được ghép vào bản này. Không dùng việc cập nhật tài liệu để coi là đã tích hợp code.
- **SHA nghiệm thu chung: CHƯA CHỐT.** Chỉ điền sau tích hợp và kiểm tra. Hai người checkout đúng SHA đó, không mỗi người chạy HEAD nhánh riêng.
- Dùng bản sao repo dành cho kiểm thử, dữ liệu mẫu riêng trên từng máy. Sao lưu dữ liệu đang dùng; không xóa hoặc ghi đè CSV cá nhân để chuẩn bị ca thử.
- Nếu code thay đổi sau nghiệm thu, ghi SHA mới và xác định các ca cần chạy lại; không gắn kết quả cũ cho code mới.

## Môi trường và kiểm thử tự động

Dùng JDK 21, JavaFX SDK 21 đúng kiến trúc Windows và Tesseract có eng/vie. Đặt JAVA_HOME, JAVAFX_LIB, TESSERACT_CMD theo máy, không ghi cứng đường dẫn vào source. Ghi phiên bản JavaFX từ SDK đã cài.

Sau khi chuyển sang SHA chung, chạy trong PowerShell ở gốc repo:

```powershell
git rev-parse HEAD
git status --short
& "$env:JAVA_HOME\bin\java.exe" -version
& "$env:JAVA_HOME\bin\javac.exe" -version
Test-Path "$env:JAVAFX_LIB\javafx.controls.jar"
& $env:TESSERACT_CMD --version
& $env:TESSERACT_CMD --list-langs
.\tests\run-quyen-week2.cmd
```

Lưu đầu ra đầy đủ, mã thoát runner và **tất cả thư mục evidence được in ra**, không chỉ dòng PASS cuối. Không tương tác với cửa sổ khi bộ tự động đang chạy. Ghi mọi thay đổi local; source/tests/script phải khớp SHA chung. Không cố định số assertions theo log cũ vì bộ kiểm thử có thể thay đổi sau tích hợp.

## Luồng thủ công — thực hiện trên cả hai máy

Mở app bằng run-team.cmd trong bản sao dành cho kiểm thử; ghi dữ liệu ban đầu để đối chiếu phần tăng thêm.

1. Dùng FileChooser chọn cùng ảnh hóa đơn thật do Đại cung cấp; chụp kết quả OCR **trước sửa**, đối chiếu đáp án. Ghi trường thiếu/sai, số món đúng và các chỉnh sửa cần thiết. OCR chưa đúng vẫn phải được báo trung thực.
2. Sửa cửa hàng, ngày, tên món, số lượng, thành tiền và danh mục; thử thêm/xóa món. Chụp form sau sửa, trước lưu để có bằng chứng các trường không hiện hết trong lịch sử.
3. Thử tổng món lệch tổng hóa đơn: ứng dụng phải chặn lưu. Sửa theo đáp án đã xác minh; không bịa giá để cân tổng.
4. Dùng thêm ca dữ liệu mẫu hai danh mục: món 1 SL=0.5, thành tiền 55000, Ăn uống; món 2 thành tiền 15000, Học tập; tổng 70000. Xác nhận không nhân lại thành tiền với SL, không lưu thêm dòng tổng bill. Ghi rõ đây là ca mẫu, không phải đo độ chính xác ảnh thật.
5. Xác nhận lưu và thử thao tác lưu lặp trong cùng yêu cầu khi UI cho phép. Đối chiếu số dòng, tổng chung và từng danh mục không tăng lần hai. Ca mất phản hồi sau ghi CSV/retry được kiểm tra bởi runner; không suy rộng thành chống nhập lại cùng ảnh với ID mới.
6. Mở lịch sử và thống kê, bỏ bộ lọc không liên quan; đối chiếu số dòng và tổng với dữ liệu ban đầu. Chụp giao diện tiếng Việt, kiểm tra không có chữ chồng ở kích thước/DPI đã ghi.
7. Đóng hẳn app, mở lại bằng run-team.cmd; đối chiếu số dòng, tổng và danh mục không đổi. Ghi rõ đã khởi động tiến trình mới, kèm ảnh sau mở lại.
8. Thử hủy chọn ảnh và ảnh lỗi/không đọc được; ghi thông báo và xác nhận vẫn nhập/sửa thủ công được, dữ liệu đã lưu không mất.

Ảnh thật và ca mẫu có mục đích riêng. PASS luồng sửa rồi lưu không đồng nghĩa OCR tự nhận đúng. VAT/phí/giảm giá chưa tự phân bổ; ghi giới hạn nếu gặp.

## Biên bản cho từng máy

Mỗi người sao chép mẫu dưới đây vào thư mục evidence của mình, kèm log và ảnh có tên rõ bước. Chỉ đưa dữ liệu thử/ảnh đã xử lý thông tin riêng vào repo.

| Trường | Nội dung cần điền |
| --- | --- |
| Người / máy | Quyền — máy 1 hoặc Trung — máy 2 |
| Ngày giờ chạy | Chưa ghi |
| SHA đầy đủ / git status | Chưa ghi |
| Windows / DPI / kích thước cửa sổ | Chưa ghi |
| JDK / JavaFX / Tesseract / ngôn ngữ / cấu hình OCR | Chưa ghi |
| Ảnh đầu vào / đáp án / dữ liệu ban đầu | Chưa ghi |
| Runner / mã thoát / log / các thư mục evidence | Chưa chạy đợt chung |
| Bước thủ công 1–8 | Ghi từng bước: đạt/chưa đạt/chưa chạy và đường dẫn minh chứng |
| Dòng / tổng / từng danh mục trước lưu, sau lưu, sau mở lại | Chưa ghi |
| Lỗi / PR sửa / SHA và kết quả chạy lại | Chưa ghi |
| Người đối chiếu / kết luận | Chờ review |

| Máy | Trạng thái đợt chung |
| --- | --- |
| Quyền — máy 1 | Chờ SHA chung và biên bản trên SHA đó |
| Trung — máy 2 | Chờ SHA chung và biên bản trên SHA đó |

Log laptop Quyền ở 1c8a422, CI ở d475609 và ảnh Trung đã bàn giao là minh chứng các lần trước; không tự chuyển thành PASS cho đợt chung mới. Chỉ kết luận đạt khi đủ hai biên bản cùng SHA, kiểm thử tự động và thao tác thủ công có bằng chứng, lỗi ảnh hưởng dữ liệu đã xử lý và có review.

## Word, slide và ảnh giao diện

Theo quyết định của Quyền: **chỉ hoàn thiện Word và slide bản cuối sau khi app hoàn thiện chức năng và giao diện**, rồi chụp lại ảnh từ bản cuối để đồng bộ nội dung, demo và source.

Hiện chỉ giữ bản nháp, ghi chú kỹ thuật, kết quả kiểm thử và nội dung bàn giao làm nguồn. Không yêu cầu thành viên làm lại Word/slide mỗi lần sửa UI; ảnh nghiệm thu vẫn cần lưu ngay để truy vết.

Tách hai mốc: nghiệm thu kỹ thuật app (code, CI, hai máy, ảnh thật và review) và hoàn thiện hồ sơ nộp (Word, slide, ảnh/demo khớp bản cuối). Chưa có Word/slide cuối không ngăn chạy kiểm thử kỹ thuật; chỉ gọi bộ nộp hoàn chỉnh sau khi hoàn tất hồ sơ. PR #8 tiếp tục Draft cho đến khi đủ điều kiện kỹ thuật và được chốt; phân công này không phải xác nhận hoàn thành tuần 2.
