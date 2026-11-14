# Đại kiểm tra demo hóa đơn nhiều món

## Kết luận và phạm vi

MINISTOP 00002140 tự tạo đủ ba món bằng OCR bổ sung: số lượng 1/1/1, thành tiền 4000/13000/6000 VND, tổng 23000 VND. Không nạp mẫu, không truyền đáp án vào extractor. Đã chạy lặp ba lần, kiểm tra lưu và mở CSV bằng JVM mới; có ảnh giao diện trước/sau khi chỉ sửa tên cửa hàng.

Đây là kết quả môi trường hỗ trợ Linux, chưa phải nghiệm thu máy Trung. Bản sửa xây trên PR #20 tại `5584ecdcc0a62c8e82f0c9adf632e7eb35240ebf` để giữ sửa lỗi đường dẫn Unicode. PR #20 chưa merge tại thời điểm kiểm tra; không tự đổi mốc app được Quyền chốt. Khi nhóm dùng nhánh này phải ghi SHA mới thực chạy.

## Nguyên nhân đã tái hiện

- Tesseract thuần tạo 1/3 món MINISTOP, thiếu hai dòng; không thể sửa đúng bằng cách chỉ thay tên. Bật bộ bổ sung đã ghim model cho ra đủ 3/3 món. Chưa có log mới xác nhận laptop Trung đã bật đúng bộ bổ sung, nên chưa kết luận đây là nguyên nhân duy nhất trên máy Trung.
- Có Python/model trên đĩa chưa chứng minh engine chạy được. `TESSERACT_PSM` bị ép sẽ tắt chế độ tự động và OCR bổ sung theo thiết kế hiện có. Launcher demo mới kiểm tra thực sự nạp engine/hash model, dừng nếu thiếu hoặc PSM bị ép; không âm thầm dùng Tesseract thuần cho demo nhiều món.
- Hồi quy Co.op trên môi trường hỗ trợ phát hiện OCR đọc tiêu đề `Tên S.Lurong Don Giá Thành Tin`. Parser cũ không nhận ra bảng, hiểu sai phần đuôi tên hàng và loại phương án OCR bổ sung do không khớp tổng. Sửa nhận diện chuỗi bốn nhãn cột theo đúng thứ tự; giữ kiểm tra số lượng × đơn giá, không đoán số hoặc viết đáp án theo ảnh/sản phẩm.
- Sửa lỗi đường dẫn tiếng Việt do Trung thực hiện trong PR #20 vẫn được giữ. Đọc được file không đồng nghĩa nhận dạng đủ món.

## Kết quả trước và sau

| Ảnh | Tesseract thuần trước sửa | Bật bổ sung trước sửa parser | Bổ sung sau sửa parser |
| --- | --- | --- | --- |
| MINISTOP 00002140 | 1/3 dòng, sai món/tiền dòng | Đủ 3 dòng, mọi số đúng | Đủ 3 dòng, mọi số đúng; sửa cửa hàng |
| Dự phòng 00002906 | 1/1 dòng, số đúng | 1/1 dòng, số đúng | 1/1 dòng, số đúng; sửa cửa hàng |
| Hako 00003116 | 1/1 dòng, số đúng | 1/1 dòng, số đúng | 1/1 dòng, số đúng |
| Co.op 00005659 | 0/1 dòng | 0/1 dòng được chọn | 1/1 dòng, SL6/thành tiền26400; sửa nhẹ tên và danh mục |

Sau sửa cả bốn ảnh không thêm/xóa dòng; ngày và tổng đúng 4/4. Món khớp đầy đủ vẫn 5/6 vì tên/danh mục Co.op cần sửa. Không gán phép đo này thành số liệu Windows cũ hoặc độ đúng trên ảnh mới. Không loại ảnh khó khỏi bảng.

Nguồn [CSV và fields trước/sau](evidence/multiline-20261103/), [OCR thô MINISTOP](evidence/multiline-20261103/ministop-paddle.txt), [OCR thô Co.op](evidence/multiline-20261103/coop-paddle.txt). Ảnh là ReceiptVQA công khai, giữ nguồn và CC BY-NC-SA 4.0 theo manifest của repo. Hash cả bốn ảnh trong hồ sơ khớp manifest.

## Minh chứng giao diện thực chạy

Harness gọi `ReceiptOcrBindings.forStorage` và `readImage` của ứng dụng, không dùng mock/nạp mẫu. Chỉ sửa trường cửa hàng sau OCR; tên món, số lượng, thành tiền, tổng và số dòng giữ nguyên. Thử trên bản sao riêng không có CSV cũ.

![OCR trước sửa](evidence/multiline-20261103/ui/01-before.png)

![Sau khi chỉ sửa tên cửa hàng](evidence/multiline-20261103/ui/02-after-merchant-only.png)

![Lịch sử ba món](evidence/multiline-20261103/ui/04-history.png)

![Thống kê 23000 VND Food](evidence/multiline-20261103/ui/05-statistics.png)

Các ảnh trên là JavaFX thực chạy headless trên Linux, không phải ảnh laptop Trung. [Ba lượt OCR và lưu/mở lại](evidence/multiline-20261103/repeat-storage.md), [log kiểm tra](evidence/multiline-20261103/verification.txt). Lượt UI lưu ba dòng/23000; tiến trình Java mới đọc lại đúng số dòng và các phép chiếu dùng cho lịch sử/thống kê.

## Cách Trung kiểm tra đúng máy trình chiếu

Dùng bản sao/worktree riêng của nhánh sửa, không ghi đè CSV đang dùng. Cài Python 3.11 x64, JDK21, JavaFX21 theo repo. Trong thư mục mới, chạy setup model trước buổi demo; không chép venv từ thư mục khác.

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\tools\setup-ocr-local.ps1 -Python "<python-3.11.exe>"
.\run-multiline-demo.cmd -CheckOnly -JavaFxLib "<JavaFX21>\lib"
```

Nếu launcher báo PSM bị ép, ghi lại cấu hình cũ rồi bỏ biến cho phiên PowerShell hiện tại bằng `Remove-Item Env:TESSERACT_PSM -ErrorAction SilentlyContinue`. Chạy lại CheckOnly; phải thấy `RECEIPT_OCR_READY_V1` cùng phiên bản Python/Paddle. Lệnh này kiểm tra nạp engine, chưa chứng minh độ đúng ảnh.

```powershell
python tests/prepare-demo4.py build/demo4
powershell -NoProfile -ExecutionPolicy Bypass -File .\tests\run-demo4-windows.ps1 -RequireMultiline
.\run-multiline-demo.cmd -JavaFxLib "<JavaFX21>\lib"
```

Đặt JAVA_HOME/JAVAFX_LIB cho lệnh đo như hướng dẫn repo. Cổng kiểm tra số liệu yêu cầu toàn bộ bốn ảnh đúng số lượng/thành tiền/tổng/ngày, không thiếu/dư dòng, và có ít nhất một ảnh 3 món; tên/danh mục vẫn phải đối chiếu bằng mắt. COMPLETE của phép đo một mình không đồng nghĩa đạt.

Trên app: chọn ảnh MINISTOP thật từ thư mục tiếng Việt, chụp trước sửa; kiểm tra 3 món và 23000đ; chỉ sửa nhẹ tên/cửa hàng/danh mục nếu cần; chụp sau sửa. Lưu một lần, kiểm tra lịch sử/thống kê, đóng hẳn/mở lại và chụp kết quả. Ghi SHA (`git rev-parse HEAD`), cấu hình, log preflight, ảnh gốc/hash và sai khác. Giữ toàn bộ bốn ảnh trong lượt hồi quy. Với demo 3 ảnh chính, mức tăng sau sửa/lưu vẫn 5 dòng/64400đ Food; chỉ lưu thêm dự phòng mới là 6 dòng/90400đ.

## Trạng thái và dự kiến

Đại đã hoàn tất sửa parser, preflight bắt buộc, cổng kiểm tra số liệu và minh chứng hỗ trợ. Các kiểm thử parser/hồi quy hiện có và 14 ca tiêu đề nhiễu đều qua; 7 ca kiểm tra cổng số liệu qua; MINISTOP lặp 3/3 lượt và kiểm tra UI/lưu/mở lại qua. Windows CI và lượt chạy đúng laptop Trung phải được xem riêng, không suy ra từ Linux.

Sau khi môi trường/model trên máy Trung sẵn sàng, dự trù 20–30 phút cho một lượt đo bốn ảnh, demo MINISTOP và lưu ảnh/mở lại; đây là ước lượng thao tác, không phải cam kết đã đạt. Nếu sai số trên máy Trung khác hồ sơ, giữ log/ảnh trước sửa để tiếp tục điều tra. Quyền chỉ chốt bộ nộp sau minh chứng laptop và review nhánh sửa.
