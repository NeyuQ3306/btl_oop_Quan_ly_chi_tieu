# Đo OCR và phần cần sửa tay

Mỗi ảnh cục bộ đi kèm file `<tên ảnh>.expected.properties`, đọc UTF-8. Người đọc ảnh điền đáp án trước khi chạy; không lấy kết quả OCR làm đáp án. Ví dụ giả lập cho `demo.png`:

```properties
merchant=SHOP DEMO
date=2026-10-23
totalVnd=65000
items=2
item.1.name=Cafe
item.1.quantity=2
item.1.amountVnd=50000
item.1.category=Food
item.2.name=But bi
item.2.quantity=3
item.2.amountVnd=15000
item.2.category=Education
```

`amountVnd` là thành tiền cả dòng, không phải đơn giá. Các món theo thứ tự in trên ảnh. Chỉ dùng ảnh có cửa hàng/ngày/tổng và đáp án rõ; trường mơ hồ phải được người kiểm tra giải quyết trước khi đưa vào bộ tính điểm. Đáp án thiếu hoặc không hợp lệ làm dừng cả bộ trước khi thay báo cáo.

Sau khi runner biên dịch:

```powershell
java -cp .\build\dai-windows\classes DaiOcrEvaluate .\private-photos .\build\dai-windows\accuracy.csv
```

CSV ghi số thứ tự ảnh theo tên sắp xếp, không ghi tên ảnh/nội dung riêng:

- `merchant_correct`, `date_correct`, `total_correct`: so sánh chính xác với đáp án, null là sai.
- `expected_items`, `actual_items`, `exact_items`: số món đáp án, số món OCR và số món đúng cả tên/số lượng/thành tiền/danh mục tại cùng vị trí.
- `field_corrections`: số trường đầu hóa đơn và trường của các dòng cùng vị trí phải sửa.
- `add_rows`, `delete_rows`: số dòng cần thêm/xóa do lệch số lượng món; tách khỏi số trường sửa.

Đây là phép so theo vị trí, không phải số click tối thiểu: mất một món giữa bảng có thể làm các dòng sau lệch và tăng số trường sửa. Các chỉ số là số sửa **cần thiết theo đáp án**, không phải log thao tác người dùng đã thực hiện. Ghi số thao tác thực tế ở biên bản UI của Trung nếu cần.

Độ đúng ngày/tổng/cửa hàng = số `true` / số ảnh. Độ đúng món = tổng `exact_items` / tổng `expected_items`, đồng thời báo `delete_rows` để không che món thừa. Không báo phần trăm khi bộ ảnh chưa được chạy đầy đủ.

Ảnh giả lập để kiểm tra đường truyền Tesseract:

```powershell
java -cp .\build\dai-windows\classes DaiOcrSyntheticDemo .\build\synthetic
java -cp .\build\dai-windows\classes DaiOcrEvaluate .\build\synthetic .\build\synthetic-accuracy.csv
```

Ảnh này được chương trình vẽ mới, không phải hóa đơn thật; không tính chung với bộ ảnh nghiệm thu. Mỗi báo cáo cần kèm SHA source, phiên bản Java/Tesseract, dữ liệu ngôn ngữ và PSM trong environment.txt. Không so trước/sau từ hai môi trường khác nhau rồi quy hết cải thiện cho parser.


## Bổ sung theo review Quyền — 25/10/2026

Đã có bộ **ReceiptVQA-12: 12 ảnh VND thật, 19 dòng món**, đáp án đọc trực tiếp và báo cáo chi tiết. Xem [bàn giao và kết quả](REVIEW_20261025.md) và [nguồn, giấy phép, lệnh chạy](../../../tests/fixtures/receiptvqa-12/README.md). Đáp án chờ nhóm review độc lập; chất lượng OCR chưa đạt và chưa nghiệm thu hai laptop. Công cụ `DaiOcrBatchReport` xuất từng trường sai/thiếu và số dòng cần thêm/xóa; không thay đổi thuật toán OCR.
