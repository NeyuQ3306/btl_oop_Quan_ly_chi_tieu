# Hóa đơn thật nhiều món — bộ phát triển

Nguồn [ReceiptVQA / LiGT_VQA](https://github.com/phong-lt/LiGT_VQA): Thanh-Phong Le, Trung Le Chi Phan, Nghia Hieu Nguyen, Kiet Van Nguyen (2025), DOI 10.1007/s10032-025-00515-z.

Ảnh và nhãn dẫn xuất trong thư mục này theo **CC BY-NC-SA 4.0**, https://creativecommons.org/licenses/by-nc-sa/4.0/ ; không áp dụng MIT của mã nguồn cho dữ liệu này. Phục vụ nghiên cứu/bài tập phi thương mại. Ảnh giữ nguyên byte từ kho chính thức; manifest ghi hash/vị trí ZIP. Nhãn do Codex đọc ảnh, nhóm cần review. Nhãn chỉ dùng chấm kết quả, không nạp vào OCR/parser.

Chọn 5 ảnh ngoài bộ 12 cũ trước khi chạy OCR, theo tiêu chí nhìn thấy >=3 món: 4/4/4/6/3 món (21 món). Giữ toàn bộ ca sai sau khi đo. Đây là bộ phát triển, không phải kiểm định độc lập. Ảnh có mã vạch, đơn vị tính, giá đăng ký/giá bán, CK=0, ảnh xa/nghiêng. TALALA 00001951 và giày 00003596 đã xem nhưng không chọn: ảnh đầu có tổng/chiết khấu không rõ để lập nhãn chắc chắn; ảnh sau chỉ 2 món.

Chạy app bằng `run-multiline-demo.cmd`, chọn ảnh JPG trực tiếp trong thư mục này; không nạp mẫu. Đối chiếu số lượng/thành tiền/tổng/ngày với ảnh. Chỉ gọi đạt số học khi đủ đúng các dòng, không thừa/thiếu; tên/danh mục kiểm tra riêng. Kết quả thử nghiệm đi kèm hồ sơ docs/dai/week3, không suy ra nghiệm thu laptop Trung.
