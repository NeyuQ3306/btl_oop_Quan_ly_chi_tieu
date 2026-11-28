## Phân công hồ sơ tuần 3 — quyết định mới nhất ngày 28/10/2026

**Trọng Trung chủ trì slide/kịch bản demo; Văn Đại chủ trì soạn và ghép báo cáo đầy đủ; Minh Quyền cung cấp nội dung dữ liệu/OOP, review và chốt bộ nộp.** Cả slide và báo cáo đi theo tuần 1 → tuần 2 → tuần 3, mỗi tuần nêu mục tiêu, việc thực hiện, kết quả/minh chứng và mục tiêu chốt đạt/chưa đạt. Báo cáo giải thích kỹ thuật đầy đủ hơn slide.

Xem [phân công, đề cương, sản phẩm bàn giao và tiêu chí hoàn thành](WEEK3_REPORT_SLIDES_ASSIGNMENT.md). Phân công này thay thế các dòng “Quyền ghép/tổng hợp báo cáo” ở kế hoạch cũ và tài liệu nhiệm vụ trước đó; mỗi thành viên vẫn cung cấp và review phần chuyên môn của mình. Viết nháp ngay, ảnh và bản cuối sau chốt UI/source.

## Điều chỉnh tuần 3 — 28/10/2026

Minh Quyền chủ trì **hoàn thiện thẩm mỹ giao diện**: màu sắc/font/khoảng cách, nút/bảng/biểu đồ, tiêu đề chức năng chung và cách trình bày cảnh báo. Trung hỗ trợ review UI/kiểm tra máy 2; Đại đối chiếu nội dung cảnh báo OCR. Xem [nhiệm vụ chi tiết của Quyền](quyen/week3/TASKS.md).

Tuần 2 đã được chốt qua PR #8 đã merge main. Giao diện tuần 3 đã chốt và merge PR #15 sau thử lại của Quyền/Trung; xem [biên bản UI](quyen/week3/UI_ACCEPTANCE_20261029.md). Mốc app kết hợp OCR và việc còn lại được ghi tại [chốt mã tuần 3](quyen/week3/APP_FREEZE_20261029.md). Kết quả kỹ thuật tuần 2 và giới hạn được giữ theo [biên bản hai máy](quyen/week2/TWO_MACHINE_REVIEW_20261028.md). Trung/Đại đồng bộ Word/slide và ảnh theo SHA app được chốt; chưa coi hồ sơ nộp đã hoàn thành. Điều chỉnh này bổ sung nhiệm vụ Quyền, không giao thêm chức năng lớn hoặc thay người làm các phần còn lại.

## Điều chỉnh thống nhất ngày 24/10/2026

Nghiệm thu chung tuần 2 trên laptop **Minh Quyền (máy 1)** và **Trọng Trung (máy 2)**, cùng SHA tích hợp sau review; Văn Đại cung cấp ảnh/đáp án và đánh giá OCR. Quy trình và biên bản tại [nghiệm thu hai máy](quyen/week2/TWO_MACHINE_ACCEPTANCE.md).

**Word và slide bản cuối thực hiện sau khi app hoàn thiện chức năng và giao diện**, dùng ảnh của bản cuối. Trong lúc phát triển giữ ghi chú và minh chứng kiểm thử. Điều chỉnh này thay thế lịch làm báo cáo/slide cuối trong kế hoạch bên dưới; không bỏ trách nhiệm hồ sơ nộp. Nghiệm thu kỹ thuật và hoàn thiện bộ hồ sơ nộp là hai mốc riêng.

Phần dưới giữ kế hoạch gốc ngày 06/10 để tham chiếu; các mô tả “chưa tạo repo/chưa chạy” thuộc thời điểm lập kế hoạch, không phải trạng thái hiện tại.

---

KẾ HOẠCH & PHÂN CÔNG
THỰC HIỆN TRONG 3 TUẦN

Ứng dụng quản lý chi tiêu hỗ trợ nhập hóa đơn bằng ảnh

Nhóm: Minh Quyền • Trọng Trung • Văn Đại
Ngày lập: 06/10/2026 | Tuần tính từ ngày nhóm bắt đầu thực hiện.

1. Mục tiêu và phạm vi đã chốt

Hoàn thành bản có thể nộp vào cuối tuần 2. Tuần 3 dùng để cải thiện, sửa lỗi và dự phòng. Giả định mỗi thành viên dành khoảng 12–15 giờ/tuần; báo sớm nếu không đáp ứng để giảm phạm vi.

Kế thừa source Amarjeet06/finance-tracker, giữ JavaFX và CSV/TXT. Không bắt buộc CSDL hoặc viết lại từ đầu theo định hướng nhóm; quy định chính thức của giảng viên vẫn cần xác nhận. Chưa đưa Spring Boot, LLM, semantic search, đăng nhập vào phạm vi.

Điểm phát triển chính: chọn ảnh → OCR → xem/sửa từng món và danh mục → xác nhận → lưu chi tiêu → cập nhật lịch sử và thống kê. Có nhập thủ công khi OCR không đọc được.

| Thành viên | Trách nhiệm chính |
| --- | --- |
| Minh Quyền | Dữ liệu, model, hợp đồng giữa module, lưu hóa đơn, tính tổng; điều phối tích hợp và ghép báo cáo. |
| Trọng Trung | Giao diện JavaFX, màn hình xác nhận hóa đơn, lịch sử, thống kê và thử luồng người dùng. |
| Văn Đại | OCR, tách thông tin/từng món, phân loại từ khóa, tập ảnh và đánh giá kết quả. |

2. Tình trạng source và nguyên tắc

Đã clone và khảo sát commit 6805e9e0cffc86e9d915d818d7af9268e48da7b0. Chưa build/chạy ứng dụng trên Windows. Source có đường dẫn JDK ghi cứng trong script; CSV cần kiểm tra trường có dấu phẩy/nháy và Unicode. Các lớp hiện nằm trực tiếp trong src; không tái cấu trúc hàng loạt ngay từ đầu.

Nguồn: https://github.com/Amarjeet06/finance-tracker — giấy phép MIT. Giữ LICENSE, ghi rõ phần kế thừa và phần nhóm tự phát triển.

3. Tuần 1 — Chạy source và tạo nền tích hợp

Mục tiêu: cả nhóm hiểu luồng chính, bản quản lý chi tiêu chạy và lưu ổn; giao diện hóa đơn hoạt động với dữ liệu mẫu. OCR được thử riêng ngay đầu tuần.

| Người | Ngày 1–2 | Ngày 3–7 / bàn giao |
| --- | --- | --- |
| Minh Quyền | Chạy source; đọc Writing/CSVReader; chốt cách chạy và vị trí dữ liệu. Cùng nhóm chốt ReceiptDraft. | Tạo model/hợp đồng; kiểm tra và sửa đọc/ghi CSV cần thiết; xây hàm lưu bản xác nhận. Viết tài liệu trường dữ liệu và lưu mẫu. Điều phối merge. |
| Trọng Trung | Chạy source; lần luồng bấm nút → lưu → hiển thị. Học layout, TableView và event qua code. | Tạo màn hình xem/sửa ngày, cửa hàng, từng món, tiền, danh mục bằng ReceiptDraft mẫu; kiểm tra giao diện nhập tay/lịch sử. |
| Văn Đại | Thử Tess4J/Tesseract độc lập với 5 ảnh rõ; ghi cách cài và lỗi môi trường. | Chuẩn bị 10–15 ảnh đã ẩn dữ liệu riêng; đọc text, tách ngày/tổng và thử từng món; viết phân loại từ khóa và báo trường hợp chưa hỗ trợ. |

Mốc phối hợp

Cuối ngày 2: thống nhất tên trường, kiểu dữ liệu, cách báo thiếu/lỗi của ReceiptDraft; chọn người sửa từng file chung. Trung dùng dữ liệu mẫu để làm UI, không chờ OCR. Ngày 4–5 ghép lần đầu; ngày 7 nghiệm thu chung.

Nghiệm thu cuối tuần 1 — v0.1

Cả 3 máy chạy được cùng phiên bản theo hướng dẫn; không sửa script bằng đường dẫn riêng.

Nhập khoản chi, đóng/mở app vẫn thấy dữ liệu; xác định rõ file lưu.

UI hóa đơn cho sửa ít nhất 3 món thuộc 2 danh mục từ dữ liệu mẫu.

Văn Đại trình diễn OCR độc lập, kèm văn bản đầu ra và danh sách lỗi; chưa yêu cầu hoàn hảo.

Có sơ đồ lớp dự kiến, hợp đồng dữ liệu, bảng phân công file và PR đã review.

Nếu ngày 2 chưa chạy source: cả nhóm ưu tiên giải quyết môi trường trước. Nếu OCR khó cài, Đại báo ngay; không kéo Trung và Quyền vào trạng thái chờ.

4. Tuần 2 — Hoàn thành bản có thể nộp

Mục tiêu: hoàn thành luồng ảnh → xác nhận → lưu; đóng chức năng và có tài liệu/demo trước ngày 14.

| Người | Ngày 8–11 | Ngày 12–14 / bàn giao |
| --- | --- | --- |
| Minh Quyền | Ghép lưu từng món; tránh tính cả tổng hóa đơn và món; xử lý lưu lỗi, nhấn lưu hai lần, liên kết hóa đơn. | Kiểm thử tổng tiền/mở lại app; ghép báo cáo; chuẩn bị dữ liệu demo và hướng dẫn chạy. Chốt bản v0.2 sau review. |
| Trọng Trung | Ghép OCR vào màn hình; trạng thái chờ/lỗi; nút sửa và xác nhận; cập nhật lịch sử/thống kê. | Kiểm thử UI đầu-cuối; chụp ảnh, viết hướng dẫn dùng, làm slide và kịch bản demo. |
| Văn Đại | Hoàn thiện parser cho bố cục đã chọn; gợi ý danh mục; dữ liệu thiếu phải có cảnh báo, không tự bịa. | Chạy bộ ảnh kiểm thử, ghi độ đúng từng trường/món và số lần sửa tay; viết phần OCR và hạn chế; thử trên máy khác. |

Nghiệm thu cuối tuần 2 — v0.2, có thể nộp

Ảnh hóa đơn hỗ trợ được đọc vào bảng; người dùng có thể sửa hoặc thêm món rồi xác nhận lưu.

Hóa đơn 2 danh mục được thống kê đúng; không tính trùng tổng hóa đơn với tổng món.

OCR lỗi vẫn nhập tay được; không làm mất dữ liệu hay treo giao diện.

Kiểm tra tiếng Việt, dấu phẩy/nháy trong ghi chú, số tiền sai, tổng món lệch tổng bill và thao tác lưu lặp.

Đóng/mở app vẫn giữ dữ liệu; chạy trên ít nhất 2 máy theo README.

Có source, báo cáo theo mẫu, slide, kết quả kiểm thử, nguồn tham khảo và bảng đóng góp. Mỗi người giải thích được module mình.

Quyết định phạm vi ngày 10

Nếu OCR tách món chưa ổn: giới hạn bố cục được hỗ trợ và giữ sửa/thêm món thủ công. Ghi đúng giới hạn trong báo cáo. Sau ngày 11 không thêm công nghệ/chức năng lớn; ưu tiên bản nộp. Ngân sách nâng cao để tuần 3, không cam kết lấy tính năng mục tiêu tiết kiệm của source làm ngân sách tháng nếu chưa kiểm tra.

5. Tuần 3 — Cải thiện và dự phòng

Tuần 3 chỉ triển khai nếu lịch nộp cho phép. Bản v0.2 được giữ ổn định; không để chức năng thêm làm hỏng bản nộp.

| Người | Ngày 15–18 | Ngày 19–21 / bàn giao |
| --- | --- | --- |
| Minh Quyền | Chủ trì làm đẹp giao diện theo [phân công cập nhật](quyen/week3/TASKS.md); sửa lỗi lưu/đọc phát hiện muộn, làm rõ OOP và kiểm thử tiền/dữ liệu. | Kiểm tra UI trên hai máy cùng Trung; chốt giao diện, rà báo cáo-code; chốt v1.0, hướng dẫn đóng gói/phục hồi demo. |
| Trọng Trung | Cải thiện bộ lọc/giao diện; nếu app ổn, thêm ngân sách tháng theo danh mục và cảnh báo 80%/100%. | Thử ngưỡng, tháng và danh mục; hoàn thiện slide, ảnh; tập demo và chuyển phần trình bày. |
| Văn Đại | Cải thiện ảnh/parser và từ khóa dựa trên lỗi đo được; thử bộ ảnh chưa dùng chỉnh thuật toán. | Chốt bảng đánh giá trước/sau; ghi bố cục chưa hỗ trợ; tập vấn đáp về OCR, dữ liệu thiếu và phân loại. |

Nghiệm thu cuối tuần 3 — v1.0

Bản chạy cuối được thử trên máy thuyết trình; không còn lỗi làm sai tiền hoặc mất dữ liệu đã biết.

Tính năng thêm được kiểm thử đầy đủ; nếu chưa đạt thì bỏ khỏi bản nộp, mô tả hướng phát triển.

Báo cáo, sơ đồ lớp, ảnh giao diện và demo khớp code thực tế.

Mỗi người chạy được toàn bộ demo, giải thích nguồn kế thừa và phần mình làm.

Có bản lưu source theo commit, dữ liệu mẫu sạch và kịch bản demo trực tiếp. Quyền quyết định ngày 31/10/2026: không yêu cầu quay/nộp video; thiếu video không chặn chốt tuần 3.

6. Nhịp phối hợp

Mỗi ngày cập nhật 3 dòng: đã xong – tiếp theo – vướng mắc. Ghép code ít nhất mỗi 1–2 ngày. Cuối mỗi tuần cả nhóm kiểm tra các tiêu chí trên và ghi đạt/chưa đạt; không nghiệm thu bằng lời nói “đã code xong”.

Review chéo: Quyền review tích hợp/lưu của Trung và Đại; Trung hoặc Đại review PR của Quyền. Các thay đổi ReceiptDraft/CSV cần người tiêu thụ dữ liệu cùng review. Mỗi issue nêu người phụ trách, tuần, file sửa, tiêu chí xong và cách kiểm tra.

7. Báo cáo theo khung mẫu và trách nhiệm

| Mục báo cáo | Người soạn chính / nội dung |
| --- | --- |
| 1. Giới thiệu | Minh Quyền: bài toán, đối tượng, phạm vi 2–3 tuần, mục tiêu. |
| 2. Kiến trúc | Minh Quyền; Trung/Đại bổ sung luồng UI và OCR. Chỉ mô tả kiến trúc thật, không tự gắn Spring Boot/MVC. |
| 3. Công nghệ | Trọng Trung: JavaFX; Văn Đại: OCR; Minh Quyền: Java và CSV/TXT. |
| 4. Chức năng | Trọng Trung: luồng dùng, màn hình; các thành viên xác nhận đúng tính năng thực tế. |
| 5. Thiết kế | Minh Quyền: sơ đồ lớp, quan hệ, lưu dữ liệu; Đại: interface OCR/phân loại; Trung: giao diện. |
| 6. Cài đặt và đánh giá | Cả nhóm cung cấp cách chạy và kết quả test; Đại tổng hợp OCR; Trung chụp UI; Quyền ghép. |
| Phụ lục | Nguồn GitHub/commit/LICENSE, bảng phần kế thừa–tự làm, phân công và minh chứng PR. |

8. Danh sách thử nghiệm tối thiểu

| Ca kiểm tra | Người chính | Kỳ vọng |
| --- | --- | --- |
| Nhập tay, đóng/mở lại | Minh Quyền | Còn dữ liệu, tiền và ngày đúng. |
| Ghi chú tiếng Việt, phẩy/nháy | Minh Quyền | Đọc lại không lệch cột/mất chữ. |
| Bill 3 món, 2 danh mục | Trọng Trung | Tổng chung và theo danh mục đúng; chỉ cộng một lần. |
| OCR lỗi/ảnh không hợp lệ | Văn Đại | Thông báo rõ; cho nhập/sửa thủ công. |
| Tổng món lệch tổng bill | Quyền + Trung | Chặn hoặc yêu cầu sửa/xác nhận rõ trước lưu. |
| Bấm lưu hai lần | Quyền + Trung | Không tạo hai bộ khoản chi. |
| Chạy máy khác | Cả nhóm | Làm theo README không cần sửa đường dẫn trong source. |

Bộ OCR mục tiêu 20 ảnh ở tuần 2 nếu thu thập đủ; ghi số ảnh thực sự đã thử, không suy rộng thành độ chính xác mọi hóa đơn. Để riêng ít nhất 5 ảnh chưa dùng chỉnh parser. Đo tổng tiền/ngày đúng, dòng món đúng, danh mục đúng và mức phải sửa tay.

9. Khởi động repo và bàn giao

Tên repo đề xuất: expense-tracker-oop. Trạng thái hiện tại: đã clone source gốc tại môi trường làm việc và chuẩn bị cấu hình; chưa tạo repo trên tài khoản GitHub của Minh Quyền, chưa mời thành viên, chưa bật bảo vệ nhánh.

Để hoàn tất phía GitHub: kết nối tài khoản và xác nhận username của chủ repo cùng hai thành viên. Quyền Write cho Trung/Đại; Minh Quyền quản lý repo. Chỉ gửi lời mời sau khi xác nhận đúng tài khoản và được yêu cầu.

| Tệp bàn giao | Cách dùng |
| --- | --- |
| Phan_cong_OOP_3_tuan.docx | Tài liệu phân công này; Minh Quyền ghép cập nhật chính. |
| QUY_TAC_LAM_VIEC_NHOM.md | Mỗi thành viên đọc trước khi sửa source; quy định nhánh, file, hợp đồng, review và conflict. |
| Cau_hinh_repo_OOP.zip | Gói cấu hình, không chứa source gốc. Giải nén vào gốc clone sau khi xem nội dung; có CONTRIBUTING.md, mẫu PR/issue, quy tắc định dạng, ignore, README_TEAM.md và run-team.cmd. |

10. Các việc cần làm ngay ngày đầu

Kết nối GitHub; xác nhận tài khoản, tạo repo nhóm và đưa lịch sử source gốc lên.

Cả ba cài/chạy cùng JDK 21 và JavaFX SDK 21 cho Windows; theo run-team.cmd và README_TEAM.md.

Tạo 3 issue W1 cho ba người, chỉ rõ file dự kiến sửa; đọc quy tắc trước khi tạo nhánh.

Cùng chạy một lần nhập–lưu–mở lại và lập danh sách lỗi source trước khi phát triển.

Cuối ngày 2 chốt ReceiptDraft và cách lưu, tránh mỗi người tự dùng một cấu trúc.

Lưu ý kiểm chứng: môi trường soạn tài liệu chỉ có Java 17 runtime và không có javac; chưa thể xác nhận build Java 21/JavaFX hoặc chạy script Windows. Đây là việc nghiệm thu đầu tiên của nhóm, không được coi là đã hoàn tất.
