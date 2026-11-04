import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Conservative line-oriented parser for simple VND shop receipts and VAT tables.
 * Ambiguous data stays null (never auto-saves; the UI owns confirmation).
 */
public final class ReceiptTextParser {
    private static final Pattern DATE_DMY = Pattern.compile("(?<!\\d)(\\d{1,2})[./-](\\d{1,2})[./-](\\d{2}|\\d{4})(?!\\d)");
    private static final Pattern DATE_ISO = Pattern.compile("(?<!\\d)(\\d{4})-(\\d{1,2})-(\\d{1,2})(?!\\d)");
    private static final Pattern CURRENCY_DECLARATION = Pattern.compile("(?im)^\\s*(?:currency|loai tien|don vi tien te|tien te)\\s*[:：-]?\\s*(?:rm|myr|usd|sgd|eur|gbp|aud|cad|jpy|krw|cny|thb|idr|hkd|php|inr)\\b");
    private static final Pattern DATE_WORDS = Pattern.compile("(?iu)(?:ngày|ngay)\\s*[:：]?\\s*(\\d{1,2})\\s*(?:tháng|thang|thg)\\s*(\\d{1,2})\\s*,?\\s*(?:năm\\s*|nam\\s*)?(\\d{4})(?!\\d)");
    private static final Pattern FOREIGN = Pattern.compile("(?iu)(?<!\\p{L})(?:rm|myr|usd|sgd|eur|gbp|aud|cad|jpy|krw|cny|thb|idr|hkd|php|inr)(?!\\p{L})|[$€£¥₹]");
    private static final Pattern MONEY = Pattern.compile("(?<![\\d.,])(?:\\d{1,3}(?:[.,]\\d{3})+|\\d+)(?:\\s*(?:đ|₫|vnd))?(?![\\d.,])", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern MONEY_TAIL = Pattern.compile("(?i)(?:^|\\s|[-−–—])(\\d+(?:[.,]\\d{3})*(?:\\s*(?:đ|₫|VND))?)\\s*$");
    private static final Pattern TABLE_ROW = Pattern.compile("(?i)^(.+?)\\s+(\\d+(?:[.,]\\d+)?)\\s+(\\d+(?:[.,]\\d{3})*)\\s*$");
    private static final Pattern X_QUANTITY = Pattern.compile("(?i)\\s+[x×]\\s*(\\d+(?:[.,]\\d+)?)\\s*$");
    private static final Pattern FOREIGN_DECIMAL = Pattern.compile("(?<![\\d.,])\\d+[.,]\\d{1,2}(?!\\d)");
    private static final Pattern PERCENT = Pattern.compile("(?<!\\d)\\d+(?:[.,]\\d+)?\\s*%");
    private static final Pattern BUYER_METADATA = Pattern.compile(
            "^(?:pg|saletype|quay|nv|phu thu|tien khach tra|tien tra lai|tong so luong|tong tien giam|tong tien a giam|spt|so bien lai|phuc vu boi|thoi gian|ma hd|ma hb|so hb|nhan vien|thu ngan|powered by|nguoi mua|ten nguoi mua|ho ten nguoi mua|khach hang|ten khach hang|don vi mua|ten don vi mua|buyer|customer|account|account number|so tai khoan|tai khoan|stk|ngan hang|bank|ma so thue|mst|tax code|tax id|ma khach hang|ma don hang|ma giao dich|so hoa don|so hd|ma hoa don|invoice no|so tham chieu|dia chi|dien thoai|so dien thoai|sdt|hotline|website|email|mau so|ky hieu|so seri|qr|ma qr|dt|reg|ban so|banso|nguoi nhan|so thue|currency|loai tien|don vi tien te)\\b");
    private static final Pattern SELLER_LABEL = Pattern.compile(
            "^(?:ten don vi ban|don vi ban|nguoi ban|ten nguoi ban|seller|merchant)\\s*[:：-]\\s*(.+)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern VAT_LABEL = Pattern.compile("^(?:thue(?: suat| gtgt| gia tri gia tang)?|tien thue(?: gtgt)?|vat(?:\\s*(?:\\d+(?:[.,]\\d+)?%|amount|gtgt|[:：]))?|tax amount|sales tax)\\b");
    private static final Pattern SUBTOTAL_LABEL = Pattern.compile("^(?:tong(?:\\s+cong)?\\s+(?:tien\\s+)?hang(?:\\s+hoa)?|cong\\s+tien\\s+hang|tien\\s+hang|subtotal|thanh\\s+tien|tam\\s+tinh)(?:\\b|\\s)");
    private static final Pattern TOTAL_LABEL = Pattern.compile("^(?:tong(?:\\s+(?:cong|tien|thanh toan|tien thanh toan|cong thanh toan))?|thanh toan|phai tra|so tien phai tra|tong so tien thanh toan|grand total|total(?: payment)?|amount due|payable)\\b");
    private static final Pattern TABLE_HEADER = Pattern.compile("(?:ten (?:hang|san pham|sp)|don gia|thanh tien|so luong|\\bstt\\b|\\bqty\\b|\\bamount\\b|\\bprice\\b)");
    private static final Pattern EXCLUDED_LINE = Pattern.compile("^(?:hoa don|hoa don gia tri gia tang|bien lai|phieu thu|phieu thanh toan|receipt|invoice|thank you|cam on|ngay|gio|date|time|sdt|d/c|mst|vat|thue|tien giam|giam gia|chiet khau|khuyen mai|phi dich vu|shipping|discount|payment method|hinh thuc thanh toan|tien khach dua|tien thua|cash|change|so tien bang chu|bang chu)\\b");
    private static final Pattern INDEX = Pattern.compile("^\\d{1,3}[.)]?\\s+(?=\\S)");
    private static final Pattern LEADING_QUANTITY = Pattern.compile(
            "^(\\d{1,3}(?:[.,]\\d+)?)\\s+(.+\\p{L}.*)$");
    private static final Pattern QUANTITY_FIRST_LINE = Pattern.compile(
            "^\\d{1,3}\\s+\\p{L}.*\\s+\\d+(?:[.,]\\d{3})*(?:\\s*(?:đ|₫|vnd))?$",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern CASH_LABEL = Pattern.compile(
            "^(?:tien mat|cash|tra bang tien mat|thanh toan tien mat)\\s*[:：]?(?:\\s+([\\d.,]+(?:\\s*(?:vnd|đ|₫))?))?$");
    private final KeywordClassifier classifier = new KeywordClassifier();

    public ReceiptDraft parse(String text) {
        UUID id = UUID.randomUUID();
        List<ReceiptItemDraft> items = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return new ReceiptDraft(id, null, null, null, items, List.of("OCR không đọc được chữ; hãy nhập thủ công."));
        }
        text = normalizeLayouts(text, warnings);
        String merchant = null;
        LocalDate date = null;
        int datePriority = -1;
        Long subtotal = null;
        Long vat = null;
        Long total = null;
        int totalPriority = -1;
        boolean totalConflict = false;
        boolean sawVat = false;
        boolean table = false;
        boolean tableQuantity = false;
        boolean tablePrice = false;
        boolean tableDiscount = false;
        String pendingName = null;
        boolean afterSummary = false;
        boolean sawExplicitTotal = false;
        boolean cashNextLine = false;
        Long cashCandidate = null;
        final boolean quantityFirstLayout = hasQuantityFirstLayout(text);
        final boolean hasTable = text.lines().anyMatch(l -> isTableHeader(fold(normalizeLine(l))) || fold(l).contains("#saletype"));
        int candidatePosition = 0;
        boolean foreignReceipt = CURRENCY_DECLARATION.matcher(fold(text)).find();
        if (foreignReceipt) warnings.add("Hóa đơn khai báo ngoại tệ, không trích xuất số tiền thành VND khi chưa quy đổi xác minh.");
        for (String raw : text.split("\\R")) {
            String line = normalizeLine(raw);
            if (line.isEmpty()) continue;
            line = line.replaceAll("(?<=\\d)\\s*[|¦]+\\s*$", "").strip();
            String n = fold(line);
            if (cashNextLine) {
                cashNextLine = false;
                if (MONEY.matcher(line).matches()) {
                    cashCandidate = parseVnd(line);
                    continue;
                }
                warnings.add("Sau nhãn TIỀN MẶT không có số tiền rõ ràng; cần đối chiếu ảnh.");
            }
            boolean metadata = isMetadata(n);
            LocalDate parsedDate=parseDate(line,warnings);
            int dp=n.matches(".*(?:ngay|thoi gian|date).*" )?3:(line.matches(".*\\d{1,2}:\\d{2}.*")?2:1);
            if(parsedDate!=null && dp>datePriority){date=parsedDate;datePriority=dp;}
            if (!afterSummary && merchant == null && !metadata && candidatePosition < 12) {
                Matcher seller = SELLER_LABEL.matcher(n);
                if (seller.matches()) {
                    int colon = Math.max(line.indexOf(':'), line.indexOf('：'));
                    if (colon >= 0 && colon + 1 < line.length()) merchant = line.substring(colon + 1).trim();
                } else if (isPossibleMerchant(line, n)) {
                    merchant = line;
                }
            }
            if (n.startsWith("#saletype")) { table=true; tableQuantity=true; tablePrice=false; continue; }
            if (isTableHeader(n)) {
                table = true;
                tableQuantity = n.contains("s.luong") || n.contains("§l") || n.contains("so luong") || n.matches(".*\\bsl\\b.*") || n.contains("qty");
                tablePrice = n.contains("dongia") || n.contains("don gia") || n.contains("price") || n.contains("dgia");
                tableDiscount = n.matches(".*\\bck\\b.*");
                pendingName = null;
                continue;
            }
            if (metadata || isHeader(n) || DATE_DMY.matcher(line).find() || DATE_ISO.matcher(line).find()) { pendingName = null; candidatePosition++; continue; }
            Matcher cashLabel = CASH_LABEL.matcher(n);
            if (cashLabel.matches()) {
                afterSummary = true;
                cashNextLine = cashLabel.group(1) == null;
                if (!cashNextLine) cashCandidate = parseVnd(cashLabel.group(1));
                continue;
            }
            if (foreignReceipt) { candidatePosition++; continue; }
            if (isVat(n)) {
                sawVat = true;
                Long amount = readOneAmount(line, warnings, "thuế VAT", true);
                if (amount == null) warnings.add("Không xác định được số tiền VAT; cần kiểm tra ảnh gốc.");
                else if (vat != null && !vat.equals(amount)) { vat = null; warnings.add("Các dòng VAT có số tiền khác nhau."); }
                else vat = amount;
                afterSummary = true;
                continue;
            }
            if (isSubtotal(n)) {
                Long parsed = readOneAmount(line, warnings, "tiền hàng trước thuế", false);
                if (parsed != null) subtotal = parsed;
                afterSummary = true;
                continue;
            }
            int priority = totalPriority(n);
            if (priority >= 0) {
                sawExplicitTotal = true;
                Long parsed = readOneAmount(line, warnings, "tổng thanh toán", false);
                if (parsed != null) {
                    if (priority > totalPriority) { total = parsed; totalPriority = priority; totalConflict = false; }
                    else if (priority == totalPriority && !parsed.equals(total)) { totalConflict = true; warnings.add("Nhiều dòng tổng thanh toán không khớp; cần sửa thủ công."); }
                }
                afterSummary = true;
                continue;
            }
            if (afterSummary || (hasTable && !table) || isNonItem(n)) { pendingName = null; continue; }
            if (pendingName != null && table && tableQuantity && tablePrice && !tableDiscount) {
                String recovered = recoverVerticalQuantity(line);
                if (!recovered.equals(line)) {
                    warnings.add("Số lượng nét dọc được đọc là 1 vì đơn giá bằng thành tiền; cần đối chiếu ảnh.");
                    line = recovered;
                }
            }
            // Only join adjacent name + numeric row inside a recognized table.
            if (table && tableQuantity && tablePrice) {
                String numbers = "\\d+(?:[.,]\\d+)?\\s+\\d+(?:[.,]\\d{3})*\\s+"
                        + (tableDiscount ? "\\d+(?:[.,]\\d{3})*\\s+" : "") + "\\d+(?:[.,]\\d{3})*";
                if (pendingName != null && line.matches(numbers)) {
                    line = pendingName + " " + line;
                } else if (pendingName != null && line.matches("[\\d\\s.,]+")) {
                    // Preserve the recognized name for correction, never guess omitted columns.
                    items.add(new ReceiptItemDraft(pendingName, null, null, classifier.classify(pendingName)));
                    warnings.add("Thiếu hoặc sai cột số của món; giữ trống số lượng/thành tiền: " + pendingName);
                    pendingName = null;
                    continue;
                } else if (line.matches(".*\\p{L}.*") && !MONEY_TAIL.matcher(line).find()) {
                    pendingName = INDEX.matcher(line).replaceFirst("");
                    continue;
                }
                pendingName = null;
            }
            if (tableDiscount) {
                Matcher discounted = Pattern.compile("^(.+?)\\s+(\\d+(?:[.,]\\d+)?)\\s+(\\d+(?:[.,]\\d{3})*)\\s+(\\d+(?:[.,]\\d{3})*)\\s+(\\d+(?:[.,]\\d{3})*)$").matcher(line);
                if (discounted.matches()) {
                    Long discount = parseVnd(discounted.group(4));
                    if (discount == null || discount != 0L) {
                        warnings.add("Chưa hỗ trợ phân bổ chiết khấu của món; cần nhập tay: " + line);
                        continue;
                    }
                    line = discounted.group(1) + " " + discounted.group(2) + " " + discounted.group(3) + " " + discounted.group(5);
                } else {
                    warnings.add("Không tách được đủ cột SL/đơn giá/CK/thành tiền; cần nhập tay: " + line);
                    continue;
                }
            }
            ReceiptItemDraft item = parseItem(line, table, tableQuantity, tablePrice, quantityFirstLayout, warnings);
            if (item != null) items.add(item);
            candidatePosition++;
        }
        if (!sawExplicitTotal && total == null && subtotal != null && !sawVat) {
            total = subtotal;
            warnings.add("Dùng dòng cộng tiền hàng làm tổng khi không có tổng thanh toán/VAT; cần xác nhận.");
        }
        if (totalConflict) total = null;
        if (!sawExplicitTotal && total == null && cashCandidate != null && !sawVat
                && subtotal == null && !items.isEmpty()) {
            try {
                long itemSum = 0;
                boolean valid = true;
                for (ReceiptItemDraft item : items) {
                    if (item.getLineAmountVnd() == null) { valid = false; break; }
                    itemSum = Math.addExact(itemSum, item.getLineAmountVnd());
                }
                if (valid && itemSum == cashCandidate.longValue()) {
                    total = cashCandidate;
                    warnings.add("Tổng được suy ra từ dòng TIỀN MẶT vì khớp tổng món; cần xác nhận đây là tổng thanh toán.");
                } else {
                    warnings.add("Tiền mặt không khớp tổng món; không dùng làm tổng thanh toán.");
                }
            } catch (ArithmeticException ex) {
                warnings.add("Tổng món vượt giới hạn số nguyên; không dùng dòng tiền mặt làm tổng.");
            }
        }
        if (merchant == null || merchant.isBlank()) { merchant = null; warnings.add("Không xác định được cửa hàng; không dùng thông tin người mua làm cửa hàng."); }
        if (date == null) warnings.add("Không xác định được ngày mua.");
        if (total == null) warnings.add("Không xác định được tổng thanh toán; giữ trống để người dùng sửa.");
        if (items.isEmpty()) warnings.add("Không xác định được món hàng; cần nhập hoặc sửa thủ công.");
        if (sawVat && vat == null) warnings.add("Có thuế VAT nhưng số tiền thuế chưa xác định.");
        if (total != null && subtotal != null && vat != null) {
            try {
                if (Math.addExact(subtotal, vat) != total) {
                    warnings.add("Tiền hàng + VAT không bằng tổng thanh toán; có thể có phí/giảm giá khác.");
                }
            } catch (ArithmeticException ex) { warnings.add("Tổng tiền hàng + VAT vượt giới hạn số nguyên."); }
        }
        if (total != null && !items.isEmpty()) {
            try {
                long sum = 0;
                boolean known = true;
                for (ReceiptItemDraft item : items) {
                    if (item.getLineAmountVnd() == null) { known = false; continue; }
                    sum = Math.addExact(sum, item.getLineAmountVnd());
                }
                if (!known) warnings.add("Có món chưa xác định thành tiền; kiểm tra trước khi lưu.");
                else if (sum != total) {
                    if (vat != null && subtotal != null && sum == subtotal) {
                        warnings.add("Tổng món bằng tiền hàng trước VAT, chưa bằng tổng thanh toán; cần chốt phân bổ VAT với Quyền trước khi lưu, không tự ghi thêm dòng VAT.");
                    } else {
                        warnings.add("Tổng thành tiền món lệch tổng thanh toán; cần đối chiếu và sửa trước khi lưu.");
                    }
                }
            } catch (ArithmeticException ex) { warnings.add("Cộng thành tiền món vượt giới hạn long."); }
        }
        return new ReceiptDraft(id, merchant, date, total, items, warnings);
    }

    private static boolean isTableHeader(String n) {
        n = n.replace("§l", "sl").replace("s.luong", "so luong").replace("d on", "don").replace("dongia", "don gia");
        return (n.matches(".*\\bsl\\b.*\\bso tien\\b.*"))
                || (TABLE_HEADER.matcher(n).find() && (countTableHints(n) >= 2 || n.matches(".*(?:stt|so luong|qty).*")))
                || n.matches(".*\\bsl\\b.*\\bdgia\\b.*\\bttien\\b.*");
    }

    private static String normalizeLine(String raw) {
        String line = collapseGroupedAmounts(raw.strip().replaceAll("(?<=\\d)([.,])\\s+(?=\\d{2}(?:\\D|$))", "$1")).replaceAll("^[|¦:;‘’'\"`~_]+\\s*", "");
        // Printed zero cents are valid integral VND; nonzero cents remain unsupported.
        line = line.replaceAll("(?<![\\d.,])(\\d{1,3}(?:,\\d{3})+)\\.00(?!\\d)", "$1");
        line = line.replaceAll("(?<![\\d.,])(\\d{1,3}(?:\\.\\d{3})+),00(?!\\d)", "$1");
        line = line.replaceAll("(?<=\\d)\\s*[|¦*]+\\s*$", "");
        return line.replaceAll("(\\d{1,3}(?:[.,]\\d{3})+)[.]$", "$1");
    }

    /** Recognize column order and multiline supermarket rows using layout, never image IDs. */
    private static String normalizeLayouts(String text, List<String> warnings) {
        String[] lines = text.split("\\R");
        List<String> out = new ArrayList<>();
        boolean priceBeforeQuantity = false;
        boolean itemTable = false;
        boolean sawDate = false;
        boolean unitColumn = false;
        for (int i=0;i<lines.length;i++) {
            String line=normalizeLine(lines[i]);
            String n=fold(line);
            // A noisy column header is still explicit layout evidence when all
            // four labels occur in order. Do not apply fuzzy substitutions to
            // product names or numeric values.
            if (n.matches("^(?:ten|stt)\\b.*\\bs[.]lu(?:o|ro)ng\\b.*\\bdon gia\\b.*\\bthanh ti(?:e)?n\\b.*")) {
                line = "Tên hàng SL Đơn giá Thành tiền";
                n = fold(line);
                warnings.add("Nhận diện tiêu đề cột số lượng/đơn giá/thành tiền bị nhiễu; cần đối chiếu ảnh.");
            }
            if (n.matches("^(?:tong|tng)\\s+so?\\s*:\\s*\\d+$")) {
                line = "Tổng số lượng: " + line.substring(line.lastIndexOf(':')+1).strip(); n=fold(line);
            }
            // Repair only an anchored summary label followed by numbers.
            // Never rewrite product text or infer amounts from the expected total.
            Matcher noisyTotal = Pattern.compile("(?iu)^(tng\\s+(?:tin|tien|cng|cong)|thnh\\s+tin|cong\\s+tin\\s+hang)\\s*:?\\s+([0-9][0-9.,]*[dđ]?)$").matcher(n);
            if (noisyTotal.matches()) {
                String label = noisyTotal.group(1).startsWith("cong") ? "Cộng tiền hàng"
                        : noisyTotal.group(1).startsWith("thnh") ? "Thành tiền" : "Tổng tiền";
                line = label + ": " + noisyTotal.group(2); n = fold(line);
                warnings.add("Nhận diện nhãn tổng tiền bị mất chữ; cần đối chiếu ảnh.");
            }
            if (n.matches("^ten\\s+hang\\s+sl[.]?\\s+(?:gia|cha)\\s+ck\\s+th.*ti.*")) {
                line = "Tên hàng SL Đơn giá CK Thành tiền"; n = fold(line);
                warnings.add("Nhận diện bảng có cột chiết khấu; cần kiểm tra các cột số.");
            }
            if (n.matches(".*\\bsl\\b.*\\b(?:dvt|pvt)\\b.*") && n.matches(".*(?:don\\s*gia|thanh).*")) {
                unitColumn = true;
                line = "Tên hàng SL Đơn giá Thành tiền"; n = fold(line);
            }
            sawDate |= DATE_DMY.matcher(line).find() || DATE_ISO.matcher(line).find();
            Matcher numericRow = Pattern.compile("^(.+?)\\s+(\\d+(?:[.,]\\d+)?)\\s+(\\d{1,3}(?:[.,]\\d{3})+)\\s+(\\d{1,3}(?:[.,]\\d{3})+)[%*]?\\s*$").matcher(line);
            if (sawDate && !itemTable && numericRow.matches() && !isNonItem(n) && !isVat(n)) {
                BigDecimal q=parseQuantity(numericRow.group(2));Long unit=parseVnd(numericRow.group(3)),amount=parseVnd(numericRow.group(4));
                if(q!=null && q.signum()>0 && unit!=null && amount!=null && q.multiply(BigDecimal.valueOf(unit)).compareTo(BigDecimal.valueOf(amount))==0) {
                    out.add("Tên hàng SL Đơn giá Thành tiền"); itemTable=true;
                    line=numericRow.group(1)+" "+numericRow.group(2)+" "+numericRow.group(3)+" "+numericRow.group(4);
                }
            }
            if (n.matches(".*\\bsl\\b.*") && (n.contains("so tien") || (n.contains("mat hang") && n.contains("gia")))) {
                priceBeforeQuantity=n.indexOf("gia")>=0 && n.indexOf("gia")<n.indexOf("sl");
                itemTable=true;
                out.add(priceBeforeQuantity ? "Tên hàng SL Đơn giá Thành tiền" : "Mặt hàng SL Số tiền");
                continue;
            }
            if(isTableHeader(n)) itemTable=true;
            // Barcode + name on one line, VAT-rate + qty/unit/amount on the next.
            Matcher product=Pattern.compile("^[\\p{Punct}\\s]*\\d{8,14}\\s+(.+)$").matcher(line);
            if (itemTable && unitColumn && product.matches() && i+1<lines.length) {
                int nextIndex = i+1;
                String next = normalizeLine(lines[nextIndex]);
                if (fold(next).matches("^gia\\s*dang\\s*ky\\s*:?.*\\d.*") && nextIndex+1<lines.length)
                    next = normalizeLine(lines[++nextIndex]);
                next = next.replaceFirst("(?iu)^Giá\\s*bán\\s*:\\s*", "");
                Matcher units = Pattern.compile("^(\\d+(?:[.,]\\d+)?)\\s+[\\p{L}]{1,8}\\s+(\\d+(?:[.,]\\d{3})*)\\s+(\\d+(?:[.,]\\d{3})*)$").matcher(next);
                if (units.matches()) {
                    out.add(product.group(1).strip()+" "+units.group(1)+" "+units.group(2)+" "+units.group(3));
                    i=nextIndex; continue;
                }
            }
            if(itemTable && product.matches() && i+1<lines.length) {
                String next=normalizeLine(lines[i+1]).replaceFirst("(?iu)^VAT\\s*\\d+(?:[.,]\\d+)?%\\s*", "");
                // OCR often confuses the printed quantity 1 with a vertical stroke.
                // Recover only where an explicit table and exact unit/amount equality support it.
                Matcher one=Pattern.compile("^[|Il\\]]\\s+(\\d+(?:[.,]\\d{3})*)\\s+(\\d+(?:[.,]\\d{3})*)$").matcher(next);
                if(one.matches() && parseVnd(one.group(1))!=null && parseVnd(one.group(1)).equals(parseVnd(one.group(2)))) {
                    next="1 "+one.group(1)+" "+one.group(2);
                    warnings.add("Số lượng 1 được suy ra từ đơn giá bằng thành tiền và ký tự OCR dạng nét dọc; cần xác nhận.");
                }
                // On VAT-tagged rows the OCR can append one tiny artifact after the
                // three numeric columns (e.g. "| j="). Accept it only in this
                // barcode continuation context, where the row structure is explicit.
                Matcher numbers=Pattern.compile("^(\\d+(?:[.,]\\d+)?)\\s+(\\d+(?:[.,]\\d{3})*)\\s+(\\d+(?:[.,]\\d{3})*)(\\s*[|¦]+\\s*[\\p{L}]{1,2}=?\\s*)?$").matcher(next);
                if(numbers.matches()) {
                    if(numbers.group(4)!=null) warnings.add("Bỏ qua ký tự OCR thừa sau dòng số lượng/giá tiền; cần đối chiếu ảnh.");
                    out.add(product.group(1).strip()+" "+numbers.group(1)+" "+numbers.group(2)+" "+numbers.group(3));i++;continue;
                }
            }
            if(priceBeforeQuantity && i+1<lines.length && line.matches(".*\\p{L}.*") && !isNonItem(n)) {
                String next=normalizeLine(lines[i+1]);
                Matcher numbers=Pattern.compile("^(?:\\d[ ]?){8,14}\\s+(\\d+(?:[.,]\\d{3})*)\\s+(\\d+(?:[.,]\\d+)?)\\s+(\\d+(?:[.,]\\d{3})*)$").matcher(next);
                if(numbers.matches()) {
                    out.add(line+" "+numbers.group(2)+" "+numbers.group(1)+" "+numbers.group(3));i++;continue;
                }
            }
            // Append wrapped modifiers to the immediately preceding item name.
            if(itemTable && !out.isEmpty() && line.matches(".*\\p{L}.*") && !MONEY_TAIL.matcher(line).find()
                    && !isNonItem(n) && !isHeader(n)) {
                String prev=out.get(out.size()-1);
                Matcher row=Pattern.compile("^(.+\\(.+?)\\s+(\\d+(?:[.,]\\d+)?)\\s+(\\d+(?:[.,]\\d{3})*)$").matcher(prev);
                if(row.matches() && !row.group(1).contains(")") && line.contains(")")) {
                    out.set(out.size()-1,row.group(1)+" "+line+" "+row.group(2)+" "+row.group(3));continue;
                }
            }
            out.add(line);
        }
        return String.join("\n",out);
    }

    private static String recoverVerticalQuantity(String line) {
        Matcher one=Pattern.compile("^[Il|\\]]\\s+(\\d+(?:[.,]\\d{3})*)\\s+(\\d+(?:[.,]\\d{3})*)$").matcher(line);
        if(one.matches()) {
            Long unit=parseVnd(one.group(1)), amount=parseVnd(one.group(2));
            if(unit!=null && unit>0 && unit.equals(amount)) return "1 "+one.group(1)+" "+one.group(2);
        }
        return line;
    }

    private static int countTableHints(String n) {
        int count = 0;
        for (String token : new String[]{"ten hang", "ten san pham", "stt", "so luong", "sl", "don gia", "thanh tien", "qty", "amount", "price"}) {
            if (n.matches(".*\\b" + Pattern.quote(token) + "\\b.*")) count++;
        }
        return count;
    }

    private ReceiptItemDraft parseItem(String line, boolean table, boolean hasQty, boolean hasPrice, boolean quantityFirst, List<String> warnings) {
        if (FOREIGN.matcher(line).find()) { warnings.add("Bỏ qua dòng món dùng ngoại tệ, không phải VND: " + line); return null; }
        String current = table ? INDEX.matcher(line).replaceFirst("") : line;
        Matcher last = MONEY_TAIL.matcher(current);
        if (!last.find()) return null;
        int start = last.start(1);
        String prefix = current.substring(0, start).strip();
        if (prefix.isEmpty() || isNonItem(fold(prefix))) return null;
        if (negativeBefore(current, start)) { warnings.add("Bỏ qua số tiền món âm, không đổi thành dương: " + line); return null; }
        Long amount = parseVnd(last.group(1));
        if (amount == null) { warnings.add("Không xác định được thành tiền món: " + line); return null; }
        String name = prefix;
        BigDecimal qty = BigDecimal.ONE;
        Long unitPrice = null;
        boolean foundQty = false;
        if (quantityFirst && !table) {
            Matcher leading = LEADING_QUANTITY.matcher(prefix);
            if (leading.matches()) {
                BigDecimal parsed = parseQuantity(leading.group(1));
                if (parsed != null && parsed.signum() > 0) {
                    name = leading.group(2).strip();
                    qty = parsed;
                    foundQty = true;
                }
            }
        }
        Matcher triple = TABLE_ROW.matcher(prefix);
        if (!foundQty && triple.matches() && (table || seemsMoney(triple.group(3)))) {
            String possibleName = triple.group(1).strip();
            BigDecimal possibleQty = parseQuantity(triple.group(2));
            Long possibleUnit = parseVnd(triple.group(3));
            if (possibleQty != null && possibleQty.signum() > 0 && possibleUnit != null && !possibleName.isEmpty()) {
                name = possibleName; qty = possibleQty; unitPrice = possibleUnit; foundQty = true;
            }
        }
        if (!foundQty) {
            Matcher x = X_QUANTITY.matcher(prefix);
            if (x.find()) {
                BigDecimal parsed = parseQuantity(x.group(1));
                if (parsed != null && parsed.signum() > 0) {
                    name = prefix.substring(0, x.start()).strip(); qty = parsed; foundQty = true;
                }
            } else if (table && hasQty && !hasPrice) {
                Matcher simple = Pattern.compile("^(.+?)\\s+(\\d+(?:[.,]\\d+)?)$").matcher(prefix);
                if (simple.matches()) {
                    BigDecimal parsed = parseQuantity(simple.group(2));
                    if (parsed != null && parsed.signum() > 0) {
                        name = simple.group(1).strip(); qty = parsed; foundQty = true;
                    }
                }
            } else if (table && hasQty && hasPrice) {
                qty = null;
                warnings.add("Không tách được số lượng/đơn giá của món: " + line);
            }
        }
        if (foundQty && name.matches("^\\d{1,3}\\s+.*")) name = INDEX.matcher(name).replaceFirst("");
        if (!name.matches(".*\\p{L}.*") || name.length() < 2 || isMetadata(fold(name)) || isNonItem(fold(name))) return null;
        Long lineAmount = amount;
        if (unitPrice != null) {
            try {
                if (qty.multiply(BigDecimal.valueOf(unitPrice)).compareTo(BigDecimal.valueOf(amount)) != 0) {
                    lineAmount = null;
                    warnings.add("Số lượng × đơn giá không khớp thành tiền; để trống thành tiền của món: " + name);
                }
            } catch (ArithmeticException ex) {
                lineAmount = null;
                warnings.add("Không kiểm tra được phép nhân đơn giá của món: " + name);
            }
        }
        return new ReceiptItemDraft(name, qty, lineAmount, classifier.classify(name));
    }

    private static String collapseGroupedAmounts(String line) {
        // Tesseract có thể xuất "42, 000" hoặc "172. 000".
        return line.replaceAll("(?<=\\d)([.,])\\s+(?=\\d{3}(?:\\D|$))", "$1");
    }

    private static boolean hasQuantityFirstLayout(String text) {
        int count = 0;
        for (String line : text.split("\\R")) {
            if (QUANTITY_FIRST_LINE.matcher(collapseGroupedAmounts(line.strip())).matches()) count++;
        }
        return count >= 3; // Tránh suy số thứ tự STT là số lượng từ một dòng.
    }

    private static boolean seemsMoney(String value) { return value.contains(".") || value.contains(",") || value.length() >= 4; }
    private static BigDecimal parseQuantity(String s) {
        try { return new BigDecimal(s.replace(',', '.')); } catch (NumberFormatException ex) { return null; }
    }
    private static boolean isMetadata(String n) {
        return BUYER_METADATA.matcher(n).find() || n.matches("^ban\\s*[:：]?\\s*\\d+.*") || n.matches("^ca\\s+\\d+.*")
                || n.matches("^(?:so\\s+)?\\d+[a-z]?(?:/\\d+)*\\s*.*(?:quan|phuong|duong|street|district|tp[. ]|q[. ]).*" )
                || n.matches("^(?:dc|d/c|dia chi|tel|phone)\\s*[:：.].*")
                || n.contains("www.") || n.contains("http") || n.contains("@")
                || n.matches("^(?:ma so thue|ten khach hang|ma so thue nguoi mua)\\s*[:：].*");
    }
    private static boolean isHeader(String n) {
        return n.matches("^(?:hoa don|hoa don gtgt|phieu thu|bien lai|invoice|receipt)(?:\\b.*)?$")
                || n.matches("^(?:ngay|date|gio|time)\\b.*")
                || n.matches("^(?:so|no)\\s*[:：]\\s*\\d+.*");
    }
    private static boolean isNonItem(String n) {
        return CASH_LABEL.matcher(n).matches() || (EXCLUDED_LINE.matcher(n).find() && !n.startsWith("vat ")) || isMetadata(n) || n.matches("^\\d+[.)]?$" )
                || n.matches("^(?:ma hang|ma sp|barcode|qr code)\\b.*");
    }
    private static boolean isPossibleMerchant(String line, String n) {
        if (isTableHeader(n) || isHeader(n) || isMetadata(n) || isNonItem(n) || TOTAL_LABEL.matcher(n).find()
                || SUBTOTAL_LABEL.matcher(n).find() || VAT_LABEL.matcher(n).find()
                || FOREIGN.matcher(line).find()) return false;
        if (!line.matches(".*\\p{L}.*") || line.length() > 85) return false;
        if (line.matches(".*\\d{6,}.*") || line.matches(".*(?:[.,]\\d{3}\\b|\\d+\\s*[đ₫]).*")) return false;
        if (n.contains("http") || n.contains("www.") || n.contains("@")) return false;
        return !n.matches("^(?:stt|ten hang|ten san pham|sl|so luong|don gia|thanh tien)\\b.*");
    }
    private static boolean isVat(String n) {
        if (n.matches("^vat(?:[ :：]*\\d.*|[ :：]*$|\\s+amount\\b.*|\\s+gtgt\\b.*)")) return true;
        return VAT_LABEL.matcher(n).find() && !n.startsWith("vat ");
    }
    private static boolean isSubtotal(String n) { return SUBTOTAL_LABEL.matcher(n).find(); }
    private static int totalPriority(String n) {
        if (n.matches(".*(?:giam|chiet khau|so luong|tra lai).*")) return -1;
        if (!TOTAL_LABEL.matcher(n).find() || isSubtotal(n)) return -1;
        return n.matches(".*(?:thanh toan|phai tra|grand total|amount due|total payment).*" ) ? 2 : 1;
    }
    private static String fold(String s) {
        return Normalizer.normalize(s.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replace('đ', 'd');
    }
    private static LocalDate parseDate(String line, List<String> warnings) {
        Matcher words = DATE_WORDS.matcher(line);
        if (words.find()) return checkedDate(words.group(), Integer.parseInt(words.group(3)), Integer.parseInt(words.group(2)), Integer.parseInt(words.group(1)), warnings);
        Matcher m = DATE_ISO.matcher(line);
        if (m.find()) return checkedDate(m.group(), Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)), warnings);
        m = DATE_DMY.matcher(line);
        if (!m.find()) return null;
        int year = Integer.parseInt(m.group(3));
        if (m.group(3).length() == 2) year += 2000;
        return checkedDate(m.group(), year, Integer.parseInt(m.group(2)), Integer.parseInt(m.group(1)), warnings);
    }
    private static LocalDate checkedDate(String raw, int year, int month, int day, List<String> warnings) {
        try { return LocalDate.of(year, month, day); }
        catch (DateTimeException ex) { warnings.add("Ngày OCR không hợp lệ: " + raw); return null; }
    }
    private static Long readOneAmount(String line, List<String> warnings, String label, boolean skipPercent) {
        if (FOREIGN.matcher(line).find()) { warnings.add("Tiền tệ không phải VND trong " + label + ": " + line); return null; }
        if (FOREIGN_DECIMAL.matcher(line).find()) { warnings.add("Dòng " + label + " chưa có số VND nguyên hợp lệ: dạng thập phân/ngoại tệ không được hỗ trợ: " + line); return null; }
        int colon=Math.max(line.lastIndexOf(':'),line.lastIndexOf('：'));
        if(colon>=0 && line.substring(0,colon).matches(".*[a-zA-Z\\p{L}].*"))line=line.substring(colon+1).strip();
        Matcher m = MONEY.matcher(line);
        Long found = null; int count = 0;
        while (m.find()) {
            if (skipPercent && line.substring(m.end()).stripLeading().startsWith("%")) continue;
            if (negativeBefore(line, m.start()) || line.substring(m.start(), m.end()).contains("-")) {
                warnings.add("Số tiền có dấu âm không được đổi thành dương trong " + label + ": " + line);
                return null;
            }
            Long value = parseVnd(m.group());
            if (value == null) continue;
            count++; found = value;
        }
        if (count != 1) {
            warnings.add("Không xác định được một số tiền " + label + " duy nhất; giữ thiếu: " + line);
            return null;
        }
        return found;
    }
    private static boolean negativeBefore(String line, int from) {
        String before = line.substring(0, from).stripTrailing();
        String after = line.substring(from).stripLeading();
        return before.endsWith("-") || before.endsWith("−") || before.endsWith("–") || before.endsWith("—")
                || (before.endsWith("(") && after.contains(")"));
    }
    private static Long parseVnd(String raw) {
        String digits = raw.replaceAll("(?iu)\\s*(?:đ|₫|vnd)\\s*$", "").strip();
        if (!digits.matches("(?:\\d{1,3}(?:[.,]\\d{3})+|\\d+)")) return null;
        try { return Long.parseLong(digits.replace(".", "").replace(",", "")); }
        catch (NumberFormatException ex) { return null; }
    }
}

