# Minh chứng bản tích hợp

Trích nguyên byte từ GitHub Actions, đọc ngày30/10/2026. Không chạy lại phép đo khi biên soạn.

## Nguồn OCR

[Run40888891538 / artifact12904284052](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40888891538/artifacts/12904284052), SHA1a0db46a700cd90cd6c7483b7d5c2911ece6e3c4. ZIP SHA256 `97ba56aeca5e2f24e54f7d7e86cf3d182c92bdf9ab88ccb40fe0b469de17d6dd` khớp digest GitHub.

- dai-real-local/: demo3+1 có OCR bổ sung;5/6 món,4/4 tổng/ngày,2/4 cửa hàng,3 trường sửa,0/0 thêm/xóa.
- dai-twelve-final/:12 ảnh phát triển;8/19 món,11/12 tổng/ngày,3/12 cửa hàng,30 trường sửa,0/1 thêm/xóa.
- environment.txt: từ demo4-measure-20261029-141553-9aaa90; WindowsCI,Temurin21.0.12.1,OCR bổ sung bật. Có tests/__pycache__/ chưa theo dõi, không ghi working tree hoàn toàn sạch.

## Nguồn ảnh

[Run40888904487 / artifact12903592957](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/40888904487/artifacts/12903592957), checkout b09edb8417716d67de18c122e9272207147f61ef. ZIP SHA256 `788a7c6ab4b651f5097799ae91a540b8cccdc51ed267ca104f0de9f4a19c0637` khớp digest GitHub.

02-receipt.png là form mẫu không lưu.05-history.png và06-statistics.png dùng sổ trống. Ảnh JavaFX thật từ CI, không phải ảnh OCR hóa đơn thật hoặc laptop nhóm. Không sửa ảnh hay ghép dữ liệu vào ảnh.

Cả hai SHA và main1d35c3fb6c8e01fc773db794862cba99b5daacf8 cùng tree a5d0eab44c8f9538975e73273c18600a0cb24928. Nguồn ảnh/số đo đúng cây ứng dụng đã tích hợp; việc demo laptop và chốt bộ nộp được theo dõi riêng.

SHA256SUMS ghi hash tệp trích (không bao gồm chính tệp checksum và README này).
