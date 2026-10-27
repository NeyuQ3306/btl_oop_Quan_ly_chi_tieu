# Trung — hồ sơ laptop 2, ngày 27/10/2026

> Cập nhật cuối phiên: xem [kết quả thủ công và ZIP đã đối chiếu](MANUAL_RESULTS_20261027.md). Các mục chờ bên dưới mô tả thời điểm trước bổ sung; trạng thái hiện tại và giới hạn được ghi trong báo cáo mới.

**Kết luận: kiểm thử tự động PASS; luồng ảnh thật → sửa → CSV → lịch sử/thống kê có minh chứng. Chưa xác nhận hoàn tất toàn bộ checklist thủ công hoặc nghiệm thu hai máy.** Hồ sơ này bổ sung kết quả máy Trung vào bản chung, không thay kết luận của Quyền/người review.

Đã bổ sung [checklist hoàn tất ca thủ công và hồ sơ](MANUAL_CLOSURE_20261027.md): ca SL 0.5/hai danh mục, lệch tổng, sửa/thêm/xóa món, hủy/lỗi, mở lại và metadata. Các ca mới vẫn chờ người chạy thực hiện. Bản vá bước ghi phiên bản Java của runner được thêm sau bộ minh chứng gốc; chưa có kết quả Windows cho bản vá. Giữ nguyên 37 file gốc và manifest, không thay thế kết quả đo qua workaround bằng kết quả chưa chạy.

## Nguồn và môi trường

- SHA chạy trên laptop: `b3d8af893866698f485e814d4475c8c4f0df6b7b`.
- Worktree: `C:\Users\Admin\expense-tracker-trung-final27`; máy Windows `CAA`, phiên bản trong log `10.0.26300.9711`.
- JDK/compiler Temurin 21.0.12; JavaFX 21.0.12. Python 3.11.9 64-bit theo ảnh thiết lập. OCR local cài thành công; log đo ghi `supplemental=True`, Python trong `.venv-ocr`. TESSERACT_PSM đã được hướng dẫn bỏ để dùng tự động; ZIP chưa có bản ghi riêng phiên bản Tesseract/ngôn ngữ hoặc toàn bộ biến môi trường.
- Log runner đầu tiên ghi working tree sạch. Khi đo và đóng gói, `source.txt` ghi duy nhất `?? tests/__pycache__/`: không gọi trạng thái cuối là sạch tuyệt đối; không thấy sửa tracked source trong status này.
- Nguồn ZIP: `Trung-final-20261027-200204.zip`, SHA-256 `c897879e0fd48103d7ad276aa5130f3137b91284fc4dfe55a8e4914e59fdf0e9`. Giữ nguyên byte 37 file đã gửi trong [raw](evidence/machine2-final-20261027/raw); chỉ đổi dấu phân cách đường dẫn Windows sang thư mục Git. [Manifest](evidence/machine2-final-20261027/SHA256SUMS.txt) dùng kiểm tra byte các file đính kèm.

## Kiểm thử tự động

Chạy `tests/run-quyen-week2.cmd`; ảnh terminal ghi `RUNNER_EXIT_CODE=0`. Cả bốn thư mục log ghi đúng SHA trên.

| Thư mục trong raw/build | Kết quả |
| --- | --- |
| trung-windows-15467-19459 | 156 kiểm tra; JVM mới đọc 10 dòng, 307530.50 VND |
| quyen-contract-5438-883 | 137 kiểm tra có số đếm; thêm model contract |
| trung-week2-1367-23446 | 60 kiểm tra UI; hủy giữ toàn bộ draft, bỏ kết quả muộn, không ghi CSV |
| quyen-week2-16581-9821 | 168 kiểm tra; gồm 16 lifecycle tiến trình thật, 26 lưu trạng thái demo đã sửa, native OCR trên ảnh tổng hợp; JVM mới đọc 2 dòng/70000 VND |

Tổng **521 kiểm tra có số đếm**, thêm model contract và các kiểm tra JVM restart. Các ca tổng hợp, injected engine và trạng thái đã sửa không phải bằng chứng OCR tự đọc đúng ảnh thật. Log compile chỉ có cảnh báo deprecated API, không có lỗi biên dịch.

## Đo OCR trước sửa: 4 ảnh thật

Kết quả ở [raw/build/demo4-measure-20261027-194500-6c1189/results](evidence/machine2-final-20261027/raw/build/demo4-measure-20261027-194500-6c1189/results). Có `COMPLETE.txt`; hash cả bốn ảnh khớp manifest repo ở SHA nghiệm thu. Đây là bộ demo có chủ đích đã dùng trong phát triển, không phải tập kiểm định độc lập.

| Ảnh | Thời gian | Cửa hàng / ngày / tổng đúng | Món khớp đủ trường | Việc phải sửa |
| --- | --- | --- | --- | --- |
| 00003116 — Hako | 33.883 giây | Có / Có / Có | 1/1 | Không; còn cảnh báo nguồn OCR cần đối chiếu |
| 00002140 — MINISTOP | 19.124 giây | Không / Có / Có | 2/3 | Tên cửa hàng, danh mục món cuối Other → Food |
| 00005659 — Co.op | 41.107 giây | Có / Có / Có | 0/1 | Thêm dòng DASANI, SL 6, thành tiền 26400, Food; đối chiếu cảnh báo VAT |
| 00002906 — dự phòng | 25.927 giây | Không / Có / Có | 1/1 | Tên cửa hàng; mới đo, chưa lưu thủ công |

Tổng: ngày và tổng tiền 4/4, cửa hàng 2/4, món khớp đủ trường 4/6; đầu ra có 5 dòng so với 6 dòng đáp án. Không gọi đây là OCR chính xác hoàn toàn. Chi tiết sai/thiếu và cảnh báo giữ trong `fields.tsv`, `accuracy.csv`, `warnings.tsv`.

### Ngoại lệ công cụ PowerShell 5.1

Runner nguyên bản dừng trước OCR tại `java -version 2>&1 | Add-Content` do stderr bị xem là NativeCommandError khi ErrorActionPreference=Stop. Bản sao [run-demo4-windows-ps5.ps1](evidence/machine2-final-20261027/raw/run-demo4-windows-ps5.ps1) thử bọc bằng cmd nhưng vẫn sai quoting ở bước ghi phiên bản (`C:\Program` không nhận dạng). Tuy vậy bước Java đo OCR phía sau đã chạy đủ 4 ảnh, có COMPLETE và exit 0 trong ảnh terminal. Phiên bản Java được ghi bổ sung bằng Start-Process; `environment.txt` và `java-version-final27.txt` trong ZIP đã có nội dung đúng.

Đây là kết quả qua bản sao runner có workaround, **không phải lần chạy nguyên bản không lỗi**. Sau khi nộp bộ minh chứng, PR này bổ sung bản vá runner production dùng Start-Process chuyển hướng hai stream và kiểm tra ExitCode. Chưa có kết quả chạy bản vá trên PS5.1; checklist kèm smoke check thu phiên bản riêng, không cần lặp lại 521 kiểm tra chỉ để chứng minh thao tác ghi log phiên bản.

## Thao tác thật và đối chiếu CSV

Ban đầu lịch sử trống (ảnh baseline); ZIP không có CSV snapshot riêng ở mốc trước lưu. Hako lưu 1 dòng/15000 và form khóa lưu sau thành công. MINISTOP được lưu lần đầu trước sửa đầy đủ, sau đó người thử lưu lại lần đã sửa; người thử xác nhận đã lưu hai lần. Co.op thiếu món ở đầu ra OCR và được bổ sung thủ công trước lưu.

CSV cuối có **8 dòng/87400 VND**, **Food 81400 / Other 6000**, trùng lịch sử và thống kê trên ảnh. Dòng Co.op lưu SL **6**, thành tiền **26400**, không nhân lại với SL. Không có dòng tổng bill riêng.

| ReceiptId | Dữ liệu lưu | Số dòng / tổng |
| --- | --- | --- |
| c5477763-43e3-42d2-aac0-2f7a4922c971 | Hako, Food | 1 / 15000 |
| c2988537-a885-4fe6-8eeb-4dea10e0ef21 | MINISTOP lần đầu, tên OCR chưa sửa; Food 17000 + Other 6000 | 3 / 23000 |
| 1bf585fa-5dfb-4030-b26b-5e8f11332c34 | MINISTOP lần đã sửa tên và danh mục; Food | 3 / 23000 |
| 9635c584-77c5-427f-9bc8-40d7cb14dc89 | Co.op, DASANI, SL 6; Food | 1 / 26400 |

Hai lần MINISTOP có **hai ReceiptId khác nhau**. Minh chứng này không chứng minh lỗi chống retry cùng ID; tính năng hiện tại không hứa chống nhập lại cùng ảnh với ID mới. Giữ nguyên dữ liệu để truy vết, không xóa để làm đẹp kết quả.

Ba ảnh chính sau sửa, mỗi ảnh đúng một hóa đơn, có mốc kỳ vọng **5 dòng/64400 Food**. Phiên thực tế thêm bản MINISTOP đầu tiên **3 dòng/23000** nên thành 8 dòng/87400; không ghi đạt mốc 5 dòng/64400 trong phiên này.

Ảnh history/stats sau bước hướng dẫn đóng hẳn và mở lại vẫn là 8 dòng/87400, Food 81400 / Other 6000. Bộ ảnh không có PID mới hoặc terminal khởi chạy lần hai; ghi là bằng chứng giao diện sau bước mở lại, không thay thế bằng chứng tiến trình mới độc lập. Runner có kiểm tra JVM restart riêng như trên.

## Phần còn thiếu để chốt checklist máy 2

| Hạng mục | Bằng chứng hiện có / việc còn lại |
| --- | --- |
| Chọn 3 ảnh chính, trước sửa, thêm món, lưu, history/stats | Có ảnh + CSV cuối; thiếu ảnh form MINISTOP/Co.op sau sửa trước lưu; CSV xác nhận trường đã lưu |
| Khóa lưu cùng yêu cầu | Có ảnh Hako lưu thành công/khóa form và bộ tự động; chưa có cặp số liệu riêng từ thao tác retry tay |
| Hủy đang OCR, ảnh hỏng, hủy FileChooser; sửa tiếp sau lỗi | Có kiểm thử tự động; chưa có bộ ảnh thủ công ngày 27/10 trên SHA này. Hồ sơ thủ công cũ giữ nguyên mốc SHA cũ |
| Tổng lệch rồi sửa khớp; sửa/xóa món | Có kiểm thử tự động; chưa có ảnh thủ công ngày 27/10 đủ bước |
| Ca mẫu SL 0.5, hai danh mục, tổng 70000 | Tự động có; chưa có thao tác tay trên bản này; không dùng hai danh mục của lần lưu MINISTOP nhầm để thay ca mẫu |
| Restart thực tế | Có ảnh sau bước mở lại; còn xác nhận rõ đã đóng toàn bộ app/tiến trình mới nếu reviewer yêu cầu |
| Display/DPI; Tesseract/version/lang/config | Chưa có snapshot mới đầy đủ trong ZIP này; không tự gán ảnh Display cũ thành kết quả bản mới |
| Review độc lập, laptop Quyền cùng SHA | Chờ người phụ trách đối chiếu; không lấy CI làm laptop 1 |

Chưa có căn cứ yêu cầu chạy lại toàn bộ suite tự động đã PASS. Chỉ bổ sung thao tác/metadata còn thiếu và review. Phần Word/slide cuối theo lịch chốt của nhóm sau nghiệm thu chức năng/giao diện.

## Chỉ mục ảnh gốc

Ảnh ở [screenshots](evidence/machine2-final-20261027/screenshots), giữ nguyên nội dung PNG. Tên bắt đầu bằng UTC của tệp đính kèm; Windows hiện giờ địa phương UTC+7.

| Tệp | Nội dung |
| --- | --- |
| 122901-source-environment.png | SHA/worktree, Python và JavaFX |
| 124001-ocr-setup.png | OCR local sẵn sàng |
| 124339-suite-exit-and-runner-error.png | Runner tự động exit 0; lỗi runner đo nguyên bản |
| 124714-measure-complete.png | Kết quả 4 ảnh/exit 0 và lỗi quoting ghi phiên bản |
| 124845-history-baseline.png | 0 dòng trước nhập |
| 125024-hako-before-save.png | OCR Hako trước lưu |
| 125120-hako-saved-locked.png | Lưu thành công và khóa form |
| 125126-hako-history.png | 1 dòng/15000 |
| 125308-ministop-before-edit.png | Tên cửa hàng và danh mục cần sửa |
| 125450-ministop-saved-twice.png | 7 dòng/61000 sau hai lần MINISTOP |
| 125749-coop-missing-item.png | Co.op thiếu món trước bổ sung |
| 125848-final-history.png | 8 dòng/87400 |
| 125935-final-stats.png | Food 81400 / Other 6000 |
| 130036-history-after-reopen-step.png | Lịch sử sau bước mở lại |
| 130042-stats-after-reopen-step.png | Thống kê sau bước mở lại |

Người chạy: Phan Trọng Trung. Đối chiếu hồ sơ: kiểm tra log/CSV/hash và ảnh người chạy gửi; chưa có chữ ký nghiệm thu độc lập của nhóm trưởng. Không tự merge PR #8/main từ báo cáo này.
