import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Properties;

/** Local-only evaluation; detailed outputs may contain receipt information. */
public final class DaiOcrBatchReport {
    private static String cell(Object value) {
        return value == null ? "<missing>" : value.toString().replace("\\", "\\\\")
                .replace("\t", "\\t").replace("\r", "\\r").replace("\n", "\\n");
    }
    private static void field(StringBuilder out, String id, String key, Object expected, Object actual, String status) {
        out.append(id).append('\t').append(key).append('\t').append(status).append('\t')
                .append(cell(expected)).append('\t').append(cell(actual)).append('\n');
    }
    static String details(String id, Properties p, ReceiptDraft actual) {
        StringBuilder out = new StringBuilder();
        field(out,id,"merchant",p.getProperty("merchant"),actual.getMerchant(),
                Objects.equals(p.getProperty("merchant"),actual.getMerchant()) ? "CORRECT" : "EDIT");
        field(out,id,"date",p.getProperty("date"),actual.getPurchaseDate(),
                Objects.equals(p.getProperty("date"),String.valueOf(actual.getPurchaseDate())) ? "CORRECT" : "EDIT");
        field(out,id,"totalVnd",p.getProperty("totalVnd"),actual.getTotalVnd(),
                Objects.equals(Long.valueOf(p.getProperty("totalVnd")),actual.getTotalVnd()) ? "CORRECT" : "EDIT");
        int n = Integer.parseInt(p.getProperty("items"));
        for (int i=0; i<n; i++) {
            String prefix = "item."+(i+1)+".";
            ReceiptItemDraft item = i < actual.getItems().size() ? actual.getItems().get(i) : null;
            Object[] values = item == null ? new Object[]{null,null,null,null}
                    : new Object[]{item.getName(),item.getQuantity(),item.getLineAmountVnd(),item.getCategory()};
            String[] keys = {"name","quantity","amountVnd","category"};
            for (int j=0;j<keys.length;j++) {
                String exp = p.getProperty(prefix+keys[j]);
                boolean correct = values[j] != null && (j==1
                        ? new BigDecimal(exp).compareTo((BigDecimal)values[j])==0
                        : j==2 ? Long.valueOf(exp).equals(values[j]) : exp.equals(values[j]));
                field(out,id,prefix+keys[j],exp,values[j],item==null ? "ADD_ROW_FIELD" : correct ? "CORRECT" : "EDIT");
            }
        }
        for (int i=n;i<actual.getItems().size();i++)
            field(out,id,"item."+(i+1),null,actual.getItems().get(i).getName(),"DELETE_ROW");
        return out.toString();
    }
    public static void main(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException("Usage: DaiOcrBatchReport <image-folder> <NEW-output-folder>");
        Path input=Path.of(args[0]), output=Path.of(args[1]);
        if (Files.exists(output)) throw new IllegalArgumentException("Output must not exist; use a new run folder");
        List<Path> images;
        try (var stream=Files.list(input)) {
            images=stream.filter(Files::isRegularFile).filter(p->p.getFileName().toString().toLowerCase(Locale.ROOT)
                    .matches(".*\\.(png|jpg|jpeg|bmp|tiff?)")).sorted().toList();
        }
        if (images.isEmpty()) throw new IllegalArgumentException("No images");
        List<Properties> expected = new ArrayList<>();
        List<String> hashes = new ArrayList<>();
        for (Path image:images) {
            Properties p=new Properties();
            try(var reader=Files.newBufferedReader(Path.of(image+".expected.properties"),StandardCharsets.UTF_8)) { p.load(reader); }
            DaiOcrEvaluate.compare(new ReceiptTextParser().parse(""),p);
            expected.add(p);
            String hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(image)));
            if(hashes.contains(hash)) throw new IllegalArgumentException("Duplicate image bytes: "+image.getFileName());
            hashes.add(hash);
        }
        StringBuilder scores=new StringBuilder("image,merchant_correct,date_correct,total_correct,expected_items,actual_items,exact_items,field_corrections,add_rows,delete_rows\n");
        StringBuilder fields=new StringBuilder("image\tfield\tstatus\texpected\tactual\n");
        StringBuilder warnings=new StringBuilder("image\twarning\n");
        StringBuilder manifest=new StringBuilder("image\tsha256\n");
        StringBuilder timings=new StringBuilder("image,elapsed_ms\n");
        ReceiptExtractor extractor=new TesseractReceiptExtractor();
        for(int i=0;i<images.size();i++) {
            String id=images.get(i).getFileName().toString();
            long started=System.nanoTime();
            ReceiptDraft actual=extractor.extract(images.get(i));
            timings.append(id).append(',').append((System.nanoTime()-started)/1_000_000).append('\n');
            var s=DaiOcrEvaluate.compare(actual,expected.get(i));
            scores.append(String.format(Locale.ROOT,"%s,%s,%s,%s,%d,%d,%d,%d,%d,%d%n",id,s.merchant(),s.date(),s.total(),s.expectedItems(),s.actualItems(),s.exactItems(),s.fieldCorrections(),s.addRows(),s.deleteRows()));
            fields.append(details(id,expected.get(i),actual));
            for(String warning:actual.getWarnings()) warnings.append(id).append('\t').append(cell(warning)).append('\n');
            System.out.println("EVALUATED_IMAGE="+id+"; progress="+(i+1)+"/"+images.size());
            manifest.append(id).append('\t').append(hashes.get(i)).append('\n');
        }
        // COMPLETE is written last; an interrupted/incomplete output must not be used.
        Files.createDirectories(output);
        Files.writeString(output.resolve("timings.csv"),timings,StandardCharsets.UTF_8);
        Files.writeString(output.resolve("accuracy.csv"),scores,StandardCharsets.UTF_8);
        Files.writeString(output.resolve("fields.tsv"),fields,StandardCharsets.UTF_8);
        Files.writeString(output.resolve("warnings.tsv"),warnings,StandardCharsets.UTF_8);
        Files.writeString(output.resolve("image-hashes.tsv"),manifest,StandardCharsets.UTF_8);
        Files.writeString(output.resolve("COMPLETE.txt"),"Evaluated "+images.size()+" images. Not an accuracy PASS or two-machine acceptance.\n",StandardCharsets.UTF_8);
        System.out.println("EVALUATED_IMAGES="+images.size()+"; see local output, not a PASS claim.");
    }
}
