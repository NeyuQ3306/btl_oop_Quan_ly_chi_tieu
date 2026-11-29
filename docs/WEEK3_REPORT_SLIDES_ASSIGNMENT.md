# Phân công slide và báo cáo — tuần 3

Quyết định của Minh Quyền ngày 28/10/2026. Phân công này thay thế trách nhiệm ghép báo cáo/slide trong kế hoạch gốc: **Trọng Trung phụ trách slide và kịch bản demo; Văn Đại chủ trì biên soạn, tổng hợp báo cáo đầy đủ; Minh Quyền cung cấp và review phần dữ liệu/OOP, tích hợp, nghiệm thu và chốt bản nộp.**

## Cập nhật phân công ngày 02/11/2026 — Trung trình chiếu và demo trực tiếp

Theo quyết định mới của Minh Quyền, **Trọng Trung nhận phần chạy thử demo cuối còn chờ Quyền**, đồng thời là người **chiếu slide và trực tiếp thao tác demo khi báo cáo**. Trung luyện trọn luồng chuyển slide → mở app → chọn ảnh/OCR → đối chiếu và sửa → lưu → lịch sử/thống kê → đóng/mở lại trên máy dùng để trình bày.

- Không còn yêu cầu Quyền chạy thêm một lượt demo máy 1 riêng để chốt tuần 3. Minh chứng nghiệm thu hai laptop tuần 2 giữ nguyên người chạy, SHA và kết quả lịch sử; quyết định này không tạo thêm kết quả kiểm thử.
- Trung dùng app chốt `1d35c3fb6c8e01fc773db794862cba99b5daacf8`, ghi baseline và kết quả thực tế. Ba ảnh chính sau sửa/lưu tăng 5 dòng/64.400đ Food; chỉ khi lưu thêm dự phòng mới tăng tổng cộng 6 dòng/90.400đ Food.
- Lượt máy 2 ngày 31/10 đã có minh chứng; Trung dùng lại kết quả hợp lệ, bổ sung các mục còn thiếu và luyện trình chiếu PowerPoint/chuyển sang app trên máy báo cáo. Không cần lưu lại hóa đơn đã lưu chỉ để chụp ảnh hoặc luyện tập; dùng thư mục dữ liệu thử riêng khi cần.
- Trung đối chiếu kết quả OCR thực tế, đồng bộ slide/kịch bản/ảnh và ghi nhận buổi diễn tập trong hồ sơ PR #18. OCR còn sai phải sửa theo ảnh; kết quả CI không thay kết quả laptop.
- Quyền tiếp tục cung cấp/review phần dữ liệu/OOP, review slide/báo cáo và chốt bộ nộp; Đại tiếp tục phụ trách báo cáo và đối chiếu OCR.
- Theo quyết định ngày 31/10, nhóm chỉ demo trực tiếp, không yêu cầu video/MP4 dự phòng. Thiếu video không chặn review hoặc chốt.

Cập nhật này thay thế các phân công chạy thử demo cuối còn yêu cầu Quyền/máy 1 và tiêu chí video cũ trong tài liệu bàn giao. Chưa xác nhận Trung đã diễn tập hay bộ nộp đã được duyệt.

## Cách tổ chức nội dung chung

Kể quá trình phát triển theo tuần 1 → tuần 2 → tuần 3. Mỗi tuần trình bày theo cùng thứ tự: **mục tiêu đầu tuần → công việc/phân công → kết quả thực tế → kiểm thử và minh chứng → mục tiêu chốt tuần đạt/chưa đạt → việc chuyển tuần sau**. Phân biệt kế hoạch với kết quả đã làm; không suy ra hoàn thành từ số commit hoặc từ việc đã viết tài liệu.

| Tuần | Mục tiêu chốt để bám vào | Nội dung và bằng chứng cần đối chiếu |
| --- | --- | --- |
| 1 — nền tích hợp | Chạy được nền quản lý chi tiêu, thống nhất model/hợp đồng; đọc/ghi dữ liệu, UI hóa đơn mẫu; OCR thử riêng | Cách chạy; ReceiptDraft và luồng dữ liệu; CSV/Unicode/tổng tiền; form mẫu; kết quả thử OCR ban đầu. Đối chiếu hồ sơ tuần 1, không tự ghi tất cả máy đã đạt nếu thiếu minh chứng. |
| 2 — luồng đầu-cuối | Chọn ảnh → OCR → xem/sửa/thêm/xóa món → xác nhận → CSV → lịch sử/thống kê → mở lại; nghiệm thu hai laptop trong phạm vi đã chốt | Biên bản hai máy, SHA thực chạy và ngoại lệ tương đương source; bộ demo 3 ảnh chính + 1 dự phòng; kết quả OCR trước sửa tách khỏi kết quả lưu sau sửa. Giới hạn OCR và sửa tay được ghi trung thực. PR #8 đã merge; nghiệm thu kỹ thuật tuần 2 không đồng nghĩa hồ sơ nộp cuối đã xong. |
| 3 — hoàn thiện bản nộp | Chốt giao diện, xử lý thay đổi được duyệt, kiểm tra phần bị ảnh hưởng; đồng bộ source/ảnh/báo cáo/slide/demo | Quyền chủ trì thẩm mỹ UI, Trung review hai cấu hình DPI, Đại review OCR/cảnh báo. PR #15 đã merge sau kiểm tra giao diện; xem biên bản UI ngày 29/10 trong docs/quyen/week3. Thay đổi OCR riêng chỉ mô tả là kết quả bản cuối khi đã tích hợp và kiểm chứng. |

## Trọng Trung — slide và demo

- Chủ trì file slide; dùng mạch kể theo tuần ở trên, mỗi tuần có mục tiêu chốt và kết quả đối chiếu.
- Đề cương: bài toán/phạm vi và nhóm → nền kế thừa/phần tự phát triển → tuần 1 → tuần 2 → tuần 3 → demo → kết quả, hạn chế và hướng phát triển.
- Tập trung nội dung trình bày ngắn: sơ đồ luồng, ảnh giao diện, bảng kết quả chính; không chép nguyên các đoạn dài từ báo cáo.
- Viết kịch bản demo: chuẩn bị môi trường/dữ liệu ban đầu, ảnh được chọn, trường cần sửa, kết quả tiền/danh mục dự kiến, lưu và mở lại; có phương án đối chiếu ảnh và nhập tay khi OCR lỗi/chậm.
- Chuẩn bị dàn ý ngay; sau chốt giao diện mới thay ảnh và xuất PPTX/PDF cuối. Ghi SHA bản demo.
- Bàn giao tại `docs/trung/week3/`: nguồn slide có thể sửa, bản PDF, kịch bản demo và README trạng thái/đường dẫn/phiên bản.
- Hoàn thành khi nội dung khớp báo cáo và source, các tuần có mục tiêu chốt rõ, ảnh đúng bản cuối, nhóm chạy thử demo và Quyền review.

## Văn Đại — báo cáo đầy đủ

- Là đầu mối soạn và ghép toàn bộ báo cáo; thu nội dung dữ liệu/OOP từ Quyền và UI/demo từ Trung. Không chỉ viết riêng chương OCR.
- Dàn ý theo tiến độ:
  1. Giới thiệu bài toán, mục tiêu, phạm vi, kế hoạch ba tuần và phân công.
  2. Tuần 1: khảo sát source kế thừa, thiết lập môi trường, thiết kế model/hợp đồng, nền lưu dữ liệu và UI mẫu; kết quả/mốc chốt.
  3. Tuần 2: tích hợp OCR–UI–CSV, xử lý thiếu/sai và sửa tay, lưu lặp/tổng tiền, kiểm thử tự động và nghiệm thu hai máy; kết quả/mốc chốt và hạn chế.
  4. Tuần 3: thay đổi giao diện và các cải tiến được duyệt, lý do thay đổi, kiểm tra hồi quy tương ứng, hoàn thiện bản nộp; trạng thái mốc chốt.
  5. Tổng kết: mức đạt mục tiêu, đóng góp từng người, giới hạn và hướng phát triển.
  6. Tài liệu tham khảo và phụ lục: hướng dẫn cài/chạy, sơ đồ lớp, bảng test, liên kết PR/commit/minh chứng, dữ liệu demo và giấy phép.
- Báo cáo chi tiết hơn slide: giải thích lớp/quan hệ và áp dụng OOP thực tế; luồng dữ liệu/CSV, thuật toán OCR/parser/phân loại, cơ chế xử lý lỗi, lựa chọn thiết kế và kết quả đo. Đặt chi tiết ở tuần phát sinh, tham chiếu khi cải tiến ở tuần sau để tránh lặp.
- Tuân thủ khung mẫu bắt buộc của môn nếu có; ánh xạ nội dung theo tuần vào các mục bắt buộc thay vì bỏ chúng.
- Ghi rõ nguồn kế thừa, phần tự làm và giấy phép; kết quả OCR trước sửa, kết quả sau sửa/lưu và thời gian OCR là các loại bằng chứng khác nhau. Không gọi bộ ảnh phát triển là tập kiểm thử độc lập; không chuyển số liệu tuần 2 thành số liệu bản tuần 3.
- Bàn giao tại `docs/dai/week3/`: nguồn DOCX, PDF, README trạng thái/phiên bản và danh mục minh chứng được trích. Có thể viết dàn ý/nội dung kỹ thuật ngay; ảnh và kết luận bản cuối chờ chốt UI/source.
- Hoàn thành khi đủ nội dung ba tuần, mốc chốt có minh chứng/trạng thái, số liệu truy được SHA, sơ đồ khớp code, Trung đối chiếu UI/demo và Quyền review tổng thể.

## Minh Quyền — cung cấp, review và chốt

- Tiếp tục chủ trì giao diện theo [nhiệm vụ tuần 3](quyen/week3/TASKS.md).
- Cung cấp mô tả model/CSV, tổng tiền/lưu lặp, sơ đồ lớp phần phụ trách, tích hợp và biên bản hai máy cho Đại.
- Review cấu trúc báo cáo theo tuần, số liệu và kết luận; đối chiếu slide của Trung với báo cáo của Đại.
- Chốt SHA và giao diện sau kiểm tra; điều phối đóng gói source, tài liệu và demo. Đại là người ghép báo cáo, Trung là người ghép slide.

## Thứ tự thực hiện và theo dõi

1. Trung và Đại tạo dàn ý/bản nháp trên nhánh riêng, liên kết PR trong README bàn giao; không chờ UI để viết nội dung đã có.
2. Cả nhóm đối chiếu mục tiêu/kết quả tuần 1 và tuần 2 với tài liệu trong repo; các điểm thiếu bằng chứng ghi rõ, không ký hộ.
3. Quyền hoàn thiện UI; Trung/Đại review phần liên quan; kiểm tra thay đổi và chốt bản cuối.
4. Trung chụp ảnh và đồng bộ slide/demo; Đại cập nhật cùng bộ ảnh, SHA và kết quả vào báo cáo.
5. Review chéo, chạy thử thuyết trình, rồi Quyền chốt bộ nộp.

Trạng thái lúc giao ngày 28/10: đã phân công. Cập nhật ngày 29/10: UI của Quyền đã chốt qua PR #15; Đại đã có bản báo cáo trong PR #16, còn cần cập nhật theo bản app cuối và review; slide/demo của Trung cần bàn giao và đối chiếu theo tiêu chí trên. Xem [mốc tích hợp app và việc còn lại](quyen/week3/APP_FREEZE_20261029.md). Chưa ấn định hạn ngày cụ thể; mỗi người cập nhật đã xong/tiếp theo/vướng mắc và dự kiến bàn giao trong PR. Không tự thêm chức năng lớn để làm đẹp báo cáo.

Nguồn đối chiếu: [ROADMAP](ROADMAP.md), [biên bản tuần 2](quyen/week2/TWO_MACHINE_REVIEW_20261028.md), [PR #8 đã merge](https://github.com/NeyuQ3306/expense-tracker-oop/pull/8), [UI tuần 3 — PR #15](https://github.com/NeyuQ3306/expense-tracker-oop/pull/15).
