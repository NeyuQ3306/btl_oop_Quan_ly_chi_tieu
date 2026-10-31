# Báo cáo ứng dụng quản lý chi tiêu hỗ trợ nhập hóa đơn bằng ảnh



Nhóm thực hiện: Minh Quyền · Trọng Trung · Văn Đại

Chủ trì biên soạn và tổng hợp: Văn Đại

Phiên bản báo cáo 1.2 · Ngày 31 tháng 10 năm 2026

Báo cáo trình bày quá trình xây dựng ứng dụng JavaFX qua ba tuần: tạo nền tích hợp, hoàn thiện luồng nhập hóa đơn và nghiệm thu, sau đó cải thiện giao diện và chuẩn bị bộ nộp. Ứng dụng sử dụng OCR để tạo bản nháp; người dùng đối chiếu, sửa và xác nhận trước khi các món được ghi vào sổ chi tiêu CSV.

Kết quả chính: tuần 1 tạo nền model, lưu dữ liệu, giao diện mẫu và OCR độc lập; tuần 2 nghiệm thu luồng đầu cuối trên hai laptop qua PR #8. Tuần 3 đã tích hợp giao diện PR #15 và cải tiến OCR PR #13. Bản tích hợp được đo lại trên Windows CI: 8/19 món đúng đủ trường ở bộ 12 ảnh phát triển; bộ demo 3+1 đạt 5/6 món và 4/4 tổng trước sửa tay.

Mốc ứng dụng: 1d35c3fb6c8e01fc773db794862cba99b5daacf8, cùng cây nguồn bản đo OCR 1a0db46 và ảnh UI b09edb8. Hồ sơ đồng bộ main d2abaca sau PR #17; SHA ứng dụng không đổi. Ảnh JavaFX trong báo cáo dùng dữ liệu mẫu CI, không thay nghiệm thu laptop. Nhóm tiếp tục đối chiếu slide/demo và duyệt bộ nộp.

Phạm vi nghiệm thu tuần 2 là ba ảnh chính và một ảnh dự phòng, có sửa tay. Kết quả kiểm thử chức năng không được dùng thay độ chính xác OCR trên ảnh thật; tập ảnh phát triển không phải tập đánh giá độc lập.

# Mục lục và cách đọc báo cáo



Chương 1 giới thiệu bài toán, phạm vi và kế hoạch. Chương 2 mô tả nền tích hợp tuần 1, thiết kế đối tượng và lưu dữ liệu. Chương 3 giải thích luồng đầu cuối tuần 2, thuật toán OCR, giao diện, dữ liệu demo và nghiệm thu hai máy. Chương 4 ghi nhận các cải tiến tuần 3 và điều kiện chốt. Chương 5 tổng kết đóng góp, giới hạn và hướng phát triển. Các phụ lục cung cấp hướng dẫn vận hành, bảng kiểm và danh mục minh chứng.

Các ký hiệu [S1] đến [S20] dẫn tới danh mục nguồn ở cuối báo cáo. Nguồn mã được ghim theo commit; số liệu giữ nguyên mốc chạy được ghi trong biên bản. Khi tài liệu cũ còn dòng “đang chờ tích hợp”, trạng thái PR hiện tại và phân công mới được dùng để xác định tiến độ, còn dữ liệu chạy cũ vẫn giữ SHA gốc.

Ba loại kết quả được phân biệt: độ đúng trước sửa của OCR; kết quả lưu và thống kê sau người dùng sửa; thời gian thực thi OCR. Ví dụ một hóa đơn lưu đúng sau sửa không chứng minh OCR đã nhận đúng ban đầu.

Không dùng số lượng commit để suy ra nhiệm vụ đã đạt. Mỗi tuần đều đối chiếu mục tiêu, công việc, kết quả, minh chứng, tiêu chí chốt và việc chuyển tiếp.
| Nội dung | Trang |
| --- | --- |
| Chương 1 Bài toán và kế hoạch | 3 |
| Chương 2 Tuần 1 và thiết kế OOP | 4–6 |
| Chương 3 Tuần 2 và đánh giá | 7–10 |
| Chương 4 Tuần 3 và ảnh giao diện | 11–14 |
| Chương 5 Tổng kết | 15 |
| Phụ lục A Hướng dẫn chạy và demo | 16 |
| Phụ lục B Danh mục minh chứng | 17–18 |
| Phụ lục C Nguồn và chốt phiên bản | 19 |

# 1 Bài toán và kế hoạch thực hiện



## 1.1 Bài toán và mục tiêu

Việc nhập thủ công từng khoản chi dễ bỏ sót món, nhầm danh mục hoặc cộng trùng tiền hóa đơn. Mục tiêu của nhóm là bổ sung khả năng đọc ảnh hóa đơn vào ứng dụng quản lý chi tiêu trên máy tính, đồng thời giữ bước kiểm tra của người dùng. Luồng mục tiêu là chọn ảnh, nhận dạng, sửa từng món, xác nhận, lưu, xem lịch sử và thống kê, rồi mở lại ứng dụng để kiểm tra dữ liệu.

## 1.2 Phạm vi công nghệ

Nhóm giữ Java 21, JavaFX 21 và CSV/TXT từ nền Finance Tracker. Không chuyển sang Spring Boot, cơ sở dữ liệu hoặc dịch vụ LLM. OCR dùng Tesseract và bộ nhận dạng bổ sung cục bộ khi được cài đặt. Các chức năng tiết kiệm có trong source gốc không được mô tả thành ngân sách tháng theo danh mục đã nghiệm thu. [S1, S2]

## 1.3 Nguồn kế thừa và phần phát triển

Source khảo sát là Amarjeet06/finance-tracker tại 6805e9e0cffc86e9d915d818d7af9268e48da7b0. Nhóm kế thừa nền cửa sổ JavaFX, nhập khoản chi, lịch sử, biểu đồ, danh mục và mục tiêu tiết kiệm; bổ sung model hóa đơn, hợp đồng OCR, parser, gợi ý danh mục, màn hình sửa bản nháp, lưu từng món và bộ minh chứng kiểm thử. Giấy phép MIT của code được giữ; giấy phép ảnh được ghi riêng. [S1, S2]
| Tuần | Mục tiêu | Phân công chính |
| --- | --- | --- |
| 1 | Nền chạy và hợp đồng tích hợp | Quyền: model/CSV; Trung: UI mẫu; Đại: OCR độc lập |
| 2 | Luồng ảnh đến lưu và mở lại | Quyền: tích hợp/lưu; Trung: UI và máy 2; Đại: ảnh/đáp án/đánh giá |
| 3 | Hoàn thiện bản nộp | Quyền: UI/chốt; Trung: slide/demo; Đại: báo cáo và cảnh báo OCR |

Theo phân công 28/10, Đại chủ trì toàn bộ báo cáo; Quyền cung cấp và review dữ liệu/OOP, Trung cung cấp UI/demo. Trình tự chốt là review nguồn và giao diện, kiểm tra phần thay đổi, đồng bộ ảnh/SHA/tài liệu, rồi mới chốt bộ nộp. [S3]

# 2 Tuần 1 xây dựng nền tích hợp



## 2.1 Mục tiêu và công việc

Tuần 1 cần chạy được ứng dụng nền, thống nhất dữ liệu giữa các thành viên, kiểm tra lưu và mở lại, dựng UI hóa đơn mẫu, đồng thời thử OCR độc lập. Nhóm không đặt điều kiện OCR hoàn hảo để chốt tuần này. Quyền xây model và bộ lưu; Trung dựng form sửa nhiều món; Đại chuẩn bị bộ ảnh, đọc text và ghi các bố cục chưa xử lý được. [S4, S5]

## 2.2 Hợp đồng dữ liệu

ReceiptDraft đại diện bản nháp hóa đơn với receiptId, merchant, purchaseDate, totalVnd, items và warnings. ReceiptItemDraft chứa name, quantity, lineAmountVnd và category. Long dùng cho VND nguyên, BigDecimal dùng cho số lượng như 0.5; LocalDate tách ngày khỏi chuỗi hiển thị. Giá trị null được giữ khi OCR chưa đọc được, khác với 0 là giá trị tiền có nghĩa.

## 2.3 Bất biến và trách nhiệm

Các trường model là private final; danh sách được sao chép bằng List.copyOf. UI tạo bản mới khi chỉnh sửa và giữ receiptId cho cùng yêu cầu. Đóng gói hạn chế sửa dữ liệu ngoài ý muốn; composition thể hiện hóa đơn chứa nhiều món. Model bản nháp cho phép thiếu dữ liệu, còn validation trước lưu kiểm tra đầy đủ các điều kiện nghiệp vụ. Đây là hai thời điểm khác nhau trong vòng đời dữ liệu. [S5, S6]
| Tiêu chí | Kết quả và minh chứng |
| --- | --- |
| Cùng bản ứng dụng | Biên bản ghi 6337fd7; log Trung/Đại 283 checks, Quyền xác nhận |
| Lưu và mở lại | Log/model contract/JVM restart và hồ sơ thao tác |
| UI nhiều món | Mẫu ít nhất 3 món và 2 danh mục, chặn lệch tổng |
| OCR độc lập | Có đầu ra và danh sách lỗi; ảnh Việt Nam 0/6 món đúng |
| Bộ tổng hợp | CI 1d17582: 293 assertions, không gán cho log laptop 283 |

Biên bản 22/10 kết luận đủ phạm vi tuần 1. Các việc chuyển tuần 2 gồm sửa parser dòng xuống hàng, loại metadata giả món, nối OCR vào UI, xử lý lỗi/hủy và kiểm tra ảnh → sửa → lưu → mở lại. [S4]

# 2.4 Thiết kế lớp và áp dụng OOP



Thiết kế sử dụng các lớp có trách nhiệm cụ thể và các interface nhỏ ở ranh giới. ReceiptExtractor mô tả thao tác đọc ảnh; TesseractReceiptExtractor hiện thực giao thức đó. ReceiptTextParser nhận văn bản để tách trường; KeywordClassifier chỉ gợi ý danh mục. ReceiptOcrBindings nối engine với UI qua ReceiptUiPorts, tránh đưa thao tác lưu vào lớp nhận dạng.

ReceiptEditorState là ảnh chụp trạng thái của form, tách khỏi hợp đồng ReceiptDraft dùng chung. ReceiptStorageAdapter chuyển đổi hai kiểu dữ liệu. ReceiptService kiểm tra dữ liệu xác nhận và ủy quyền cho ExpenseCsvStore. CsvCodec xử lý định dạng, AtomicFiles xử lý thay tệp. UI chịu trách nhiệm hỏi xác nhận; tên saveConfirmed không tự chứng minh người dùng đã bấm xác nhận.

Đa hình xuất hiện khi UI gọi hợp đồng Extractor và có thể dùng engine thật hoặc giả lập trong kiểm thử. Việc thay engine không yêu cầu thay cấu trúc CSV. Nhóm ưu tiên composition và interface; không tạo cây kế thừa chỉ để minh họa OOP. Đối tượng bất biến và sao chép danh sách bảo vệ dữ liệu giữa các tầng. [S5, S6]

Sơ đồ biểu diễn quan hệ sử dụng và chứa dữ liệu trong mã tại main được đối chiếu. Mũi tên là phụ thuộc hoặc truyền dữ liệu, không mặc định là quan hệ kế thừa. ReceiptDraft chứa danh sách ReceiptItemDraft; các adapter nối model với trạng thái UI.

# 2.5 Thiết kế lưu CSV và kiểm soát tiền



Mỗi món được lưu thành một dòng trong spendings.csv; không thêm dòng tổng hóa đơn. Schema gồm Date, Amount, Category, Notes, ReceiptId, Merchant, ReceiptTotalVnd, Quantity, ItemName. Bốn cột đầu giữ khả năng đọc của giao diện nền; năm cột sau lưu quan hệ hóa đơn. ReceiptTotalVnd lặp theo món chỉ là metadata, không cộng vào thống kê. [S5, S6]

Thành tiền đã là tiền của cả dòng. Với SL6 và thành tiền 26400, Amount là 26400; nhân thêm 6 sẽ tạo lỗi 158400. ReceiptService kiểm tra lượng dương, tiền không âm, trường bắt buộc và tổng các dòng bằng totalVnd. Math.addExact phát hiện tràn long; giới hạn 9007199254740991 bảo vệ vùng số nguyên biểu diễn chính xác khi giao diện nền chuyển sang double.

ExpenseCsvStore xác thực bản nháp rồi dựng toàn bộ các dòng cần ghi. Trong khóa cùng JVM, bộ lưu đọc dữ liệu hiện tại, kiểm tra ReceiptId và ghi một lần. Cùng ID và cùng nội dung trả false để biểu thị đã lưu; cùng ID nhưng khác nội dung bị chặn. Một ảnh được nhập lại với UUID mới vẫn là yêu cầu mới, nên cơ chế này không phải dò trùng ảnh.

CsvCodec đọc UTF-8, dấu phẩy, nháy kép, CR/LF trong trường có quote; khi ghi, nháy kép được nhân đôi. Bộ đọc kiểm tra header, số cột, ngày và tiền; không âm thầm bỏ dòng sai. Dữ liệu cũ bốn cột có thể được đọc và chuyển schema khi ghi thành công.

AtomicFiles ghi tệp tạm cùng thư mục rồi dùng ATOMIC_MOVE và REPLACE_EXISTING để thay tệp đích. Nếu hệ thống tệp không hỗ trợ thao tác này, lỗi được báo thay vì ghi từng phần. Bản .pre-week1.bak chỉ được tạo khi chưa tồn tại; đây không phải lịch sử sao lưu mọi lần ghi. Khóa synchronized chỉ có hiệu lực trong một JVM; chưa có khóa nhiều tiến trình và chưa cam kết bền vững khi mất điện.
| Rủi ro | Biện pháp thực tế |
| --- | --- |
| Cộng trùng tiền | Chỉ cộng Amount của từng món |
| Nhấn lưu lại | Giữ ID và kiểm tra nội dung đã lưu |
| Mất Unicode hoặc lệch cột | UTF-8 và codec quote CSV |
| Lỗi giữa lúc ghi | Tệp tạm và thay nguyên tử |
| Nhiều app cùng dữ liệu | Giới hạn vận hành một app mỗi thư mục |

# 3 Tuần 2 tích hợp OCR vào luồng sử dụng



## 3.1 Mục tiêu và luồng xử lý

Mục tiêu tuần 2 là chọn ảnh → OCR → xem/sửa/thêm/xóa món → xác nhận → CSV → lịch sử/thống kê → mở lại. OCR chạy ở tác vụ nền để không chặn JavaFX. UI nhận bản nháp, hiển thị cảnh báo và cho sửa cửa hàng, ngày, tổng, tên, lượng, thành tiền và danh mục. Hủy hoặc lỗi phải cho tiếp tục nhập tay. [S7, S8]

## 3.2 Tesseract và chuẩn bị ảnh

TesseractReceiptExtractor gọi tiến trình ngoài với vie+eng. Chế độ tự động so sánh lượt PSM4, lượt PSM6 trên ảnh chuẩn bị và lượt PSM6 trên ảnh gốc. ReceiptImagePreparation phục vụ xử lý ảnh; parser nhận text hoặc dữ liệu chuyển từ TSV. Bộ chọn chấm cấu trúc và nhất quán số học, không truy cập đáp án của bộ đánh giá. Có giới hạn file 20 MB, thời gian mặc định 20 giây mỗi lượt và tổng đầu ra 2 MB. [S6]

## 3.3 Parser và phân loại

ReceiptTextParser chuẩn hóa dòng, nhận ngày theo mẫu, phân biệt nhãn tổng với tổng hàng/thuế/tiền khách đưa, nhận bố cục bảng và nối tên với dòng số liệu khi có ngữ cảnh. Dòng địa chỉ, mã số thuế và metadata cần được loại khỏi món. Khi phép nhân lượng với đơn giá không khớp thành tiền, parser phát cảnh báo thay vì tự sửa tiền. KeywordClassifier dùng từ khóa để gợi ý; tên viết tắt hoặc OCR sai vẫn có thể rơi vào Other.

## 3.4 OCR bổ sung cục bộ

Khi cấu hình Python, LocalReceiptOcr gọi worker PP-OCRv5 mobile detection và Latin recognition. Bản bổ sung chỉ được xét nếu có lượng/thành tiền và tổng món khớp tổng hóa đơn, sau đó phải có điểm cao hơn bản Tesseract. Thời gian giới hạn 90 giây, stdout 2 MB; lỗi giữ bản Tesseract kèm thông báo. Model được chuẩn bị trước và kiểm tra hash, không tải lại khi đọc hóa đơn. Đây là OCR cục bộ, không phải LLM. [S9]

## 3.5 Ý nghĩa và giới hạn

Tổng cân bằng chỉ là điều kiện nhất quán; hai lỗi có thể bù nhau. Cửa hàng, tên món, ngày hoặc danh mục vẫn có thể sai. Vì vậy OCR chỉ giảm công nhập liệu, còn xác nhận người dùng và validation trước lưu là điều kiện bắt buộc.

# 3.6 Giao diện sửa dữ liệu và xử lý lỗi



Màn hình hóa đơn cho chọn ảnh và theo dõi trạng thái đọc. Sau khi nhận kết quả, người dùng đối chiếu với ảnh gốc, bổ sung dòng thiếu, xóa dòng thừa và sửa danh mục. Tổng món được tính lại để so với tổng hóa đơn. Dữ liệu thiếu không được tự điền ngày hiện tại hoặc số 0 cho đủ form. [S7]

ReceiptEditorState kiểm tra ngay trạng thái form trước xác nhận. Số tiền nhập VND là số nguyên không có dấu phân cách; số lượng có thể là 0.5. Validation UI giúp chỉ rõ dòng lỗi, còn validation ở ReceiptService bảo vệ điểm vào lưu. Hai lớp kiểm tra bổ sung cho nhau; backend không dựa duy nhất vào khả năng khóa nút của UI.

Ở luồng lưu, trạng thái xử lý và khóa form giúp hạn chế thao tác lặp. ID được giữ cho cùng yêu cầu để retry không thêm lại dữ liệu. Sau lưu, lịch sử và thống kê đọc nguồn CSV chung. Khi kiểm tra hóa đơn năm 2022, phải chọn bộ lọc phù hợp thay vì mặc định tháng hiện tại rồi kết luận mất dữ liệu.

ReceiptWarningPolicy chỉ loại cảnh báo lệch tổng cụ thể khi phép tính hiện tại đã khớp. Cảnh báo nguồn, VAT hoặc OCR có thể còn sau người dùng sửa. Điều này bảo toàn thông tin nhận dạng ban đầu nhưng có thể gây nhầm với lỗi dữ liệu hiện tại; tuần 3 cần làm rõ cách trình bày. Sau đó PR #15 đã cải thiện bố cục; cảnh báo nguồn vẫn cần người dùng đối chiếu, không được coi là lỗi dữ liệu hiện tại chỉ vì còn hiển thị.

Biên bản hai máy ghi nhận hủy OCR và chọn ảnh lỗi không làm thay đổi CSV, bản đang nhập vẫn có thể chỉnh sửa. Thông báo “OCR bổ sung chưa sẵn sàng; chạy lại cài đặt” còn quá chung: không đủ căn cứ để kết luận model hỏng. Cần phân biệt đầu vào hỏng, thiếu môi trường, timeout và lỗi đọc đầu ra. [S8] Bản tích hợp tuần 3 dừng OCR bổ sung khi có lỗi đầu vào/tiến trình đã xác định; một số lỗi tiến trình bổ sung vẫn dùng thông báo chung, nên giới hạn chẩn đoán chưa được loại bỏ hoàn toàn.
| Tình huống | Cách xử lý/giới hạn |
| --- | --- |
| Tổng món lệch tổng bill | Chặn lưu và yêu cầu sửa |
| Thiếu ngày hoặc cửa hàng | Giữ thiếu; người dùng đối chiếu và nhập |
| Hủy hoặc ảnh lỗi | Giữ dữ liệu đang nhập, cho nhập tay |
| Cùng ID khác dữ liệu | Báo lỗi, không ghi đè hóa đơn cũ |
| Nhập cùng ảnh với ID mới | Chưa tự phát hiện trùng |
| VAT/phí/giảm giá | Chưa tự phân bổ an toàn cho từng món |

# 3.7 Bộ demo và đánh giá OCR



Bộ demo cố định lấy từ ReceiptVQA gồm ba ảnh chính và một ảnh dự phòng. Ảnh và đáp án được khóa hash trong manifest. Bộ này được chọn có chủ đích để trình bày trường hợp đọc tốt, sửa danh mục và thêm món; không dùng để suy ra độ đúng trên mọi hóa đơn. [S10]

Ba ảnh chính sau sửa tạo 5 dòng món, tổng 64400 VND, toàn bộ Food. Nếu lưu cả ảnh dự phòng, tổng là 90400 VND với 6 dòng. Số tiền này là kết quả kỳ vọng sau đối chiếu và sửa; không phải tất cả đều do OCR đọc đúng.
| Ảnh | Ngày | Nội dung và tổng |
| --- | --- | --- |
| 00003116 | 11/10/2022 | Hako; Bánh tráng trộn; 15000 |
| 00002140 | 09/05/2023 | MINISTOP; 3 món 4000 + 13000 + 6000 = 23000 |
| 00005659 | 07/01/2023 | Saigon Co.op; DASANI SL6; 26400 |
| 00002906 dự phòng | 26/12/2022 | MINISTOP; Kẹo; 26000 |

Trên bản demo tuần 2, MINISTOP cần sửa tên cửa hàng và một danh mục; Co.op cần thêm dòng DASANI bị bỏ sót. Hako đọc đúng nội dung nhưng vẫn có thể còn cảnh báo tổng. Các thao tác sửa phải được mô tả khi trình bày, không bỏ qua để tạo ấn tượng OCR hoàn hảo.
| Chỉ tiêu 12 ảnh tại f05d16b | Tesseract | Có bổ sung |
| --- | --- | --- |
| Món đúng đủ trường | 4/19 | 7/19 |
| Tổng đúng | 10/12 | 11/12 |
| Ngày đúng | 10/12 | 11/12 |
| Cửa hàng đúng | 2/12 | 3/12 |
| Trường cần sửa | 39 | 30 |
| Dòng cần thêm / xóa | 1 / 3 | 1 / 1 |

Bảng so cùng source, đáp án và scorer trên Windows. Mẫu số 19 là số món; 12 là số hóa đơn. Tập đã dùng phát triển nên chưa phải holdout. Phép đo Linux khác môi trường không thay số Windows. [S9]

# 3.8 Nghiệm thu hai laptop và chốt tuần 2



Biên bản ngày 28/10 đối chiếu máy Quyền và máy Trung. Các thông số dưới đây được tổng hợp từ hồ sơ nghiệm thu, không phải một lượt chạy mới khi biên soạn báo cáo. [S8]
| Nội dung | Máy Quyền | Máy Trung |
| --- | --- | --- |
| SHA thực chạy | c32120e | b3d8af8 |
| Kiểm tra tự động | 521 PASS | 521 PASS |
| Màn hình và DPI | 2560×1600; 150% | 1920×1080; 125% |
| JDK | Oracle 21.0.11 | Temurin 21.0.12 |
| JavaFX | 21.0.12 | 21.0.12 |
| Ngày / tổng OCR demo | 4/4 và 4/4 | 4/4 và 4/4 |
| Cửa hàng / món đủ trường | 2/4 và 4/6 | 2/4 và 4/6 |
| CSV cuối | 7 dòng; 134400 | 10 dòng; 157400 |
| Food / Education / Other | 119400 / 15000 / 0 | 136400 / 15000 / 6000 |
| Thời gian bốn ảnh | 26,221–35,745 giây | 19,124–41,107 giây |

Model contract và JVM restart được báo riêng ngoài con số 521. Hai SHA không giống nhau; biên bản xác định source ứng dụng và test Java tương đương, khác ngoài tài liệu là runner thu phiên bản Java. Quyền chạy toàn runner sau vá trên PowerShell 5.1; Trung đo qua workaround và kiểm tra riêng bước thu phiên bản sau vá.

CSV sau lưu và cuối phiên ở máy Quyền khớp byte theo biên bản; SL6 lưu 26400, SL0.5 lưu 55000. Máy Trung có một hóa đơn MINISTOP nhập lại với ID mới, được ghi nhận và giải thích; không dùng chênh lệch tổng hai máy để kết luận sai tiền.

Mốc tuần 2 đạt trong phạm vi nghiệm thu có sửa tay: luồng đầu cuối, hai danh mục, chặn lệch tổng, hủy/ảnh lỗi, lưu và mở lại. PR #8 đã merge vào main theo trạng thái GitHub khi biên soạn. Nghiệm thu kỹ thuật này chưa đồng nghĩa bộ báo cáo, slide và giao diện tuần 3 đã chốt. [S11]

Việc chuyển tiếp: review các cải tiến OCR riêng, hoàn thiện UI ở hai cấu hình DPI, cập nhật minh chứng theo SHA mới nếu hành vi thay đổi, rồi đồng bộ bộ nộp.

# 4 Tuần 3 hoàn thiện giao diện và tích hợp OCR



Mục tiêu tuần 3 là hoàn thiện trải nghiệm và bộ nộp dựa trên bản đã nghiệm thu. Quyền chủ trì UI và tích hợp; Trung review UI, slide/demo; Đại review OCR và tổng hợp báo cáo. PR #15 đã merge tại 7ffb670 ngày 29/10; PR #13 đã merge tại 1d35c3f. Đây là mốc ứng dụng dùng cho báo cáo 1.1. [S17–S20]

Giao diện thống nhất UiTheme, màu xanh/nền sáng, Segoe UI và nhóm menu. Form hóa đơn có vùng cuộn, giữ tổng và nút hành động bên ngoài. Bản 03a6acd sửa prompt Tất cả danh mục sau Bỏ lọc; đặt kích thước tối thiểu cửa sổ lịch sử/thống kê, thêm cuộn và tăng vùng chi tiết danh mục. Không đổi cơ chế tính tiền hoặc lưu CSV.

Biên bản UI ghi Quyền chạy đúng 03a6acd với log source sạch; lưu hóa đơn ba món 95000 VND, lọc Học tập 30000 rồi Bỏ lọc trở lại 95000. Trung xác nhận thử lại lỗi trên laptop qua review COMMENTED; chưa có log SHA riêng cho lượt cuối. Ảnh laptop nằm trong hội thoại của người chạy. Không nâng phạm vi này thành nghiệm thu mọi DPI hoặc OCR/restart mới. [S17]

OCR sửa nhánh nối barcode/tên với dòng lượng–đơn giá–thành tiền để phục hồi DASANI; chỉ bỏ hậu tố nhiễu hẹp và vẫn cảnh báo. Quy tắc CP heo nhận cụm sản phẩm viết liền/tách, không dùng ID ảnh. Khi khôi phục tên tiếng Việt, chỉ giữ tên và giữ danh mục của bản đã chọn. Ngày/cửa hàng còn thiếu được lấy từ bản chính kèm nguồn; hai ngày bất đồng có cảnh báo.

Tesseract dừng lượt bổ sung khi đã nhận lỗi đầu vào/tiến trình. Bộ so tên tái sử dụng hai hàng khoảng cách chỉnh sửa, không thay ngưỡng 25%; không có benchmark để kết luận tăng tốc bao nhiêu. Tổng cân bằng chỉ hỗ trợ chọn bản nháp, không chứng minh nhận dạng đúng. Thông báo lỗi OCR bổ sung vẫn có trường hợp quá chung.
| Kiểm tra bản tích hợp | Minh chứng |
| --- | --- |
| Windows hồi quy và OCR thật | Run 40888891538; hai job 800/2500 ms success |
| Chọn kết quả và tiến trình | 29 kiểm tra chọn/fallback; 16 kiểm tra vòng đời tiến trình |
| Lưu dữ liệu demo sau sửa | 26 kiểm tra; 6 dòng, 90400 VND Food |
| UI và viewport | Run 40888904487; 18 kiểm tra viewport/prompt |
| Luồng UI của Trung | Run 40888904785 success |

Các kết quả trên lấy từ hồ sơ CI đã đọc, không phải lượt chạy mới trên máy Đại. Model contract/restart và phép đo độ đúng ảnh là các loại bằng chứng riêng. Cây Git của 1a0db46, b09edb8 và main 1d35c3f đều là a5d0eab44c8f9538975e73273c18600a0cb24928; đối chiếu này nối bằng chứng với bản tích hợp mà không đổi SHA thực chạy.

# 4.1 Kết quả OCR trên bản tích hợp



Kết quả đọc trực tiếp từ artifact 12904284052, run 40888891538, SHA 1a0db46 cùng cây nguồn main 1d35c3f. Đây là phép đo bản tích hợp có OCR bổ sung. [S18, S20]
| Chỉ tiêu bộ 12 ảnh | Baseline f05d16b | Tích hợp 1a0db46 |
| --- | --- | --- |
| Món đúng đủ trường | 7/19 | 8/19 |
| Tổng đúng | 11/12 | 11/12 |
| Ngày đúng | 11/12 | 11/12 |
| Cửa hàng đúng | 3/12 | 3/12 |
| Trường cần sửa | 30 | 30 |
| Dòng cần thêm / xóa | 1 / 1 | 0 / 1 |

Hai cột dùng OCR bổ sung. Bộ 12 ảnh đã dùng phát triển; chưa phải holdout. Tăng một món đúng đủ trường do sửa phân loại CP heo. DASANI đã có dòng đúng SL6 và 26400 VND nhưng tên còn sai, vì vậy không được tính thành món đúng đủ trường. Ảnh 00001878 vẫn sai tổng và dư một dòng.
| Ảnh demo 3+1 | Món đúng | Trường cần sửa |
| --- | --- | --- |
| 00002140 MINISTOP | 3/3 | Cửa hàng |
| 00002906 dự phòng | 1/1 | Cửa hàng |
| 00003116 Hako | 1/1 | Không |
| 00005659 Co.op | 0/1 | Tên DASANI |
| Cả 4 ảnh gồm dự phòng | 5/6 | 3 trường; thêm/xóa 0/0 |

Bộ demo có ngày và tổng đúng 4/4, cửa hàng đúng 2/4. Thời gian bốn ảnh lần lượt theo bảng là 28,166; 25,717; 37,623; 47,845 giây trên Windows CI, không phải tốc độ laptop nhóm. Số đo 5/6 không so trực tiếp với 8/19 vì khác tập ảnh.

Ba ảnh chính: sửa cửa hàng 00002140 và tên DASANI 00005659; sau xác nhận tăng 5 dòng/64400 VND Food. Chỉ khi lưu thêm dự phòng 00002906 mới sửa thêm cửa hàng MINISTOP, thành 6 dòng/90400 VND Food. Đây là mức tăng từ baseline, không phải độ đúng OCR.

# 4.2 Giao diện xác nhận hóa đơn



Ảnh chụp JavaFX từ run 40888904487, artifact 12903592957, SHA chạy b09edb8. Cây nguồn khớp main 1d35c3f. Đây là ảnh ứng dụng chạy trong CI với dữ liệu mẫu, không phải ảnh hóa đơn thật được OCR hay ảnh nghiệm thu laptop. [S19]

![Hình 1 Form ba món mẫu 95000 VND. Chế độ mẫu chỉ xem/sửa, không lưu vào sổ chi tiêu.](evidence/final-20261030/02-receipt.png)

Form tách cửa hàng/ngày/tổng khỏi bảng món, cho sửa lượng, thành tiền và danh mục. Dòng hướng dẫn nhấn mạnh thành tiền đã gồm số lượng; ứng dụng không nhân thêm lần nữa. Tổng và nút xác nhận nằm ngoài vùng cuộn để tiếp cận khi cửa sổ thấp.

Đối với luồng hóa đơn thật, OCR trả bản nháp; người dùng đối chiếu, sửa và xác nhận. Hình này minh họa bố cục và quy tắc hiển thị, không được dùng làm bằng chứng rằng ảnh thật đã nhận dạng đúng hoặc CSV đã được ghi.

# 4.3 Giao diện lịch sử và thống kê



Hai ảnh cùng artifact và SHA ở Hình 1. Phiên CI chụp trên sổ trống nên hiển thị 0 giao dịch; không dùng số 0 làm kết quả demo 3+1 hay kết quả nghiệm thu 95000 VND.

![Hình 2 Lịch sử với bộ lọc ngày, danh mục và ghi chú.](evidence/final-20261030/05-history.png)

![Hình 3 Thống kê và vùng chi tiết khi không có dữ liệu.](evidence/final-20261030/06-statistics.png)

Bộ kiểm tra UI xác nhận Bỏ lọc khôi phục prompt, cửa sổ không thu nhỏ dưới giới hạn và nút Đóng tiếp cận được. Ảnh thực tế trên laptop để trình chiếu/video do Trung chuẩn bị; cần đối chiếu cùng mốc ứng dụng trước chốt bộ nộp.

# 5 Tổng kết đóng góp và giới hạn



Nhóm đã đưa một ứng dụng quản lý chi tiêu nền thành luồng nhập hóa đơn có kiểm tra của người dùng. Điểm thiết kế quan trọng là tách nhận dạng không chắc chắn khỏi dữ liệu được xác nhận: OCR có thể trả thiếu hoặc sai, nhưng điểm vào lưu vẫn kiểm tra đủ thông tin và tổng tiền. Hợp đồng rõ giúp ba thành viên làm song song rồi tích hợp qua adapter.

Tuần 1 tạo nền kỹ thuật; tuần 2 nghiệm thu luồng đầu cuối trên hai máy trong phạm vi demo. Tuần 3 đã tích hợp UI và OCR, có hồi quy Windows, phép đo ảnh thật và ảnh giao diện trên cùng cây nguồn. Bước còn lại của nhóm là demo bản tích hợp trên laptop, đồng bộ slide/video/báo cáo và Quyền duyệt bộ nộp.
| Thành viên | Đóng góp chính |
| --- | --- |
| Minh Quyền | Model, CSV, validation, ghi an toàn, tích hợp, máy 1, UI tuần 3 và chốt |
| Trọng Trung | JavaFX hóa đơn, lịch sử/thống kê, luồng lỗi/lưu, máy 2, slide/demo |
| Văn Đại | OCR/parser/từ khóa, ảnh/đáp án và đánh giá, review OCR, tổng hợp báo cáo |

Các giới hạn thực tế gồm độ đúng tên/món thấp trên ảnh khó; bố cục VAT, phí và giảm giá chưa được tự phân bổ; chưa có tập ảnh độc lập để chứng minh khả năng tổng quát; việc nhập lại cùng ảnh với ID mới chưa được phát hiện; CSV chưa có khóa đa tiến trình hoặc cơ chế phục hồi mất điện được bảo đảm.

Hướng phát triển phù hợp là chốt một tập ảnh mới trước khi chỉnh thuật toán, rà nhãn độc lập và đo theo từng trường; cải thiện chẩn đoán lỗi OCR; nghiên cứu quy tắc phân bổ phí/giảm giá có kiểm chứng; hoàn thiện trải nghiệm cảnh báo và tính nhất quán bộ lọc. Chỉ đưa chức năng mới vào bản nộp khi có thời gian review và kiểm thử ảnh hưởng.

Báo cáo 1.1 đã cập nhật trạng thái merge, số đo OCR bản tích hợp, ảnh giao diện và nguồn truy xuất. Việc tích hợp mã đã hoàn thành không tự chứng minh cả nhóm đã diễn tập hoặc bộ nộp đã được duyệt. Chưa có hồ sơ demo laptop sau tích hợp OCR mới trong các nguồn đã đối chiếu.

# Phụ lục A Hướng dẫn chạy và kịch bản demo



## A1 Chuẩn bị môi trường

Dùng Windows, JDK 21 có java/javac, JavaFX SDK 21 đúng kiến trúc, Tesseract có vie và eng. Cấu hình JAVA_HOME, JAVAFX_LIB và TESSERACT_CMD theo máy; không ghi cứng đường dẫn riêng vào source. Chạy từ gốc repo để spendings.csv và các tệp TXT có vị trí nhất quán. Sao lưu dữ liệu trước đổi phiên bản. [S1, S7]

## A2 Chuẩn bị OCR bổ sung

Dùng Python 3.11 64-bit. Chạy tools/setup-ocr-local.ps1 để tạo .venv-ocr và tải model trước buổi trình bày; không chép venv từ máy khác. Để TESSERACT_PSM trống cho chế độ tự động. Launcher run-team.cmd nhận môi trường đã chuẩn bị. Nếu chưa có bổ sung, kết quả Tesseract-only khác bảng demo có bổ sung. [S9, S10]

## A3 Demo ba ảnh chính và ảnh dự phòng

Dùng CSV thử riêng; ghi SHA, số dòng và tổng ban đầu. Chạy run-team.cmd, đọc Hako 00003116, MINISTOP 00002140, Co.op 00005659. Theo CI có OCR bổ sung: sửa cửa hàng 00002140 và tên DASANI; CP heo đã là Food, DASANI đã có SL6/thành tiền26400. Sau xác nhận ba ảnh: tăng 5 dòng/64400 VND Food. Kiểm tra lịch sử/thống kê cùng bộ lọc, đóng hẳn rồi mở lại, không nhập lại ảnh. 00002906 là dự phòng, không bắt buộc chạy. Nếu lưu thêm ảnh này sau ba ảnh chính: sửa thêm cửa hàng MINISTOP, tăng thêm 1 dòng/26000 VND; cả bốn tăng 6 dòng/90400 VND Food. Nếu dùng dự phòng thay một ảnh chính, tính lại tổng theo ảnh thực lưu. Đối chiếu ảnh gốc và ghi sai khác trên máy; không ép đầu ra khớp CI.

## A4 Xử lý sự cố

Không tìm thấy Tesseract: kiểm tra đường dẫn và ngôn ngữ. Script bị chặn: gọi powershell -NoProfile -ExecutionPolicy Bypass -File với script repo đã kiểm tra. OCR lỗi hoặc ảnh hỏng: giữ dữ liệu, nhập tay theo ảnh; không bịa giá trị để khớp tổng. Không thấy hóa đơn cũ: kiểm tra khoảng ngày. Lỗi lưu: giữ form để xử lý, không báo thành công khi CSV chưa ghi.

## A5 Chuẩn bị phương án dự phòng

Giữ sẵn model và bộ demo4.zip; không phụ thuộc tải ảnh/model lúc thuyết trình. Trung chuẩn bị video dự phòng theo cùng SHA. Đại giải thích null khác 0, thành tiền khác đơn giá, từ khóa chỉ gợi ý và tổng khớp chưa chứng minh OCR đúng.

Các lệnh tham khảo từ gốc repo: python tests/prepare-demo4.py build/demo4; powershell -NoProfile -ExecutionPolicy Bypass -File tests/run-demo4-windows.ps1; .\run-team.cmd. Chỉ chạy lại phép đo khi cần xác minh môi trường hoặc thay đổi ảnh hưởng; giữ environment.txt, timings.csv, accuracy.csv và COMPLETE.txt.

# Phụ lục B Danh mục minh chứng



Nguồn S1–S16 giữ mốc lịch sử của bản báo cáo đầu. Nguồn S17–S20 bổ sung nghiệm thu UI, phép đo và ảnh của bản tích hợp; các URL đầy đủ nằm trong EVIDENCE_INDEX.md.
| Mã | Nguồn và nội dung sử dụng |
| --- | --- |
| S1 | README.md và README_TEAM.md: môi trường, tệp dữ liệu, nguồn kế thừa |
| S2 | docs/README_UPSTREAM.md và LICENSE: nền Finance Tracker, MIT |
| S3 | docs/WEEK3_REPORT_SLIDES_ASSIGNMENT.md: phân công mới và tiêu chí bàn giao |
| S4 | docs/quyen/WEEK1_ACCEPTANCE_20261022.md: 283/293 checks và chốt tuần 1 |
| S5 | docs/WEEK1_DATA_CONTRACT.md: hợp đồng, schema và giới hạn ghi |
| S6 | src/: ReceiptDraft, ReceiptItemDraft, ReceiptUiPorts, ReceiptOcrBindings, ReceiptStorageAdapter, ReceiptService, ExpenseCsvStore, CsvCodec, AtomicFiles, ReceiptEditorState, TesseractReceiptExtractor, LocalReceiptOcr, ReceiptTextParser, KeywordClassifier |
| S7 | docs/trung/week2/USER_GUIDE.md: luồng dùng và xử lý lỗi |
| S8 | docs/quyen/week2/TWO_MACHINE_REVIEW_20261028.md: kết quả hai laptop |
| S9 | docs/dai/week2/OCR_LOCAL_20261027.md: bảng 12 ảnh tại f05d16b |
| S10 | docs/dai/week2/DEMO4_HANDOFF_20261027.md: đáp án 3+1, hash và giấy phép |
| S11 | PR #8: trạng thái merge bản tuần 2 |
| S12 | PR #15 và UI_POLISH_20261028.md tại 0788fcc: lịch sử triển khai UI; trạng thái mới xem S17 |
| S13 | PR #13 và PROGRESS_20261027.md: phép đo lịch sử d5e7f7c; phép đo tích hợp mới xem S18 |
| S14 | docs/DAI_WEEK1_CURRENT_STATUS.md: lỗi OCR tuần 1, giới hạn SROIE |
| S15 | docs/dai/week2/PR8_OCR_REVIEW_20261028.md tại c9746d4: review phần OCR |
| S16 | tests/fixtures/receiptvqa-12/manifest.json: định danh ảnh/đáp án |

# Phụ lục B Minh chứng bản tích hợp



Các tệp kết quả được trích nguyên byte từ artifact CI và lưu kèm trong evidence/final-20261030 để còn tra cứu khi artifact hết hạn. SHA256 của ZIP tải về khớp digest GitHub. Nhật ký nguồn ảnh ghi rõ môi trường CI và chế độ mẫu.
| Mã | Nguồn bổ sung |
| --- | --- |
| S17 | docs/quyen/week3/UI_ACCEPTANCE_20261029.md tại main 1d35c3f; phạm vi xác nhận UI hai laptop và giới hạn SHA máy Trung |
| S18 | Run 40888891538, artifact 12904284052; mã 1a0db46; dai-real-local và dai-twelve-final gồm CSV, trường lỗi, cảnh báo, thời gian và COMPLETE |
| S19 | Run 40888904487, artifact 12903592957; SHA b09edb8; ảnh ui-polish và PASS 18 viewport/prompt |
| S20 | Đối chiếu Git tree của 1a0db46, b09edb8 và main 1d35c3f; cả ba cùng tree a5d0eab44c8f9538975e73273c18600a0cb24928 |

Review OCR đối chiếu các lớp TesseractReceiptExtractor, LocalReceiptOcr, ReceiptTextParser và KeywordClassifier. Thay đổi đã tích hợp giữ mô hình bản nháp, yêu cầu xác nhận, không sửa tiền theo đáp án hoặc theo ID ảnh. Các lỗi thiếu dữ liệu, tên và cảnh báo vẫn được ghi trong hồ sơ; không dùng CI success thay bảng độ đúng.

Bản đo demo có environment.txt ghi source 1a0db46, Windows 10.0.26100, Temurin 21.0.12.1 và OCR bổ sung bật. Git status chỉ có tests/__pycache__/ chưa theo dõi; không ghi nhầm thành toàn bộ working tree sạch.

Bộ 12 ảnh: 19 món kỳ vọng, 20 dòng nhận được, 8 món khớp đủ trường; một dòng thừa. Bộ 4 ảnh: 6 món kỳ vọng và 6 dòng nhận được, 5 món đúng đủ trường. Scorer và ảnh phải giữ nguyên khi đối chiếu các lần đo.

# Phụ lục C Nguồn tham khảo và chốt phiên bản



Repository dự án: https://github.com/NeyuQ3306/expense-tracker-oop

Source kế thừa: https://github.com/Amarjeet06/finance-tracker — commit 6805e9e0cffc86e9d915d818d7af9268e48da7b0. Giữ LICENSE MIT của dự án.

Ảnh ReceiptVQA: Thanh-Phong Le và cộng sự, https://github.com/phong-lt/LiGT_VQA — CC BY-NC-SA 4.0 theo hồ sơ bộ ảnh. MIT của code không thay giấy phép ảnh; giữ ghi công khi chia sẻ dữ liệu demo.

Tesseract: https://github.com/tesseract-ocr/tesseract. PaddleOCR: https://github.com/PaddlePaddle/PaddleOCR. Phiên bản được ghi trong hồ sơ dự án: PaddleOCR 3.3.2, PaddlePaddle 3.2.2, PaddleX 3.3.13; không coi đây là khuyến nghị phiên bản mới nhất.

PR tích hợp tuần 2: https://github.com/NeyuQ3306/expense-tracker-oop/pull/8

PR cải thiện OCR: https://github.com/NeyuQ3306/expense-tracker-oop/pull/13

PR giao diện tuần 3: https://github.com/NeyuQ3306/expense-tracker-oop/pull/15

Nguồn lịch sử S1–S16 giữ SHA gốc theo EVIDENCE_INDEX.md. Nguồn S17–S20 gắn với main 1d35c3fb6c8e01fc773db794862cba99b5daacf8 và hai SHA thực chạy cùng cây nguồn. Báo cáo phân biệt source được đo với commit merge để truy xuất chính xác. Hồ sơ chốt app PR #17 đã merge; main tài liệu d2abaca không thay SHA app 1d35c3f. Xem docs/quyen/week3/APP_FREEZE_20261029.md và REVIEW_FOLLOWUP_20261031.md.
| Điều kiện chốt bộ nộp | Trạng thái ngày 31/10/2026 |
| --- | --- |
| Nội dung ba tuần và nguồn | Báo cáo 1.2; đồng bộ main d2abaca sau PR #17 |
| DOCX và PDF | Cùng nội dung, có ảnh và bảng OCR mới |
| UI và sửa lỗi hiển thị | PR #15 đã merge; phạm vi laptop theo S17 |
| Tích hợp OCR | PR #13 đã merge; main 1d35c3f |
| Số đo và ảnh giao diện | CI cùng cây nguồn; không thay demo laptop |
| Slide/video và diễn tập | Trung và cả nhóm tiếp tục đối chiếu |
| Review bộ nộp | Quyền duyệt sau đồng bộ; chưa tuyên bố đã chốt |

Ảnh trong báo cáo là ảnh JavaFX từ đúng cây nguồn tích hợp với dữ liệu mẫu. Khi có ảnh demo laptop bản cuối, có thể bổ sung cùng SHA và điều kiện chạy. Giữ nguyên kết quả tuần 1–2 theo mốc lịch sử; không đổi người kiểm thử hoặc gán kết quả CI cho hai laptop.