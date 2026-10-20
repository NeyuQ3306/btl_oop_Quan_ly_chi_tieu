/** Output máy đọc được cho bài kiểm thử ảnh OCR độc lập. */
public final class ReceiptOcrBenchmark {
    public static void main(String[] args) {
        if(args.length!=1) throw new IllegalArgumentException("Expected image path");
        ReceiptDraft d=new TesseractReceiptExtractor().extract(args[0]);
        System.out.println("RESULT\t"+clean(d.getMerchant())+"\t"+clean(d.getPurchaseDate())+"\t"+
                clean(d.getTotalVnd())+"\t"+d.getItems().size()+"\t"+d.getWarnings().size());
    }
    private static String clean(Object o) {
        return o==null ? "null" : o.toString().replace("\t"," ").replace("\n"," ");
    }
}
