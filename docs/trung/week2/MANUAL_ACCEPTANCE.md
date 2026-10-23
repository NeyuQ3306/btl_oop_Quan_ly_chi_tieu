# Nghiệm thu UI tuần 2 — Trọng Trung

## Đã quan sát trên máy Trung, 22/10/2026

- Chọn ảnh hóa đơn thật bằng giao diện: có kết quả OCR vào form, nhưng WinMart nhận sai nhiều trường.
- Thiếu ngày: chặn lưu.
- Lệch tổng: chặn lưu.
- Ba món mẫu: lưu đúng 3 giao dịch, 95000 VND.
- Thống kê: Food 65000, Education 30000 VND.

![Chặn thiếu ngày](evidence/windows-20261022/screenshots/missing-date.png)
![Chặn lệch tổng](evidence/windows-20261022/screenshots/mismatched-total.png)
![Lịch sử sau lưu mẫu](evidence/windows-20261022/screenshots/history-saved.png)
![Thống kê mẫu](evidence/windows-20261022/screenshots/report.png)

Ảnh mẫu chứng minh UI/lưu/thống kê, không chứng minh OCR ảnh thật chính xác. Ảnh lịch sử không tự chứng minh đã tắt và mở app. Log tự động có kiểm tra JVM restart PASS.

## Còn cần người thao tác Windows xác nhận

### Hủy OCR, giữ bản đang nhập
1. Mở form mới, nạp mẫu, đổi cửa hàng thành “KIEM THU HUY OCR”; chưa lưu.
2. Chọn ảnh và đồng ý thay dữ liệu nếu được hỏi. Khi đang đọc, bấm Hủy OCR.
3. Kiểm tra dữ liệu trước đọc còn nguyên, sửa/nhập tay được và lịch sử không tăng.
4. Nếu OCR kết thúc trước khi bấm hủy, ghi “chưa thử được”, không tính PASS. Kiểm thử tự động đã bao phủ hủy bằng engine được tiêm vào.

### Thiếu Tesseract, vẫn nhập tay được
Đóng ứng dụng. Trong PowerShell ở gốc clone:
```powershell
$trungPreviousTesseract = $env:TESSERACT_CMD
try {
    $env:TESSERACT_CMD = Join-Path $env:TEMP 'trung-missing-tesseract-for-test.exe'
    .\run-team.cmd
} finally {
    if ($null -eq $trungPreviousTesseract) {
        Remove-Item Env:TESSERACT_CMD -ErrorAction SilentlyContinue
    } else {
        $env:TESSERACT_CMD = $trungPreviousTesseract
    }
}
```
Trong ứng dụng: mở form, nạp mẫu, chọn ảnh. Mong đợi thông báo OCR lỗi, giữ dữ liệu mẫu, vẫn sửa/nhập tay được. Chụp kết quả rồi đóng app để khôi phục biến môi trường. Không cần lưu thêm mẫu.

### Máy thứ hai và tích hợp cuối
- Quyền/Đại chạy cùng commit, ghi OS/JDK/JavaFX/Tesseract, chạy runner và thử giao diện thật.
- Sau bản OCR được sửa: ảnh thật → kiểm tra/sửa/thêm/xóa → xác nhận lưu → lịch sử/báo cáo → thoát và mở lại.
- Ghi rõ trường OCR nhận sai và phần sửa tay; thống nhất xử lý ưu đãi/khấu trừ với Quyền.
- Có review của thành viên khác trước khi Quyền điều phối merge.

## Trạng thái bàn giao
Code UI, log Windows và ảnh thao tác đã sẵn sàng review. Các mục thủ công chưa có bằng chứng ở trên vẫn đang chờ. Chưa tuyên bố chốt toàn bộ tuần 2.
