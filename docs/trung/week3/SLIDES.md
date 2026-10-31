# Nội dung 29 slide và lời dẫn

App 1d35c3f; báo cáo Đại v1.2; 31/10/2026. Nội dung chính xem PPTX/PDF.


## Slide 1 Ứng dụng quản lý chi tiêu

- Ứng dụng quản lý chi tiêu
- Hỗ trợ nhập hóa đơn bằng ảnh với JavaFX và OCR
- BÀI TẬP LỚN LẬP TRÌNH HƯỚNG ĐỐI TƯỢNG
- Minh Quyền     Phan Trọng Trung     Văn Đại
- Học viện Công nghệ Bưu chính Viễn thông (PTIT)


Lời dẫn: Nhóm em xây dựng ứng dụng quản lý chi tiêu hỗ trợ đọc hóa đơn bằng ảnh. Điểm nhấn là kiểm tra và sửa kết quả OCR trước khi lưu. Bài trình bày đi theo tiến độ ba tuần, gắn thiết kế OOP với lớp thật trong source.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop


## Slide 2 Nội dung trình bày

- Nội dung trình bày
- 1
- 1. Bài toán, phạm vi và phân công
- 2. Tuần 1: nền tích hợp và thiết kế OOP
- 3. Tuần 2: OCR, xác nhận và lưu dữ liệu
- 4. Tuần 3: giao diện và sửa lỗi
- 5. Demo trên ứng dụng
- 6. Kết quả, hạn chế và hướng phát triển


Lời dẫn: Mạch kể đi theo ba tuần. Mỗi tuần nêu mục tiêu, phân công, kết quả, minh chứng, mức đạt và việc chuyển tiếp. Thời lượng theo nhóm thống nhất sau diễn tập; phần demo đầy đủ ba ảnh khoảng năm đến bảy phút tùy máy.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop


## Slide 3 Bài toán quản lý chi tiêu

- Bài toán quản lý chi tiêu
- 2
- Hóa đơn giấy
- hoặc ảnh chụp
- Thông tin từng món
- cần kiểm tra
- Lịch sử và tổng chi
- theo danh mục
- Nhập nhanh hơn, đồng thời giữ quyền sửa dữ liệu cho người dùng.
- Dữ liệu đã xác nhận phải được lưu và cộng tiền đúng một lần.


Lời dẫn: Nhập nhiều món từ hóa đơn bằng tay dễ thiếu hoặc sai danh mục. OCR giúp tạo bản nháp nhanh hơn nhưng có thể nhận sai, nên người dùng luôn kiểm tra trước khi xác nhận. Kết quả cần đúng ở bước lưu và thống kê.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/blob/main/README.md


## Slide 4 Phạm vi và nguồn kế thừa

- Phạm vi và nguồn kế thừa
- 3
- Nền kế thừa
- Phần nhóm phát triển
- JavaFX và nền quản lý chi tiêu
- OCR và sửa/xác nhận từng món
- Lưu chi tiêu bằng tệp
- Model hóa đơn và adapter giữa module
- Màn hình nhập, lịch sử, báo cáo
- Kiểm tra tiền, chống retry trùng và kiểm thử
- Giữ giấy phép MIT và ghi công source gốc. Ứng dụng chạy cục bộ với Java 21.


Lời dẫn: Nhóm kế thừa Amarjeet06/finance-tracker theo giấy phép MIT. Nền JavaFX và một số chức năng quản lý chi tiêu đã có. Nhóm bổ sung luồng hóa đơn, model, adapter, cơ chế lưu và bộ kiểm thử. Dữ liệu lưu cục bộ trong CSV/TXT, không dùng MySQL hoặc Spring Boot.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/blob/main/docs/README_UPSTREAM.md


## Slide 5 Phân công theo module

- Phân công theo module
- 4
- Thành viên
- Trách nhiệm chính
- Bàn giao tuần 3
- Minh Quyền
- Model, CSV, tích hợp
- UI và chốt bộ nộp
- Phan Trọng Trung
- JavaFX, lịch sử/thống kê
- Slide, demo, video dự phòng
- Văn Đại
- OCR, parser, phân loại
- Báo cáo và giới hạn OCR


Lời dẫn: Quyền phụ trách dữ liệu và tích hợp, Trung phụ trách JavaFX và lịch sử/thống kê, Đại phụ trách OCR và phân loại. Tuần 3, Quyền chủ trì cải thiện giao diện, Trung chủ trì slide/demo/video, Đại chủ trì báo cáo.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/blob/main/docs/WEEK3_REPORT_SLIDES_ASSIGNMENT.md


## Slide 6 Tuần 1: nền tích hợp

- Tuần 1: nền tích hợp
- 5
- Mục tiêu
- Công việc
- Kết quả chuyển tiếp
- Chạy nền ứng dụng
- JDK21 và JavaFX21
- Có hướng dẫn khởi chạy
- Thống nhất dữ liệu
- ReceiptDraft / ReceiptItemDraft
- UI và OCR dùng cùng hợp đồng
- Form sửa hóa đơn mẫu
- 3 món, 2 danh mục
- Ghép OCR ở tuần 2
- Đọc/ghi ổn định
- CSV, Unicode, phẩy/nháy
- Lưu và đọc lại dữ liệu


Lời dẫn: Tuần 1 tạo nền tích hợp. Trung làm form với dữ liệu mẫu trong khi Đại thử OCR riêng. Quyền thống nhất ReceiptDraft và cách lưu. Vì hợp đồng dữ liệu rõ, UI không phải chờ OCR hoàn hảo mới phát triển. Kết quả mẫu không phải kết quả OCR thật.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/blob/main/docs/ROADMAP.md


## Slide 7 Kiến trúc tích hợp thực tế

- Kiến trúc tích hợp thực tế
- 6
- JavaFX UI
- ReceiptConfirmationWindow
- OCR
- ReceiptExtractor
- Ghép và chuyển đổi
- ReceiptOcrBindings
- ReceiptStorageAdapter
- Lưu đã xác nhận
- ReceiptService
- ExpenseCsvStore
- spendings.csv
- Lịch sử / thống kê đọc cùng CSV thông qua ExpenseViewSupport


Lời dẫn: Sơ đồ thể hiện nhóm trách nhiệm của chương trình cục bộ. Giao diện nhận dữ liệu qua ports, ReceiptOcrBindings ghép engine và saver, adapter chuyển model, service/store ghi CSV. Lịch sử và thống kê đọc cùng nguồn dữ liệu. Đây không phải mô tả framework MVC.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/tree/1d35c3fb6c8e01fc773db794862cba99b5daacf8/src


## Slide 8 Sơ đồ lớp rút gọn

- Sơ đồ lớp rút gọn
- 7
- «interface» ReceiptExtractor
- extract(Path): ReceiptDraft
- TesseractReceiptExtractor
- implements ReceiptExtractor
- ReceiptDraft
- receiptId, merchant, date, totalVnd
- ReceiptItemDraft
- name, quantity, lineAmountVnd, category
- chứa danh sách 1..* món hợp lệ khi lưu
- ReceiptConfirmationWindow dùng ReceiptUiPorts.Extractor / Saver
- ReceiptStorageAdapter chuyển ReceiptEditorState ↔ ReceiptDraft


Lời dẫn: Đây là sơ đồ lớp rút gọn. TesseractReceiptExtractor triển khai ReceiptExtractor. ReceiptDraft chứa danh sách ReceiptItemDraft. UI dùng Extractor/Saver của ReceiptUiPorts và adapter chuyển đổi, không trực tiếp tự xử lý OCR hoặc ghi tệp. Mũi tên phụ thuộc không đồng nghĩa mọi quan hệ đều là kế thừa.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/tree/1d35c3fb6c8e01fc773db794862cba99b5daacf8/src


## Slide 9 Áp dụng OOP bằng code thực tế

- Áp dụng OOP bằng code thực tế
- 8
- Nguyên tắc
- Ví dụ trong source
- Lợi ích
- Đóng gói
- ReceiptDraft: private final, List.copyOf
- Giữ snapshot dữ liệu
- Trừu tượng
- ReceiptExtractor, UI Extractor / Saver
- Tách UI khỏi cách đọc/lưu
- Đa hình
- Gọi engine qua interface
- Thay engine khi kiểm thử
- Kế thừa
- MainMenuWindow extends Application
- Tham gia vòng đời JavaFX
- Ghép đối tượng qua Bindings và adapter là trọng tâm của thiết kế.


Lời dẫn: Đóng gói thể hiện ở private final và List.copyOf trong model. Trừu tượng là các interface engine và ports. Đa hình là gọi extract qua interface và thay engine khi test. Kế thừa thực tế có MainMenuWindow extends Application và các Task. Thiết kế chính ưu tiên ghép đối tượng qua hợp đồng.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/tree/1d35c3fb6c8e01fc773db794862cba99b5daacf8/src


## Slide 10 Chốt tuần 1 và bước chuyển tuần 2

- Chốt tuần 1 và bước chuyển tuần 2
- 9
- Form mẫu cho sửa ngày, tổng tiền, tên món và danh mục.
- CSV bảo toàn dữ liệu tiếng Việt, dấu phẩy và dấu nháy.
- Model và ports tạo điểm ghép giữa OCR, giao diện và lưu trữ.
- Tuần 2 bổ sung OCR thật cùng trạng thái chờ, hủy và lỗi.


Lời dẫn: Tuần 1 đã chốt phạm vi ngày 22/10: form mẫu nhiều món/hai danh mục, hợp đồng model, lưu và đọc lại, OCR độc lập. Laptop lịch sử có 283 checks tại6337fd7; CI tổng hợp có293, không gán hai số cho cùng lượt. Chuyển tuần2 để nối ảnh thật và xử lý chờ/hủy/lỗi.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/blob/main/docs/trung/week2/DEMO.md


## Slide 11 Tuần 2: luồng từ ảnh đến chi tiêu

- Tuần 2: luồng từ ảnh đến chi tiêu
- 10
- Chọn ảnh
- OCR nền
- trả bản nháp
- Người dùng
- kiểm tra và sửa
- Xác nhận
- và kiểm tra hợp lệ
- Lưu từng món
- vào CSV
- Lịch sử
- và thống kê
- Hủy hoặc OCR lỗi: giữ bản đang sửa và cho phép nhập tay.


Lời dẫn: OCR chỉ tạo bản nháp, không tự ghi chi tiêu. Người dùng kiểm tra ngày, tổng, các món và danh mục. UI kiểm tra hợp lệ rồi mới gọi saver. Nếu lỗi hoặc hủy thì giữ dữ liệu đang sửa. Sau lưu thành công form khóa và người dùng mở lịch sử/thống kê.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/tree/1d35c3fb6c8e01fc773db794862cba99b5daacf8/src


## Slide 12 Trạng thái UI và xử lý bất đồng bộ

- Trạng thái UI và xử lý bất đồng bộ
- 11
- Trạng thái
- Giao diện
- Dữ liệu
- Đang sửa
- Cho sửa, thêm/xóa món
- Chưa ghi CSV
- Đang OCR
- Progress và Hủy đọc ảnh
- Giữ nháp trước khi có kết quả
- Lỗi / hủy OCR
- Cho tiếp tục nhập tay
- Không tự lưu
- Đang lưu / lưu thành công
- Khóa thao tác phù hợp
- Retry cùng snapshot / UUID
- Task giữ giao diện phản hồi trong khi OCR và ghi tệp chạy nền.


Lời dẫn: Task đưa OCR và I/O ra ngoài JavaFX Application Thread. Khi đang đọc, UI hiện progress và Hủy đọc ảnh. Khi hủy/lỗi, bản nháp được giữ. Khi lưu, snapshot và UUID phục vụ retry cùng yêu cầu. Hủy OCR không phải thao tác hoàn tác một hóa đơn đã lưu.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/tree/1d35c3fb6c8e01fc773db794862cba99b5daacf8/src/ReceiptConfirmationWindow.java


## Slide 13 Quy tắc tiền và số lượng

- Quy tắc tiền và số lượng
- 12
- Món
- Số lượng
- Thành tiền cả dòng
- Sữa
- 2
- 40.000đ
- Bánh mì
- 1
- 25.000đ
- Vở học
- 3
- 30.000đ
- Tổng hóa đơn
- 95.000đ
- Tổng chi = Σ thành tiền dòng. Không nhân lại số lượng.
- Ví dụ 6 chai DASANI có thành tiền 26.400đ: lưu 26.400đ, không phải 158.400đ.


Lời dẫn: Thành tiền là tiền cả dòng đã gồm số lượng. Mẫu 40000+25000+30000 bằng 95000. Không nhân lại 40000 với 2 hoặc 30000 với 3. Ví dụ DASANI có SL 6 và thành tiền 26400 thì lưu 26400. Long có thể null biểu thị chưa biết; 0 là giá trị có ý nghĩa. Số lượng dùng BigDecimal và có thể là 0.5.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/tree/1d35c3fb6c8e01fc773db794862cba99b5daacf8/src/ReceiptService.java


## Slide 14 Lưu dữ liệu và chống retry trùng

- Lưu dữ liệu và chống retry trùng
- 13
- ReceiptEditorState
- Snapshot / requestId
- ReceiptStorageAdapter
- toDraft()
- ReceiptService
- validate()
- ExpenseCsvStore kiểm tra ReceiptId trước khi thêm các dòng món.
- Cùng ID và cùng dữ liệu: không ghi thêm lần nữa.
- Tổng bill chỉ là metadata, không tạo thêm một khoản chi.
- Giới hạn: cùng ảnh với ID mới vẫn có thể nhập lại.


Lời dẫn: ReceiptSaveAttempt giữ snapshot và ID nếu lần lưu chưa rõ kết quả. ExpenseCsvStore trả về không thêm khi cùng ID và cùng dữ liệu; báo lỗi nếu cùng ID nhưng dữ liệu khác. Chưa có phát hiện cùng ảnh nhập lại bằng ID mới. Mỗi món là một dòng chi, tổng hóa đơn là metadata.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/tree/1d35c3fb6c8e01fc773db794862cba99b5daacf8/src/ExpenseCsvStore.java


## Slide 15 Kiểm thử và nghiệm thu tuần 2

- Kiểm thử và nghiệm thu tuần 2
- 14
- Lớp kiểm tra
- Minh chứng
- Điều được xác nhận
- Tự động Windows
- 521 kiểm tra trên mỗi laptop
- Hồi quy và hợp đồng module
- UI / JVM restart
- Log riêng trong suite
- Lưu, đọc lại, hủy và retry
- Thủ công hai laptop
- Ảnh, CSV và hash trước/sau
- Luồng người dùng thực tế
- Ảnh OCR thật
- Bộ 3 ảnh chính + 1 dự phòng
- Kết quả trước sửa và giới hạn
- Tách kiểm thử logic, thao tác UI và độ đúng OCR trước sửa.


Lời dẫn: 521 là số kiểm tra/assertions do runner đếm, không phải khẳng định 521 test case độc lập. Hai laptop có log riêng. Có model contract và JVM restart. Kiểm thử bằng engine giả, native OCR và ảnh thật là các loại bằng chứng khác nhau. Hai mốc máy có code app/test Java tương đương theo biên bản, không có HEAD giống hệt.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/blob/main/docs/quyen/week2/TWO_MACHINE_REVIEW_20261028.md


## Slide 16 Tuần 2: OCR trước sửa trên 4 ảnh

- Tuần 2: OCR trước sửa trên 4 ảnh
- 15
- Trường đo
- Kết quả trước sửa
- Ý nghĩa
- Ngày mua
- 4 / 4 ảnh
- Đúng trong lần đo demo
- Tổng hóa đơn
- 4 / 4 ảnh
- Vẫn phải đối chiếu ảnh gốc
- Tên cửa hàng
- 2 / 4 ảnh
- Có lỗi dấu/chữ
- Món đủ trường
- 4 / 6 món kỳ vọng
- Có món thiếu hoặc sai danh mục
- Số liệu tuần 2. Bộ ảnh phát triển chọn có chủ đích, chưa phải holdout.


Lời dẫn: Đây là số liệu lịch sử tuần 2: ngày/tổng4/4, cửa hàng2/4, món4/6. Bản tích hợp tuần3 đo lại ở phụ lục đạt5/6 món trên cùng bộ demo4. Không đổi nhãn log cũ hoặc gọi bộ phát triển là holdout.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/blob/main/docs/quyen/week2/TWO_MACHINE_REVIEW_20261028.md


## Slide 17 Chốt tuần 2 trong phạm vi đã nghiệm thu

- Chốt tuần 2 trong phạm vi đã nghiệm thu
- 16
- Đã có luồng ảnh, sửa/xác nhận, CSV, lịch sử và thống kê.
- Dữ liệu vẫn còn sau khi mở lại ứng dụng trong nghiệm thu tuần 2.
- 3 ảnh chính sau sửa đúng: tăng 5 dòng món, tổng 64.400đ.
- Tuần 3 tập trung giao diện và hồ sơ, giữ rõ giới hạn OCR.


Lời dẫn: Tuần 2 đạt phạm vi kỹ thuật qua hai laptop Quyền và Trung, có sửa tay. Ba ảnh chính tăng5dòng/64400Food. Hai máy có tổng cuối khác vì dữ liệu lịch sử và một lần nhập lại MINISTOP với UUID mới đã giải thích. Tuần3 hoàn thiện giao diện, OCR và bộ nộp.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/blob/main/docs/quyen/week2/TWO_MACHINE_REVIEW_20261028.md


## Slide 18 Tuần 3: giao diện dùng chung

- Tuần 3: giao diện dùng chung
- 17
- Menu chia nhóm
- Nút chính nổi bật
- Font và màu đồng bộ


Lời dẫn: Quyền chủ trì thẩm mỹ UI, Trung review laptop. Ảnh menu thuộc lượt review29/10 được hướng dẫn03a6acd, không phải ảnh chạy demo cuối1d35c3f. Chưa có logSHAriêng lượt cuối của Trung như biên bản ghi.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/blob/main/docs/quyen/week3/UI_ACCEPTANCE_20261029.md


## Slide 19 Sửa lỗi bố cục qua review laptop

- Sửa lỗi bố cục qua review laptop
- 18
- Kích thước tối thiểu và nút cố định
- Bỏ lọc khôi phục prompt và tổng tiền


Lời dẫn: Review phát hiện cửa sổ lịch sử/thống kê co quá nhỏ, prompt mất sau Bỏ lọc và vùng chi tiết thấp. Mã sửa 03a6acd thêm kích thước tối thiểu, nội dung cuộn, nút hành động bên ngoài và prompt riêng. Trung gửi ảnh thử lại đạt. Lượt cuối chưa có log SHA riêng từ laptop như biên bản ghi. Chốt UI không đồng nghĩa chốt mọi nhiệm vụ tuần 3.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/blob/main/docs/quyen/week3/UI_ACCEPTANCE_20261029.md


## Slide 20 Demo chính: ba ảnh hóa đơn thật

- Demo chính: ba ảnh hóa đơn thật
- 19
- Ảnh / bước
- Kiểm tra và sửa trước khi lưu
- Mức tăng lũy kế
- Hako 00003116
- 1 món, ngày 11/10/2022, Food
- 1 dòng / 15.000đ
- MINISTOP 00002140
- Sửa cửa hàng; 3 món, Food
- 4 dòng / 38.000đ
- Co.op 00005659
- Sửa tên DASANI; SL 6 / 26.400đ
- 5 dòng / 64.400đ
- Kiểm tra
- Bỏ lọc lịch sử/thống kê; mở lại
- Tăng Food 64.400đ
- Dự phòng 00002906
- Chỉ lưu khi cần thêm ảnh này
- Cả 4: 6 dòng / 90.400đ
- Ghi dữ liệu ban đầu. Nếu OCR lỗi/chậm, nói rõ chuyển nhập tay hoặc video.


Lời dẫn: Demo chính dùng ba ảnh: Hako15000 một món, MINISTOP23000 ba món và Co.op26400 một món. Tổng tăng5dòng64400Food so với baseline. Bản tích hợp đã phục hồi DASANI SL6/26400/Food nhưng cần sửa tên; MINISTOP cần sửa cửa hàng. Dự phòng chỉ khi dùng thêm mới thành6dòng90400. Đối chiếu thực tế, đóng toàn bộ ứng dụng và mở lại.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/blob/main/docs/quyen/week3/APP_FREEZE_20261029.md


## Slide 21 Ca bổ sung: chặn tổng lệch và hai danh mục

- Ca bổ sung: chặn tổng lệch và hai danh mục
- 20
- Ảnh CI, chế độ mẫu
- Muốn lưu: mở form OCR
- 3 món / 2 danh mục
- Thử lệch 95.001 → 95.000


Lời dẫn: Ảnh form này lấy từ CI UI40888904487, checkoutb09edb8 cùng tree app1d35c3f; đang ở chế độ mẫu không lưu. Khi demo ca lưu thật phải mở Hóa đơn OCR/nhập tay rồi nạp mẫu. Mẫu95000 cóFood65000/Education30000. Sửa95001 để chứng minh chặn, trả95000 và lưu. Sau ba ảnh chính cộng mẫu, nếu baseline0 có8dòng159400, Food129400/Education30000.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/tree/1d35c3fb6c8e01fc773db794862cba99b5daacf8/src/ReceiptEditorState.java


## Slide 22 Minh chứng UI đã review ngày 29/10

- Minh chứng UI đã review ngày 29/10
- 21
- Ảnh review UI 03a6acd: 3 dòng, 95.000đ
- Food 65.000đ / Education 30.000đ. Ảnh lịch sử, không phải lượt demo app cuối.


Lời dẫn: Ảnh lịch sử/thống kê thuộc reviewUI29/10 ở mốc hướng dẫn03a6acd, thể hiện3dòng95000Food65000/Education30000. Đây là minh chứng lịch sử cho UI và không thay ảnh demo app cuối. Nếu dùng trong báo cáo phải giữ chú thích phiên bản.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/blob/main/docs/quyen/week3/UI_ACCEPTANCE_20261029.md


## Slide 23 Hạn chế và hướng phát triển

- Hạn chế và hướng phát triển
- 22
- Hạn chế hiện tại
- Hướng phát triển
- Tên/món/danh mục có thể sai
- Bộ ảnh độc lập và đo mức sửa tay
- Chưa tự phân bổ VAT/phí/giảm giá
- Quy tắc phân bổ và test tiền tương ứng
- ID mới có thể nhập lại cùng ảnh
- Nhận diện trùng có kiểm soát
- Ảnh/độ phân giải/DPI đa dạng
- Mở rộng kiểm thử và khả năng tiếp cận


Lời dẫn: PR13OCR và PR15UI đã merge vào app1d35c3f. OCR vẫn có thể sai tên/ngày/tổng/món; bộ12 là tập phát triển, chưa có holdout. Chưa tự phân bổ VAT/phí/giảm giá; chưa dò trùng ảnh cóIDmới. Ngân sách tháng chưa có nghiệm thu, giữ là hướng phát triển.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/blob/main/docs/quyen/week2/TWO_MACHINE_REVIEW_20261028.md


## Slide 24 Kết luận

- Kết luận
- 23
- Tuần 1 tạo nền model, giao diện mẫu và lưu dữ liệu.
- Tuần 2 hoàn thành luồng OCR có kiểm tra và sửa trước lưu.
- Tuần 3 đã tích hợp UI và OCR; còn diễn tập và duyệt bộ nộp.
- Bản nộp cuối cần đồng bộ source, báo cáo, slide và video demo.


Lời dẫn: Tuần1 tạo nền, tuần2 nghiệm thu luồng có sửa tay, tuần3 tích hợp UI và OCR. Slide/kịch bản được bàn giao để review; vẫn cần ảnh và video chạy thật trên laptop cuối, diễn tập và Quyền duyệt bộ nộp. Không ký thay các bước chưa thực hiện.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/blob/main/docs/quyen/week3/UI_ACCEPTANCE_20261029.md


## Slide 25 Phụ lục: câu hỏi OOP thường gặp

- Phụ lục: câu hỏi OOP thường gặp
- 24
- Câu hỏi
- Trả lời ngắn
- Vì sao dùng interface?
- Tách UI khỏi engine/lưu, thay được khi test
- Vì sao snapshot bất biến?
- Giữ nguyên dữ liệu và ID của lần retry
- Vì sao dùng Task?
- OCR/I/O không chặn JavaFX Application Thread
- Chống trùng đến mức nào?
- Cùng ReceiptId và dữ liệu, chưa dò ảnh trùng
- Có cần cây kế thừa lớn?
- Không. Thiết kế ưu tiên ghép qua hợp đồng


Lời dẫn: Dùng khi hỏi đáp. Interface giúp tách module và thay engine khi test. Snapshot giữ dữ liệu và UUID khi retry. Task tránh chặn luồng UI. Chống trùng hiện dựa ReceiptId, chưa phát hiện cùng ảnh với ID mới. Không cần ép mọi lớp thành cây kế thừa.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/tree/1d35c3fb6c8e01fc773db794862cba99b5daacf8/src


## Slide 26 Phụ lục: schema CSV và tính toàn vẹn

- Phụ lục: schema CSV và tính toàn vẹn
- 25
- Nhóm trường
- Cột CSV
- Cách dùng
- Khoản chi
- Date, Amount, Category, Notes
- Lịch sử và thống kê
- Liên kết hóa đơn
- ReceiptId, Merchant, ReceiptTotalVnd
- Đối chiếu và retry
- Thông tin món
- Quantity, ItemName
- Giữ số lượng và tên món
- Amount lưu thành tiền của từng món.
- ReceiptTotalVnd chỉ dùng đối chiếu, không cộng vào tổng chi.


Lời dẫn: Mỗi món tạo một row. Amount mới là số tiền để cộng tổng chi. ReceiptTotalVnd lặp trên các row chỉ là metadata đối chiếu. CsvCodec xử lý dấu nháy và phẩy. Khóa synchronized chỉ bảo vệ trong JVM, không phải cơ chế phân tán giữa nhiều tiến trình.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/tree/1d35c3fb6c8e01fc773db794862cba99b5daacf8/src/ExpenseCsvStore.java


## Slide 27 Phụ lục: OCR trên bản tích hợp tuần 3

- Phụ lục: OCR trên bản tích hợp tuần 3
- 26
- Chỉ tiêu trước sửa
- 12 ảnh phát triển
- Bộ demo 4 ảnh
- Món đúng đủ trường
- 8 / 19
- 5 / 6
- Ngày đúng
- 11 / 12
- 4 / 4
- Tổng đúng
- 11 / 12
- 4 / 4
- Cửa hàng đúng
- 3 / 12
- 2 / 4
- Trường sửa / thêm / xóa
- 30 / 0 / 1
- 3 / 0 / 0
- App 1d35c3f. Phép đo CI cùng cây mã, chưa phải demo laptop cuối.


Lời dẫn: Bản tích hợp tuần3 đo trênCIcùng tree app1d35c3f: bộ12ảnh đạt8/19 món, tổng/ngày11/12, cửa hàng3/12, sửa30trường/thêm0/xóa1. Bộdemo4 đạt5/6món, tổng/ngày4/4, cửa hàng2/4, sửa3trường/thêm0/xóa0. CIrunner546 checks đếm được, modelcontract/restart báo riêng; UIworkflow18viewport/prompt. CIkhôngthaylaptop.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop/blob/main/docs/quyen/week3/APP_FREEZE_20261029.md


## Slide 28 Phụ lục: nguồn và phiên bản

- Phụ lục: nguồn và phiên bản
- 27
- Source gốc: Amarjeet06/finance-tracker, giấy phép MIT.
- Repo nhóm: NeyuQ3306/expense-tracker-oop.
- Ảnh hóa đơn ReceiptVQA: CC BY-NC-SA 4.0, giữ ghi công riêng.
- App demo: 1d35c3f. Báo cáo Đại v1.2 / PR16. Hồ sơ main: d2abaca.
- Mẫu thiết kế: SLIDE.pdf. Ảnh CI và ảnh laptop ghi nguồn riêng.


Lời dẫn: Appchốt1d35c3f; mainhồsơd2abaca. Báo cáo Đại v1.2ởPR16head20af059. CodeMIT, ảnhReceiptVQA CC BY-NC-SA4.0Thanh-PhongLe vàcộngsự. Ảnhlaptop03a6acd và ảnhCIb09edb8 đượcghi nguồn riêng; khônggánthành minhchứng demo cuối.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop


## Slide 29 Câu hỏi và thảo luận

- Cảm ơn thầy cô và các bạn đã lắng nghe!
- Câu hỏi và thảo luận


Lời dẫn: Mời thầy cô đặt câu hỏi. Mở phụ lục hoặc code đúng lớp khi cần. Nếu chưa có phép đo hoặc chưa triển khai chức năng, nói rõ thay vì đoán.


Nguồn: https://github.com/NeyuQ3306/expense-tracker-oop
