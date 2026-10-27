# Đại — đối chiếu review tuần 2 của Quyền, 27/10/2026

Tuần 2 của nhóm chưa đủ điều kiện chốt nghiệm thu hai máy. Việc hoàn thành code/CI của Đại không đồng nghĩa nhóm đã nghiệm thu.

## Yêu cầu và bằng chứng

| Yêu cầu trong review | Trạng thái hiện tại |
| --- | --- |
| Đo hồi quy đủ 12 ảnh sau sửa parser | Đã đo trên SHA d5e7f7c55f7a5e558949318e5474ca7ec566fc50, run 40522490143. OCR bổ sung: 8/19 món đủ trường, 11/12 tổng; baseline cũ 7/19, 11/12. |
| PR #13 còn Draft | Đã chuyển Ready for review; chưa merge/tích hợp. |
| Tên DASANI vẫn cần sửa | Vẫn là giới hạn thật. Parser phục hồi SL6 và thành tiền 26.400đ nhưng không tự suy đoán tên theo đáp án. Người dùng đối chiếu ảnh, sửa tên trước lưu. |
| Runner đo ảnh lỗi PowerShell 5.1 khi ghi phiên bản Java | Sửa tests/run-demo4-windows.ps1 tại 57eaa35: Start-Process ghi stdout/stderr ra hai file riêng rồi đưa vào environment.txt; kiểm tra ExitCode và dừng nếu Java thật sự lỗi. Không tắt ErrorActionPreference toàn script. Cần xác nhận trên Windows PowerShell 5.1; kết quả CI cũ không chứng minh bản sửa script này đã chạy trên 5.1. |
| Hồ sơ máy thật/ca thủ công còn thiếu | Quyền và Trung thực hiện trên SHA tích hợp được chốt. Không giao lại trách nhiệm nghiệm thu hai máy cho Đại. |

Bằng chứng đo 12 ảnh: https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40522490143/artifacts/12744035919

## Bàn giao runner

Dùng script chính sau khi tích hợp bản sửa; không cần chạy lại toàn bộ runner 521 kiểm tra đã đạt chỉ để kiểm tra việc ghi phiên bản Java. Xác nhận environment.txt có phiên bản Java, script tiếp tục tới đo ảnh và tạo results/COMPLETE.txt. Giữ hai file java-version.stdout.txt/java-version.stderr.txt khi báo lỗi.

Bản sửa chỉ thay cách thu thông tin phiên bản Java, không thay thuật toán OCR, ảnh hoặc đáp án. Kết quả đo 12 ảnh nêu trên thuộc SHA d5e7f7c, không ghi lại như kết quả của SHA mới.

## Điều kiện chốt nhóm

Quyền review/tích hợp và tổng hợp hồ sơ hai máy. Trung bổ sung ca thủ công còn thiếu theo review: hủy/ảnh lỗi, chặn lệch tổng, sửa/xóa món, SL0.5 và hai danh mục, đóng hẳn rồi mở lại; bổ sung metadata môi trường. Không suy diễn từ CI rằng những thao tác này đã được thực hiện.
