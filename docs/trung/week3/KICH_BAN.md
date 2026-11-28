# Cập nhật thực tế máy 2 — ưu tiên khi tập nói

Xem [biên bản, ảnh và lời dẫn dưới đây](evidence/machine2-20261031/README.md). Baseline3/95000 → Hako4/110000 → MINISTOP7/133000 → Co.op8/159400; Food129400/Edu30000; xuất TXT đúng. Hako đọc đúng, MINISTOP sửa nhiều trường và xóa 2 dòng, Co.op sửa tên. Không làm video theo yêu cầu Trung. Số liệu CI trong tài liệu là kết quả môi trường CI, không phải kết quả OCR máy 2. Word/PDF hiện là bản đã bàn giao trước lượt demo; cập nhật Markdown này ưu tiên cho kết quả thực tế và hình thức không video. Chưa xác nhận PowerPoint trình chiếu hay duyệt cuối của nhóm.

# Kịch bản báo cáo và demo của Trung

Kịch bản báo cáo và demo BTL OOP

Phan Trọng Trung • Giao diện JavaFX và thống kê • Cập nhật 31/10/2026

Phần trình bày của Trung tập trung vào giao diện xác nhận hóa đơn, kết nối OCR với lưu trữ, lịch sử và thống kê. Kịch bản đi theo tiến độ ba tuần và dùng bản ứng dụng đã tích hợp để demo. Các câu trong dấu ngoặc kép là lời nói; các đoạn còn lại hướng dẫn chuẩn bị và thao tác.

Phiên bản dùng để chuẩn bị

Mã ứng dụng chung: 1d35c3fb6c8e01fc773db794862cba99b5daacf8. Main lúc đối chiếu: d2abaca18bfb78440e4de9647186ec2b75dac9a3, thêm hồ sơ chốt app qua PR 17. PR 13 về OCR và PR 15 về UI đã merge. Báo cáo 1.2 của Đại ở PR 16, head 20af059, đang mở để review; đã phân biệt ba ảnh chính với cả bốn ảnh.

Mốc CI trực tiếp 1a0db46 và mốc ứng dụng chung có cùng cây mã. Điều này không thay thế việc chạy thử bản cuối trên laptop Trung. Hồ sơ tuần 2 và review UI 03a6acd vẫn giữ phiên bản lịch sử của từng lượt chạy.

Thời lượng để tập nói

Nội dung | Thời lượng gợi ý

Báo cáo phần Trung và OOP | 3–4 phút

Demo ba ảnh thật và xem dữ liệu | 5–7 phút, chỉnh theo lượt diễn tập

Ca hai danh mục và lỗi | 2–3 phút nếu được dành thời gian

Hỏi đáp | Theo điều phối của nhóm

Thời lượng là đề xuất. Nếu nhóm chỉ dành 5 phút cho Trung, trình bày 90 giây, demo trực tiếp một ảnh thật rồi dùng ảnh demo máy 2 đã chụp cho hai ảnh còn lại. Nói rõ đoạn nào là ảnh minh chứng; vẫn chuẩn bị đầy đủ luồng ba ảnh theo phân công.

Phân vai cần nói đúng

Quyền phụ trách dữ liệu, tích hợp, chủ trì hoàn thiện thẩm mỹ UI tuần 3 và duyệt bộ nộp. Trung phụ trách UI/luồng người dùng, review laptop 2, slide và kịch bản demo. Đại phụ trách OCR, parser, gợi ý danh mục và chủ trì báo cáo đầy đủ. Không nhận các lớp dữ liệu hoặc thuật toán OCR là phần Trung tự làm.

Lời báo cáo phần của Trung

Mở đầu và phạm vi

“Em là Phan Trọng Trung. Trong ứng dụng quản lý chi tiêu hỗ trợ nhập hóa đơn bằng ảnh, em phụ trách giao diện JavaFX, màn hình kiểm tra và xác nhận hóa đơn, lịch sử và thống kê. Phần của em kết nối kết quả OCR của bạn Đại với dịch vụ lưu của bạn Quyền để người dùng có thể kiểm tra và xác nhận trước khi ghi dữ liệu.”

Tuần 1 tạo nền giao diện

“Mục tiêu tuần 1 là dựng được giao diện hóa đơn với dữ liệu mẫu, chưa phụ thuộc OCR đã hoàn thiện hay chưa. Em xây dựng form cho sửa cửa hàng, ngày, tên món, số lượng, thành tiền và danh mục; hỗ trợ thêm hoặc xóa món. Form hiển thị tổng các món và chặn khi tổng này khác tổng hóa đơn.”

“Em bổ sung bộ lọc và phép tính dùng chung cho lịch sử và thống kê. Kết quả tuần 1 là form nhiều món, nhiều danh mục hoạt động cùng tầng lưu của nhóm. Mốc này được nghiệm thu trong phạm vi dữ liệu mẫu và OCR thử riêng; nối ảnh thật vào giao diện là việc chuyển sang tuần 2.”

Tuần 2 hoàn thiện luồng sử dụng

“Sang tuần 2, em ghép OCR vào form qua hợp đồng chung. Khi chọn ảnh, OCR chạy nền; giao diện có trạng thái chờ và nút hủy. Kết quả chỉ là bản nháp, không tự lưu. Người dùng đối chiếu ảnh, sửa hoặc bổ sung dữ liệu rồi mới xác nhận.”

“Nếu OCR lỗi hoặc bị hủy, bản đang nhập được giữ lại để tiếp tục nhập tay. Khi lưu, form giữ cùng mã yêu cầu và snapshot cho lần thử lại; sau thành công, form được khóa để hạn chế thao tác lặp. Lịch sử và thống kê đọc lại dữ liệu đã lưu từ cùng nguồn CSV.”

“Tuần 2 đã được nghiệm thu trên hai laptop trong phạm vi có sửa tay. Riêng máy em có minh chứng chặn lệch tổng, số lượng 0.5, hai danh mục, hủy OCR, ảnh hỏng, giữ bản nháp và mở lại vẫn còn dữ liệu. Kết quả chức năng này không đồng nghĩa mọi ảnh đều được OCR nhận đúng.”

Tuần 3 review và chuẩn bị bộ nộp

“Tuần 3, bạn Quyền chủ trì thống nhất giao diện. Em review trên laptop, phản hồi về cửa sổ nhỏ, vùng cuộn và thao tác bỏ lọc, sau đó thử lại các lỗi đã báo. Em tiếp tục hoàn thiện slide, kịch bản và ảnh dự phòng theo bản tích hợp đã chốt. Phần demo sau đây tập trung chứng minh dữ liệu được kiểm tra, lưu và thống kê đúng.”

Lời giải thích OOP và luồng dữ liệu

Khi chỉ vào sơ đồ kiến trúc

“Giao diện không tự triển khai OCR hoặc tự ghi CSV. ReceiptConfirmationWindow nhận các chức năng qua ReceiptUiPorts. ReceiptOcrBindings ghép engine OCR với cổng giao diện; ReceiptStorageAdapter chuyển giữa ReceiptEditorState của UI và ReceiptDraft dùng chung. Sau khi xác nhận, yêu cầu đi qua dịch vụ lưu của Quyền.”

Khi chỉ vào sơ đồ lớp

“ReceiptEditorState là snapshot của dữ liệu đang chỉnh sửa, có danh sách được sao chép. ReceiptSaveAttempt giữ snapshot và mã yêu cầu khi kết quả lưu chưa rõ. Các trạng thái này giúp lần thử lại tiếp tục cùng yêu cầu, thay vì tạo một hóa đơn mới mỗi lần bấm.”

“Tính trừu tượng thể hiện ở các interface Extractor và Saver. Đa hình thể hiện khi cùng hợp đồng có thể được ghép với engine thật hoặc implementation kiểm soát được trong kiểm thử. Kế thừa trong UI là MainMenuWindow extends Application; Task cũng được tạo bằng lớp con. Thiết kế chủ yếu dùng ghép đối tượng, không tạo cây kế thừa chỉ để minh họa.”

Lớp của phần UI | Trách nhiệm cần nhớ

ReceiptConfirmationWindow | Control, sự kiện, hỏi xác nhận, chạy Task, trạng thái chờ/lỗi/lưu

ReceiptEditorState | Snapshot, parse tiền/số lượng và kiểm tra dữ liệu form

ReceiptUiPorts và ReceiptOcrBindings | Hợp đồng Extractor/Saver và ghép module

ReceiptSaveAttempt | Giữ cùng snapshot/ID khi retry

ReceiptStorageAdapter | Chuyển model UI ↔ model dùng chung

ExpenseFilterBar và ExpenseViewSupport | Chọn khoảng ngày/danh mục/từ khóa; tổng và nhóm danh mục

TransactionHistory và FinancialReport | Bảng lịch sử, xuất TXT UTF-8, biểu đồ và chi tiết số tiền

Lưu ý kỹ thuật khi bị hỏi sâu

ReceiptUiPorts.Saver nhận ReceiptEditorState và trả void; ReceiptExtractor của OCR trả ReceiptDraft. ReceiptStorageAdapter là nơi nối hai kiểu. Tổng hiển thị dùng BigDecimal; double ở biểu đồ chỉ phục vụ tỷ trọng, không phải số tiền chính xác để báo cáo.

Chuẩn bị demo trên máy Trung

Chốt mã và môi trường trước buổi báo cáo

Mở PowerShell tại gốc bản demo đã cấu hình. Ghi git rev-parse HEAD và git status --short, đối chiếu SHA ứng dụng với Quyền. Không checkout hoặc kéo bản mới khi chưa bảo toàn thay đổi cục bộ. Chạy một ứng dụng trên mỗi thư mục dữ liệu.

Kiểm tra JAVA_HOME có javac JDK 21, JAVAFX_LIB trỏ tới lib JavaFX 21; Tesseract có vie và eng. OCR bổ sung cần Python và model đã setup trước. Launcher run-team.cmd có thể dùng .venv-ocr đã cài; không sao chép venv giữa hai máy hoặc tải model giữa buổi demo.

Lệnh mở ứng dụng từ gốc repo: .\run-team.cmd. Nếu terminal đang giữ tiến trình Java thì thao tác trong app; dùng tab PowerShell khác nếu cần ghi chú/lấy metadata.

Chuẩn bị dữ liệu và ảnh

Dùng dữ liệu demo riêng được phép sử dụng; không xóa CSV cá nhân. Ghi N là số dòng và T là tổng tiền ban đầu. Chuẩn bị sẵn bộ 3 ảnh chính và 1 dự phòng, đáp án và giấy phép. Ảnh năm 2022/2023 cần Bỏ lọc để xem toàn thời gian.

Ảnh | Ngày và dữ liệu đối chiếu | Tiền dòng

00003116 Hako | 11/10/2022; Bánh tráng trộn; SL 1; Food | 15.000đ

00002140 MINISTOP | 09/05/2023; Chuoi Bolaven (trai); Sandwich lua mach 4M; XXRedCPheo40gr; mỗi SL 1; Food | 4.000 + 13.000 + 6.000 = 23.000đ

00005659 Co.op | 07/01/2023; Nuoc tkhiet DASANI pet 5; SL 6; Food | 26.400đ

00002906 dự phòng | 26/12/2022; MINISTOP; Keo Play Vi dua hau; SL 1; Food | 26.000đ

Mốc kết quả sau khi lưu đúng

Ba ảnh chính: tăng 5 dòng, 64.400đ, toàn bộ Food. Nếu lưu cả dự phòng: tăng 6 dòng, 90.400đ, toàn bộ Food. Đây là phần tăng so với N/T, không phải tổng bắt buộc của CSV có dữ liệu cũ.

Đã có lượt máy 2 ngày 31/10, xem evidence/machine2-20261031/README.md. Bàn giao ảnh và kịch bản, không làm video theo yêu cầu Trung.

Demo chính bằng ba hóa đơn thật

Bước 1 giới thiệu menu và dữ liệu ban đầu

Thao tác: mở menu; ghi N/T ban đầu. Chọn Hóa đơn (OCR/nhập tay), không chọn Hóa đơn mẫu (không lưu).

“Em dùng bộ hóa đơn thật đã chuẩn bị. OCR chỉ đưa thông tin lên form; chưa xác nhận thì chưa ghi vào sổ chi tiêu.”

Bước 2 Hako nhận dữ liệu và xác nhận

Chọn 00003116.jpg. Khi đang chạy, chỉ trạng thái chờ và nút Hủy đọc ảnh; không bấm hủy ở lượt cần lưu. Đối chiếu Hako, ngày 11/10/2022, Bánh tráng trộn, SL 1, 15000, Food. Lưu một lần rồi đóng form đã lưu để mở hóa đơn tiếp theo.

“Em đối chiếu tên món, ngày, tiền và danh mục với ảnh gốc. Dữ liệu hiện hợp lệ nên em xác nhận lưu. Một món tạo một dòng, tăng 15.000 đồng.”

Bước 3 MINISTOP sửa cửa hàng

Mở form mới, chọn 00002140.jpg. Kết quả CI có ba món đúng, nhưng máy 2 ngày 31/10 thực tế nhận 5 dòng/136018, thiếu tổng hóa đơn và sai nhiều trường. Không đọc lời dẫn chỉ sai cửa hàng khi dùng lượt máy 2. Sửa theo ảnh thành CÔNG TY TNHH MINISTOP VIỆT NAM. Kiểm tra ngày, 4000 + 13000 + 6000 = 23000 và cả ba danh mục rồi lưu.

“Ở lượt máy em, OCR nhận thừa hai dòng, thiếu tổng và còn sai tên, số tiền, danh mục; em đối chiếu ảnh rồi sửa về đúng ba món và 23.000 đồng. Danh mục là gợi ý, người dùng vẫn có thể đổi. Sau lưu, phần tăng lũy kế là bốn dòng và 38.000 đồng.”

Bước 4 Co op sửa tên món và giải thích số lượng

Mở form mới, chọn 00005659.jpg. Bản mới đã phục hồi dòng SL 6, thành tiền 26400 và Food; tên còn sai. Đối chiếu ảnh và sửa tên DASANI theo đáp án. Không thêm dòng DASANI thứ hai nếu dòng đã có. Lưu một lần.

“Bản mới đã lấy được dòng hàng nhưng tên còn cần sửa. Số lượng là sáu, thành tiền cả dòng là 26.400 đồng; ứng dụng không nhân thêm sáu lần và không cộng VAT thêm vì đã nằm trong giá.”

Bước 5 đối chiếu và mở lại

Mở lịch sử và thống kê, Bỏ lọc. So với ban đầu: N + 5 dòng, T + 64400; Food tăng 64400. Nếu dữ liệu ban đầu trống: 5 dòng/64400/Food. Đóng tất cả cửa sổ và menu, chờ launcher trả dấu nhắc; chạy lại .\run-team.cmd rồi đối chiếu cùng bộ lọc.

“Kết quả sau sửa được lưu và thống kê đúng. Sau khi đóng hẳn và mở lại, em kiểm tra dữ liệu vẫn còn. Việc lưu đúng không có nghĩa OCR ban đầu đã nhận đúng toàn bộ.”

Nếu kết quả trên laptop khác bản CI, đối chiếu ảnh và sửa thực tế; không cố làm đúng một lỗi dự kiến. Ảnh dự phòng thay ảnh lỗi phải tính lại tổng; 90.400đ chỉ áp dụng khi đã lưu đủ cả bốn ảnh.

Ca hai danh mục và xử lý sự cố

Ca bổ sung chứng minh hai danh mục và chặn lệch tổng

Mở form Hóa đơn (OCR/nhập tay) mới, bấm Nạp 3 món mẫu. Đây là ca kiểm thử UI, không phải kết quả quét ảnh. Mẫu có Sữa SL 2/thành tiền 40000/Food; Bánh mì SL 1/25000/Food; Vở SL 3/30000/Education. Tổng 95000, Food 65000, Education 30000.

“Ba hóa đơn thật đều là Ăn uống, nên em dùng thêm dữ liệu mẫu để chứng minh phân bổ hai danh mục.”

Đổi tổng hóa đơn thành 95001, bấm Xác nhận và lưu: phải bị chặn và không tăng CSV. Sửa về 95000, rời ô để cập nhật, kiểm tra lời nhắc đã đổi rồi xác nhận một lần. Không gọi việc bỏ thông báo validation là đã lưu thành công.

“Tổng món không khớp tổng hóa đơn thì bị chặn. Sau khi sửa, dữ liệu được kiểm tra lại trước khi lưu; tổng bill không tạo thêm một khoản chi.”

Nếu bắt đầu sạch và đã lưu ba ảnh chính cùng mẫu: 8 dòng/159400; Food129400/Education30000. Chọn Học tập: 1 dòng/30000; Bỏ lọc trở về 8 dòng/159400. Nếu baseline có dữ liệu cũ, dùng phần tăng hoặc bộ lọc riêng, không áp số tuyệt đối này.

OCR chậm hoặc lỗi

Ngân sách chờ demo do nhóm thống nhất sau diễn tập; không nói toàn bộ OCR chỉ mất 20 giây, vì đó là giới hạn mỗi lượt Tesseract và còn có OCR bổ sung. Nếu quá thời gian trình bày, bấm Hủy đọc ảnh, nhập tay theo ảnh hoặc mở ảnh minh chứng dự phòng.

“Lượt đọc này chưa hoàn tất trong thời gian demo. Em chuyển sang nhập tay để tiếp tục minh họa bước kiểm tra và lưu; ảnh dự phòng là minh chứng lượt chạy thật đã thực hiện.”

Không thấy dữ liệu hoặc số tiền không khớp

Bỏ lọc thời gian/danh mục/từ khóa; kiểm tra đúng thư mục chạy và baseline. Hóa đơn cũ không nằm trong tháng hiện tại. Không bấm lưu nhiều lần để tìm bản ghi. Không tạo ID mới để thử lại khi lần lưu trước chưa rõ kết quả.

Ca lỗi riêng khi được hỏi

Dùng form chưa lưu và ảnh hỏng dành riêng cho thử nghiệm. Ghi nhận các trường trước/sau, trạng thái lỗi và khả năng tiếp tục nhập tay. Hủy FileChooser khác với Hủy đọc ảnh đang chạy. Không cố gây lỗi ghi file hoặc đổi môi trường ngay trong demo chính.

Câu hỏi OOP và phần giao diện

Em tự làm phần nào và kế thừa phần nào

Nhóm kế thừa nền JavaFX/CSV từ finance-tracker theo MIT. Em phát triển form xác nhận, trạng thái UI, ports/adapter, bộ lọc và hỗ trợ lịch sử/thống kê, kiểm thử cùng hồ sơ UI. Model/lưu là Quyền; OCR/parser là Đại. UI thẩm mỹ tuần 3 do Quyền chủ trì, em review.

Tại sao cần ReceiptEditorState riêng với ReceiptDraft

ReceiptEditorState biểu diễn snapshot của form; ReceiptDraft là hợp đồng dữ liệu chung. Adapter chuyển hai chiều để giao diện và module dữ liệu ít phụ thuộc vào chi tiết của nhau.

Interface thể hiện ở đâu

ReceiptUiPorts.Extractor và Saver là cổng UI. ReceiptExtractor là hợp đồng OCR trả ReceiptDraft. ReceiptOcrBindings ghép các triển khai và ReceiptStorageAdapter chuyển model.

Đa hình thể hiện thế nào

Cùng interface có thể gọi engine thật hoặc implementation giả lập để tạo kết quả, lỗi và hủy trong test; code form không phải tự đổi thuật toán OCR.

Tại sao dùng Task

OCR và ghi file có thể chậm. Task chạy ở worker để không chặn JavaFX Application Thread; callback cập nhật trạng thái khi xong/lỗi/hủy.

Bấm lưu hai lần có trùng không

UI khóa trong lúc xử lý và sau thành công. ReceiptSaveAttempt giữ cùng snapshot/ID; tầng lưu kiểm tra cùng ID/cùng nội dung. Ảnh giống nhau nhập lại bằng ID mới vẫn có thể trùng, chưa có dò trùng ảnh.

Tại sao có validation ở UI và tầng lưu

UI chỉ lỗi để người dùng sửa trước xác nhận; tầng lưu tự bảo vệ khi có caller khác. Khóa nút không thay thế kiểm tra nghiệp vụ.

Số lượng sáu sao không nhân sáu lần

lineAmountVnd là thành tiền cả dòng. Với sáu chai và thành tiền 26400 thì chỉ cộng 26400. Quantity giữ thông tin số lượng, không nhân lại Amount.

Câu hỏi về kết quả và lời kết

Lịch sử và thống kê làm sao khớp nhau

Cùng đọc qua ExpenseViewSupport và dùng chung phép lọc/tổng. Cần cùng khoảng ngày, danh mục và từ khóa khi so. BigDecimal giữ số tiền chính xác; biểu đồ dùng tỷ trọng để vẽ.

OCR trống có bị hiểu thành số không

Không. Tổng hoặc ngày chưa biết được giữ thiếu, khác 0 VND có nghĩa. Dữ liệu thiếu không được xác nhận lưu; món miễn phí 0 VND cần xác nhận rõ.

Hủy OCR có chứng minh tiến trình dừng ngay không

UI có hủy, giữ nháp và không nhận kết quả muộn; vòng đời tiến trình có test riêng. Không suy toàn bộ tiến trình con dừng tức thì chỉ từ việc nút chờ biến mất.

Bao nhiêu kiểm thử đã đạt

Tuần 2: mỗi laptop có 521 checks/assertions đếm được, model contract và JVM restart báo riêng. Bản tích hợp tuần 3 có runner CI 546 kiểm tra đếm được và 18 viewport/prompt trong workflow UI; không gọi đó là 546 ca UI hay một lượt chạy laptop mới.

OCR chính xác bao nhiêu

Bản tích hợp có OCR bổ sung: bộ demo 4 ảnh đạt ngày/tổng 4/4, cửa hàng 2/4, món đủ trường 5/6. Bộ phát triển 12 ảnh đạt 8/19 món, ngày/tổng 11/12, cửa hàng 3/12. Mẫu số món và hóa đơn khác nhau; chưa có holdout độc lập.

Đã có ngân sách tháng và cảnh báo 80 phần trăm chưa

Chưa có minh chứng nghiệm thu tính năng ngân sách tháng theo danh mục. Mục tiêu tiết kiệm và cảnh báo kế thừa không tự trở thành chức năng đó. Đưa vào hướng phát triển nếu chưa hoàn thành.

Có thể gọi kiến trúc này là MVC không

Em mô tả đúng các tầng trách nhiệm UI, ports/adapter, model, service và lưu trữ. Không tự khẳng định đã áp dụng framework MVC vì không có bằng chứng tương ứng.

Còn thiếu gì để chốt bộ nộp

Chạy ngắn bản tích hợp trên máy thuyết trình, chụp ảnh cuối và hoàn thiện kịch bản; đồng bộ slide với báo cáo, bàn giao README/phiên bản, cả nhóm diễn tập và Quyền review. CI xanh không thay các bước đó.

Câu kết của Trung

“Phần của em giúp người dùng kiểm soát dữ liệu từ bản nháp OCR đến xác nhận, lịch sử và thống kê. Thiết kế tách giao diện khỏi OCR và lưu trữ để dễ phối hợp, kiểm thử và thay đổi. OCR còn hạn chế trên ảnh thật nên bước đối chiếu của người dùng vẫn cần thiết. Em xin kết thúc phần trình bày.”

Đối chiếu yêu cầu và hồ sơ bàn giao

Yêu cầu phân công | Nội dung đã có trong kịch bản

Kể tuần 1 đến tuần 3 | Mục tiêu, công việc, kết quả, chuyển tiếp và ranh giới trách nhiệm

Giải thích OOP bằng code thật | Ports, snapshot, adapter, bindings, Task, lớp hỗ trợ lọc/tổng

Môi trường và dữ liệu ban đầu | Ghi SHA, cấu hình, N/T, một app mỗi thư mục dữ liệu

Ảnh và trường cần sửa | 3 ảnh chính + 1 dự phòng; sửa theo bản OCR tích hợp

Tiền và danh mục mong đợi | 5 dòng/64400; ca mẫu hai danh mục; không cộng trùng

Lưu và mở lại | Đóng mọi cửa sổ, launcher mới, đối chiếu cùng bộ lọc

Dự phòng và giới hạn | Nhập tay, ảnh thực tế; tách OCR trước sửa và lưu sau sửa

Việc cần làm với nhóm trước khi gọi là hoàn tất

1. Chạy thử ngắn bản ứng dụng chung trên laptop Trung, ghi đúng SHA và điều kiện chạy. Chụp menu, form trước/sau sửa, lịch sử/thống kê, mở lại và một ca lỗi.

2. Dùng ảnh demo máy 2 đã bổ sung; không quay video theo yêu cầu Trung. Thử trình chiếu PowerPoint và review vị trí ảnh trước chốt slide. Cập nhật slide về OCR: PR 13 đã merge, demo 5/6 món; không dùng 4/6 tuần 2 làm số liệu bản mới.

3. Bàn giao PPTX, PDF slide, kịch bản và README tại docs/trung/week3, ghi bản ứng dụng, nguồn ảnh, đường dẫn minh chứng và trạng thái. README bàn giao phân biệt tệp đã chuẩn bị với ảnh/video và diễn tập chưa thực hiện trên laptop cuối.

4. Đối chiếu với báo cáo 1.2 của Đại ở PR 16, diễn tập và để Quyền review bộ nộp. Không đổi review COMMENTED thành GitHub APPROVED.

Các nguồn GitHub đã đối chiếu

Phân công tuần 3 — https:/​/​github.com/​NeyuQ3306/​expense-tracker-oop/​blob/​main/​docs/​WEEK3_​REPORT_​SLIDES_​ASSIGNMENT.md

Chốt ứng dụng và số liệu mới — https:/​/​github.com/​NeyuQ3306/​expense-tracker-oop/​blob/​main/​docs/​quyen/​week3/​APP_​FREEZE_​20261029.md

Nghiệm thu tuần 1 — https:/​/​github.com/​NeyuQ3306/​expense-tracker-oop/​blob/​main/​docs/​quyen/​WEEK1_​ACCEPTANCE_​20261022.md

Hai laptop tuần 2 — https:/​/​github.com/​NeyuQ3306/​expense-tracker-oop/​blob/​main/​docs/​quyen/​week2/​TWO_​MACHINE_​REVIEW_​20261028.md

Thủ công máy Trung — https:/​/​github.com/​NeyuQ3306/​expense-tracker-oop/​blob/​main/​docs/​trung/​week2/​MANUAL_​RESULTS_​20261027.md

Review UI — https:/​/​github.com/​NeyuQ3306/​expense-tracker-oop/​blob/​main/​docs/​quyen/​week3/​UI_​ACCEPTANCE_​20261029.md

Báo cáo hiện hành chờ review — https:/​/​github.com/​NeyuQ3306/​expense-tracker-oop/​pull/​16

Mã nguồn phần UI — https:/​/​github.com/​NeyuQ3306/​expense-tracker-oop/​tree/​1d35c3fb6c8e01fc773db794862cba99b5daacf8/​src

