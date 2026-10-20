# QUY TẮC LÀM VIỆC NHÓM — QUẢN LÝ CHI TIÊU

Thành viên: Minh Quyền · Trọng Trung · Văn Đại
Phiên bản: 1.0 — 06/10/2026
Mục tiêu: bản nộp cuối tuần 2; tuần 3 cải thiện và dự phòng. Quy tắc giảm conflict, không bảo đảm loại bỏ mọi conflict.

## 1. Nguồn gốc và phạm vi
- Nguồn: https://github.com/Amarjeet06/finance-tracker
- Commit khảo sát: 6805e9e0cffc86e9d915d818d7af9268e48da7b0.
- Giữ LICENSE MIT và bản README gốc tại docs/README_UPSTREAM.md; README.md là hướng dẫn tiếng Việt, ghi rõ phần kế thừa và phần nhóm phát triển.
- Giữ JavaFX, CSV/TXT; không tự ý đổi sang Spring Boot, CSDL hoặc thêm LLM.
- Chưa coi source gốc là đã kiểm thử: cả nhóm phải build/chạy trên máy Windows ngay ngày 1.

## 2. Người phụ trách file
| Phạm vi/file hiện có | Người phụ trách |
|---|---|
| src/Writing.java, src/CSVReader.java; model và lớp lưu dữ liệu mới | Minh Quyền |
| src/MainMenuWindow.java, AddEntryWindow.java, AddCategoryWindow.java, MyCategoriesWindow.java | Trọng Trung |
| src/TransactionHistory.java, FinancialReport.java, SetSavingsGoal.java, MyAlertsWindow.java, AlertError.java | Trọng Trung |
| ReceiptExtractor, TesseractReceiptExtractor, KeywordClassifier và module OCR mới | Văn Đại |
| Màn hình xem/sửa hóa đơn mới | Trọng Trung |
| Hợp đồng ReceiptDraft, ReceiptItemDraft; định dạng file; build và cấu hình chung | Minh Quyền điều phối, cả 3 thống nhất trước khi sửa |
| src/legacy/** | Không sửa trong giai đoạn đầu; chỉ thay đổi khi có lý do đã thống nhất |
| Báo cáo Word chính | Minh Quyền ghép; hai bạn gửi nội dung riêng |

Tên class OCR/model mới là thiết kế dự kiến, chưa có trong source gốc. Không di chuyển hàng loạt file/package trong tuần 1. Muốn sửa file người khác phụ trách: báo trong issue/nhóm, nêu file và mục đích, chờ thống nhất người sửa. Quyền phụ trách là trách nhiệm review, không cấm hỗ trợ nhau.

## 3. Nhánh và pull request
- main là bản chạy được. Mỗi nhiệm vụ dùng một nhánh ngắn; không cần develop.
- Tên nhánh: feat/quyen-receipt-storage, feat/trung-receipt-ui, feat/dai-ocr; fix/<ten>-<loi>, docs/<ten>-<noi-dung>.
- Một người làm chính mỗi nhánh. Không làm chung một nhánh nếu chưa phối hợp rõ.
- Không push trực tiếp vào main sau khi hoàn tất khởi tạo.
- Mỗi PR chỉ một mục tiêu; không trộn đổi giao diện, đổi dữ liệu và format toàn bộ dự án.
- Cần ít nhất 1 người khác review; Minh Quyền điều phối merge. PR của Quyền phải được Trung hoặc Đại review.
- PR liên quan hợp đồng dữ liệu cần review từ người sử dụng hợp đồng đó.
- Merge tuần tự. PR sau cập nhật main sau khi PR trước đã merge. Squash merge nếu nhóm thống nhất, sau đó tạo nhánh mới từ main.
- Không force-push, không reset --hard để xử lý conflict, không ghi đè lịch sử main.
- Bảo vệ nhánh/CODEOWNERS chỉ có hiệu lực sau khi cấu hình GitHub thực tế; file quy tắc không tự bật các thiết lập đó.

## 4. Quy trình Git mỗi nhiệm vụ (PowerShell/Git Bash)
Bắt đầu khi working tree sạch; thay tên nhánh ví dụ bằng tên nhiệm vụ của bạn.
```sh
git switch main
git pull --ff-only origin main
git switch -c feat/trung-receipt-ui
```
Sau khi sửa và tự chạy:
```sh
git status
git diff
# Thêm đúng file đã sửa, tránh git add . khi có dữ liệu riêng
git add src/MainMenuWindow.java
git commit -m "feat(ui): add receipt import entry"
git push -u origin feat/trung-receipt-ui
```
Mở PR vào main, điền mẫu, nhờ 1 người review. Trước khi merge, commit công việc đang làm rồi cập nhật:
```sh
git fetch origin
git merge origin/main
```
Nếu conflict: đọc từng đoạn <<<<<<< / ======= / >>>>>>>, trao đổi với tác giả còn lại, sửa nội dung đúng; không chọn toàn bộ ours/theirs chỉ để hết báo đỏ. Sau đó git add từng file, git commit, chạy lại và git push. Nếu chưa biết xử lý, dùng git merge --abort để trở về trước lần merge rồi nhờ hỗ trợ; không xóa file hoặc force-push.
Sau khi PR đã merge: git switch main; git pull --ff-only origin main; tạo nhánh mới cho việc tiếp theo. Không tiếp tục làm trên nhánh PR đã squash.

## 5. Hợp đồng giữa ba module — chốt cuối ngày 2
- Văn Đại: extract(imagePath) trả ReceiptDraft, không ghi CSV và không cập nhật giao diện trực tiếp.
- Trọng Trung: hiển thị ReceiptDraft, cho sửa ngày/cửa hàng/từng món/tiền/danh mục; chỉ gọi lưu sau xác nhận.
- Minh Quyền: kiểm tra và lưu bản đã xác nhận; trả kết quả thành công hoặc lỗi rõ ràng.
- Trường dự kiến: merchant, purchaseDate, totalVnd, items, warnings; item gồm name, quantity, lineAmountVnd, category. Chốt kiểu dữ liệu, giá trị thiếu và chữ ký thật trước khi cùng code.
- Không tự đổi field, constructor hoặc định dạng CSV. Đề xuất trong issue, cập nhật tài liệu và các bên cùng review.
- Chưa biết dữ liệu: để thiếu/cảnh báo, không bịa tổng tiền hoặc ngày.
- Bản đầu dùng VND nguyên (long) trong code mới; khi đi qua code gốc dùng double phải kiểm tra/chuyển đổi tập trung. Không đổi đại trà một phía.
- Không ghi tổng hóa đơn thành khoản chi rồi lại ghi thêm từng món. Tổng chi chỉ cộng các khoản đã phân bổ đúng một lần.
- Lệch tổng, số âm hoặc định dạng sai: yêu cầu sửa/xác nhận trước khi lưu. Bấm lưu hai lần không được nhân đôi dữ liệu.
- Tránh ghi được nửa hóa đơn: xây dựng bản ghi đầy đủ trước, có cơ chế ghi an toàn và báo lỗi.

## 6. Lưu dữ liệu và chạy chương trình
- Chạy từ thư mục gốc repo bằng run-team.cmd để đường dẫn tương đối nhất quán.
- Không dùng CSV/TXT thật làm file cộng tác Git; mỗi người giữ dữ liệu chạy riêng.
- categories.txt gốc là dữ liệu mẫu chung. Minh Quyền duyệt thay đổi; không commit danh mục phát sinh khi thử app nếu không có chủ đích.
- Dữ liệu test chung để tests/fixtures/, đã ẩn thông tin cá nhân; không dùng dữ liệu ngân hàng thật.
- CSV phải xử lý dấu phẩy, dấu nháy, Unicode và xuống dòng; không dùng split(",") cho mọi trường hợp. Chốt giải pháp đọc/ghi đồng bộ.
- Không commit .idea/, *.iml, *.class, build/, out/, reports/, ảnh hóa đơn riêng, .env, token/API key hoặc đường dẫn tuyệt đối của máy.
- Không xóa các JAR lib/ đang có trước khi thống nhất cách build thay thế. .gitignore không tự bỏ theo dõi file đã commit; việc untrack cần PR riêng.
- Dùng UTF-8 và 4 dấu cách cho code mới; không format toàn bộ file người khác trong PR chức năng.

## 7. Checklist hoàn thành
- Chạy đúng chức năng bằng thao tác cụ thể; không chỉ kiểm tra hết lỗi biên dịch.
- Đóng/mở app, dữ liệu vẫn còn; tổng tiền và biểu đồ không bị tăng trùng.
- Thử tiếng Việt, ghi chú có dấu phẩy/nháy; số tiền sai; OCR lỗi/thiếu thông tin.
- OCR chạy nền để tránh treo giao diện; báo lỗi và cho phép nhập tay.
- PR ghi cách kiểm tra, ảnh UI nếu có, thay đổi dữ liệu và hạn chế còn lại.
- Không merge nếu chức năng đang làm hỏng nhập tay, lịch sử hoặc lưu dữ liệu.

## 8. Nhịp làm việc và báo cáo
- Mỗi ngày báo ngắn: đã xong / việc tiếp theo / đang vướng; vướng quá nửa ngày thì báo ngay.
- Ghép code ít nhất mỗi 1–2 ngày; không để cuối tuần mới ghép.
- Cuối tuần 1: bản quản lý chi tiêu + UI hóa đơn mẫu; cuối tuần 2: bản có thể nộp; cuối tuần 3: bản cải thiện.
- Mỗi người viết báo cáo phần mình trong file riêng hoặc Markdown. Minh Quyền ghép file Word chính; không sửa đồng thời file .docx vì Git không merge nội dung Word thuận tiện.
- Ngày 10 đánh giá OCR: chưa ổn thì giới hạn bố cục hỗ trợ, cho sửa/thêm món thủ công. Sau ngày 11 chỉ sửa lỗi và hoàn thiện tài liệu để bảo đảm bản nộp tuần 2.
