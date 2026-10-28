# Nghiệm thu tuần 2 trên hai máy

## Kết quả mới nhất — 28/10/2026

Đã nhận/đối chiếu hai hồ sơ laptop. Xem [biên bản mới nhất](TWO_MACHINE_REVIEW_20261028.md), gồm ngoại lệ HEAD khác nhau nhưng code app/test tương đương và runner PS5.1 được Quyền xác minh. Các mục “chờ laptop” bên dưới là lịch sử; chưa được dùng để thay kết quả mới. PR #8 vẫn Draft/chờ review chốt, chưa merge main. Không ghép PR #13 vào code đang nghiệm thu.


## Bản chung hiện hành — 27/10/2026

SHA nghiệm thu: **b3d8af893866698f485e814d4475c8c4f0df6b7b**. Đã tích hợp PR #10 và lịch sử PR #11; giữ kiểm thử bảo toàn toàn bộ draft của Trung cùng các tình huống lỗi của Đại. CI tích hợp [40481980486](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40481980486) và UI [40481988230](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40481988230) PASS cả 800/2500 ms. Đọc log hai job tích hợp: 521 kiểm tra có số đếm mỗi job, thêm model contract/JVM restart; 60 kiểm tra UI tuần 2.

Quyền máy 1, Trung máy 2; Đại hỗ trợ ảnh/đáp án/môi trường và đo thời gian. Phạm vi thủ công 3 ảnh chính 00003116, 00002140, 00005659; dự phòng 00002906. Giữ báo cáo 12 ảnh lịch sử, chỉ đo lại khi đổi nhận dạng hoặc chốt bản cuối. Bộ demo có chủ đích, không chứng minh độ chính xác tổng quát. Hai máy cài Python 3.11 64-bit và OCR local trước khi đo. Sau sửa: 3 ảnh tăng 5 dòng/64400 VND Food; cả dự phòng 6 dòng/90400 VND. Giữ ca mẫu hai danh mục/SL 0.5 riêng.

Checkout SHA trên rồi chạy tests/run-quyen-week2.cmd và tests/run-demo4-windows.ps1 sau chuẩn bị ảnh/model theo DEMO4_HANDOFF_20261027.md. Lưu đủ log, ảnh trước/sau sửa, CSV trước/sau, timings và minh chứng tiến trình mới. Chưa có kết quả hai laptop trên SHA này. CI tích hợp lần này không đo lại ảnh thật; kết quả demo4 trên ffcb76c là bằng chứng trước tích hợp, không gán cho SHA mới.

Các mục ngày 24–26/10 bên dưới là lịch sử, không dùng SHA/phân công/phạm vi cũ thay mục này. PR #8 giữ Draft, chưa merge main. Word/slide cuối sau nghiệm thu chức năng/giao diện.


Quyết định thống nhất ngày 24/10/2026. Tài liệu này quy định phân công và cách ghi minh chứng cho đợt nghiệm thu chung.

## Cập nhật điều phối — 26/10/2026

**CI tích hợp đã PASS:** [runner chung 40283994617](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40283994617) và [runner Trung 40283998943](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40283998943), mỗi workflow đủ hai mức 800/2500ms, trên đúng e38c8f2f6e2fef785ddc9b11c34f38404448b2f0. Chốt SHA này cho đợt chạy lại hai laptop; commit hồ sơ sau đó không đổi source/tests. Chưa có nghiệm thu laptop trên SHA mới.


- PR #9 tại dc0bab593c629b3ad2a8c899872d8533afac1bdf đã được review và merge vào nhánh tích hợp tại **e38c8f2f6e2fef785ddc9b11c34f38404448b2f0**. Đây là SHA ứng viên mới để hai máy chạy lại sau khi CI tích hợp PASS; chưa phải nghiệm thu hai laptop hoàn tất.
- Hồ sơ máy 1 đã kiểm tra từ ZIP machine1-acceptance-20261026-135552.zip: 18 ảnh, 4 thư mục runner, 387 kiểm tra PASS trên 34f0088. Giữ bản đầy đủ cục bộ, chưa công bố transcript/CSV chi tiết. Xem [tổng hợp review](REVIEW_AND_HANDOFF_20261026.md).
- Máy 2 đã bổ sung 8 ảnh của phiên 25/10 tại a014024; còn Scale/độ phân giải, xác nhận restart và batch Windows.
- Các phần dưới ghi ngày 24–25/10 là lịch sử. Code đã đổi: không dùng kết quả 34f0088 để đánh dấu PASS cho bản mới.
- Trên cả hai máy: chạy runner mới; thử OCR Hako trước sửa; hủy khi OCR nhiều lượt và đọc lại; tổng lệch → sửa khớp → kiểm tra cả cảnh báo lẫn status/hộp xác nhận; thêm/xóa/sửa món; lưu, khóa lưu lặp, lịch sử/thống kê và đóng hẳn/mở lại; ca SL=0.5; ảnh hỏng và hủy chọn tệp. Đo đủ 12 ảnh, lưu cấu hình TESSERACT_PSM (để trống dùng tự động), Tesseract/ngôn ngữ/hash và COMPLETE.txt.
- Chụp cấu hình Display và ảnh sau restart trên từng laptop. Không yêu cầu nhập lại ca đã lưu vào CSV cũ: dùng dữ liệu thử riêng và ghi mốc ban đầu, không xóa/ghi đè dữ liệu cá nhân.
- PR #8 giữ Draft; chưa merge main. Word/slide cuối sau khi app hoàn thiện.

## Phân công

| Người | Trách nhiệm |
| --- | --- |
| Minh Quyền — máy 1 | Điều phối bản tích hợp và SHA chung; chạy toàn bộ kiểm thử tự động và luồng thủ công; chú trọng CSV, tổng tiền, lưu lặp và mở lại. Tổng hợp kết quả hai máy. |
| Trọng Trung — máy 2 | Chạy cùng bộ kiểm thử và toàn bộ luồng thủ công trên laptop của Trung; chú trọng chọn ảnh, sửa/thêm/xóa món, lịch sử, thống kê, tiếng Việt và bố cục theo DPI máy. |
| Văn Đại | Cung cấp ảnh thử được phép chia sẻ và đáp án đã đối chiếu; ghi cấu hình OCR, kết quả trước sửa tay, lỗi và mức sửa tay; hỗ trợ xử lý lỗi OCR trên hai máy. |

Cả hai máy đều phải thử đầu-cuối; phần chú trọng không thay thế các bước còn lại. Hai job CI không được tính là hai laptop của nhóm.

## Bản chung trước khi chạy

- Quyền tích hợp các thay đổi đã review của PR #6 và #7 vào PR #8, kiểm tra CI bản tích hợp rồi công bố **SHA đầy đủ** dùng chung.
- Ngày 25/10 đã tích hợp nguyên lịch sử Trung c99b485b1b32dd6b7a7c31337d82b34528f663a9 và Đại 0f6e63df2eb014e70636174dd9cd4420bb16a592; giữ Việt hóa và sửa bố cục báo cáo. Runner chung chạy thêm DaiOcrBatchReportTest.
- **SHA chung cũ (lịch sử ngày 25/10): 34f0088261446b8eb64501ace62e4bf2741f9584.** Đây là commit code được CI kiểm tra. Commit hồ sơ sau nó không đổi code; hai máy vẫn checkout đúng SHA này. Xem [biên bản tích hợp/CI](INTEGRATION_20261025.md).
- Dùng bản sao repo dành cho kiểm thử, dữ liệu mẫu riêng trên từng máy. Sao lưu dữ liệu đang dùng; không xóa hoặc ghi đè CSV cá nhân để chuẩn bị ca thử.
- Nếu code thay đổi sau nghiệm thu, ghi SHA mới và xác định các ca cần chạy lại; không gắn kết quả cũ cho code mới.

## Môi trường và kiểm thử tự động

Dùng JDK 21, JavaFX SDK 21 đúng kiến trúc Windows và Tesseract có eng/vie. Đặt JAVA_HOME, JAVAFX_LIB, TESSERACT_CMD theo máy, không ghi cứng đường dẫn vào source. Ghi phiên bản JavaFX từ SDK đã cài.

Trong clone dành cho kiểm thử, cất công việc local trước khi chuyển commit. Không dùng reset --hard hoặc xóa CSV. Chạy:

```powershell
git fetch origin
if ($LASTEXITCODE -ne 0) { throw 'git fetch failed' }
if (git status --porcelain) { throw 'Repo có thay đổi local; hãy cất công việc trước' }
git switch --detach e38c8f2f6e2fef785ddc9b11c34f38404448b2f0
if ($LASTEXITCODE -ne 0) { throw 'Không chuyển được SHA chung' }
```

Sau đó kiểm tra môi trường và chạy runner ở gốc repo:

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

## Bộ ảnh thật dùng chung

Đã tích hợp [ReceiptVQA-12](../../../tests/fixtures/receiptvqa-12/README.md): 12 ảnh VND, 19 dòng món; có manifest/hash và đáp án. Chuẩn bị ảnh theo README của bộ dữ liệu bằng Python 3. Đáp án vẫn chờ người thứ hai đối chiếu; không coi review công cụ là duyệt nhãn.

Sau runner chung (dùng JAVA_HOME, không phụ thuộc java trong PATH), có thể đo lại trên từng máy:

~~~powershell
python .\tests\prepare-receiptvqa.py .\build\receiptvqa-12
if ($LASTEXITCODE -ne 0) { throw 'Chuẩn bị ảnh thất bại; không tiếp tục' }
# Thư mục đầu vào/đầu ra phải mới; nếu đã tồn tại, chọn tên khác, không xóa minh chứng cũ.
$quyenClasses = Get-ChildItem .\build -Directory -Filter 'quyen-week2-*' | Sort-Object LastWriteTime -Descending | Select-Object -First 1
if (-not $quyenClasses -or -not (Test-Path (Join-Path $quyenClasses.FullName 'classes\DaiOcrBatchReport.class'))) { throw 'Cần runner chung PASS trước' }
$ocrReport = Join-Path '.\build' ('receiptvqa-eval-' + (Get-Date -Format 'yyyyMMdd-HHmmss'))
& "$env:JAVA_HOME\bin\java.exe" -cp (Join-Path $quyenClasses.FullName 'classes') DaiOcrBatchReport .\build\receiptvqa-12 $ocrReport
if ($LASTEXITCODE -ne 0) { throw 'Đánh giá ảnh thất bại; giữ log để xử lý' }
~~~

Chỉ dùng kết quả có COMPLETE.txt. Bộ ảnh phải khớp manifest/hash trên cả hai máy; lưu cấu hình OCR và đầu ra trước sửa. Có thể chọn 00003116 cho luồng form, 00005659 cho SL=6/thành tiền 26400, 00004895 cho tên món nhiều dòng. Đánh giá trước sửa và nghiệm thu lưu sau sửa ghi riêng.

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
| Quyền — máy 1 | Đã kiểm tra ZIP trên 34f0088; chờ chạy lại các ca ảnh hưởng trên e38c8f2 |
| Trung — máy 2 | Đã có log/8 ảnh trên 34f0088; còn DPI/restart/batch và các ca ảnh hưởng trên e38c8f2 |

Log laptop Quyền ở 1c8a422, CI ở d475609 và ảnh Trung đã bàn giao là minh chứng các lần trước; không tự chuyển thành PASS cho đợt chung mới. Chỉ kết luận đạt khi đủ hai biên bản cùng SHA, kiểm thử tự động và thao tác thủ công có bằng chứng, lỗi ảnh hưởng dữ liệu đã xử lý và có review.

## Word, slide và ảnh giao diện

Theo quyết định của Quyền: **chỉ hoàn thiện Word và slide bản cuối sau khi app hoàn thiện chức năng và giao diện**, rồi chụp lại ảnh từ bản cuối để đồng bộ nội dung, demo và source.

Hiện chỉ giữ bản nháp, ghi chú kỹ thuật, kết quả kiểm thử và nội dung bàn giao làm nguồn. Không yêu cầu thành viên làm lại Word/slide mỗi lần sửa UI; ảnh nghiệm thu vẫn cần lưu ngay để truy vết.

Tách hai mốc: nghiệm thu kỹ thuật app (code, CI, hai máy, ảnh thật và review) và hoàn thiện hồ sơ nộp (Word, slide, ảnh/demo khớp bản cuối). Chưa có Word/slide cuối không ngăn chạy kiểm thử kỹ thuật; chỉ gọi bộ nộp hoàn chỉnh sau khi hoàn tất hồ sơ. PR #8 tiếp tục Draft cho đến khi đủ điều kiện kỹ thuật và được chốt; phân công này không phải xác nhận hoàn thành tuần 2.
