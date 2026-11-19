import java.nio.file.*;
import java.util.*;
/** Captured recognizer text replay; labels never enter the parser. */
public final class MultilineReplayEvaluate {
 public static void main(String[] args) throws Exception {
  if(args.length!=3)throw new IllegalArgumentException("<images> <raw-text-folder> <new-output>");
  Path output=Path.of(args[2]);if(Files.exists(output))throw new IllegalArgumentException("Output exists");
  StringBuilder csv=new StringBuilder("image,expected_items,actual_items,numeric_items,total_correct,date_correct,all_numeric_correct\n"), details=new StringBuilder("image\tfield\tstatus\texpected\tactual\n"),warnings=new StringBuilder();
  try(var paths=Files.list(Path.of(args[0]))) {
   for(Path image:paths.filter(p->p.toString().endsWith(".jpg")).sorted().toList()) {
    var draft=new ReceiptTextParser().parse(Files.readString(Path.of(args[1],image.getFileName()+".txt")));
    var p=new Properties();try(var reader=Files.newBufferedReader(Path.of(image+".expected.properties"))){p.load(reader);}
    int n=Integer.parseInt(p.getProperty("items")),correct=0;
    for(int i=0;i<Math.min(n,draft.getItems().size());i++){
     var item=draft.getItems().get(i);String key="item."+(i+1)+".";
     if(item.getQuantity()!=null&&item.getQuantity().compareTo(new java.math.BigDecimal(p.getProperty(key+"quantity")))==0&&Objects.equals(item.getLineAmountVnd(),Long.valueOf(p.getProperty(key+"amountVnd"))))correct++;
    }
    boolean total=Objects.equals(draft.getTotalVnd(),Long.valueOf(p.getProperty("totalVnd")));
    boolean date=Objects.equals(String.valueOf(draft.getPurchaseDate()),p.getProperty("date"));
    csv.append(image.getFileName()+","+n+","+draft.getItems().size()+","+correct+","+total+","+date+","+(correct==n&&draft.getItems().size()==n&&total)+"\n");
    details.append(DaiOcrBatchReport.details(image.getFileName().toString(),p,draft));
    for(String w:draft.getWarnings())warnings.append(image.getFileName()+"\t"+w+"\n");
   }
  }
  Files.createDirectories(output);Files.writeString(output.resolve("scores.csv"),csv);Files.writeString(output.resolve("fields.tsv"),details);Files.writeString(output.resolve("warnings.tsv"),warnings);
  Files.writeString(output.resolve("COMPLETE.txt"),"Replay only; not a native photo accuracy claim.\n");System.out.print(csv);
 }
}
