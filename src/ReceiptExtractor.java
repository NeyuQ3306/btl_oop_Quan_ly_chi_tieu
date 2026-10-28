import java.nio.file.Path;

/** OCR chỉ tạo bản nháp, không thay đổi UI hoặc ghi dữ liệu chi tiêu. */
public interface ReceiptExtractor {
    ReceiptDraft extract(Path imagePath);

    /** Tương thích với các lời gọi cũ nhận chuỗi đường dẫn. */
    default ReceiptDraft extract(String imagePath) {
        return extract(imagePath == null || imagePath.isBlank() ? null : Path.of(imagePath));
    }
}

