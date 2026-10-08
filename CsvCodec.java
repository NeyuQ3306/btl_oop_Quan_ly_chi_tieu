import java.io.IOException;
import java.io.PushbackReader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

/** CSV UTF-8: hỗ trợ dấu phẩy, nháy kép và xuống dòng trong một trường. */
public final class CsvCodec {
    private CsvCodec() { }

    public static List<List<String>> decode(String text) throws IOException {
        List<List<String>> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        boolean closedQuote = false;
        if (text.startsWith("\uFEFF")) text = text.substring(1);
        try (PushbackReader reader = new PushbackReader(new StringReader(text), 1)) {
            int value;
            while ((value = reader.read()) != -1) {
                char c = (char) value;
                if (quoted) {
                    if (c == '"') {
                        int next = reader.read();
                        if (next == '"') field.append('"');
                        else {
                            quoted = false;
                            closedQuote = true;
                            if (next != -1) reader.unread(next);
                        }
                    } else field.append(c);
                    continue;
                }
                if (c == ',' || c == '\r' || c == '\n') {
                    boolean wasQuoted = closedQuote;
                    row.add(field.toString());
                    field.setLength(0);
                    closedQuote = false;
                    if (c != ',') {
                        if (c == '\r') {
                            int next = reader.read();
                            if (next != -1 && next != '\n') reader.unread(next);
                        }
                        if (wasQuoted || !(row.size() == 1 && row.get(0).isBlank())) rows.add(row);
                        row = new ArrayList<>();
                    }
                } else if (closedQuote) {
                    if (c != ' ' && c != '\t') throw new IOException("Ký tự sai sau dấu nháy CSV");
                } else if (c == '"') {
                    if (!field.toString().isBlank()) throw new IOException("Dấu nháy CSV không hợp lệ");
                    field.setLength(0);
                    quoted = true;
                } else field.append(c);
            }
        }
        if (quoted) throw new IOException("Trường CSV chưa đóng dấu nháy");
        if (!row.isEmpty() || field.length() > 0 || closedQuote) {
            row.add(field.toString());
            rows.add(row);
        }
        return rows;
    }

    public static String encode(List<? extends List<String>> rows) {
        StringBuilder out = new StringBuilder();
        for (List<String> row : rows) {
            for (int i = 0; i < row.size(); i++) {
                if (i > 0) out.append(',');
                String value = row.get(i);
                out.append('"').append(value.replace("\"", "\"\"")).append('"');
            }
            out.append('\n');
        }
        return out.toString();
    }
}

