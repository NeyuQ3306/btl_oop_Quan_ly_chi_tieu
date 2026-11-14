import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
public final class LocalReceiptCandidatesTest {
 static int n;
 static void check(boolean b,String why){if(!b)throw new AssertionError(why);n++;}
 static String protocol(String a,String b){return "RECEIPT_OCR_V2\n"+Base64.getEncoder().encodeToString(a.getBytes(StandardCharsets.UTF_8))+"\n"+Base64.getEncoder().encodeToString(b.getBytes(StandardCharsets.UTF_8))+"\n";}
 public static void main(String[] a){
  var primary=LocalReceiptOcrTest.draft("Món chính",10000,List.of());
  String balanced="SHOP\nTên hàng SL Đơn giá Thành tiền\nMón A 1 7,000 7,000\nMón B 2 6,000 12,000\nMón C 1 8,000 8,000\nTng s: 4\nTổng 27,000";
  var chosen=LocalReceiptOcr.decodeCandidates(primary,protocol("broken",balanced));
  check(chosen.getItems().size()==3,"enhanced rows");check(chosen.getTotalVnd()==27000,"total");check(chosen.getReceiptId().equals(primary.getReceiptId()),"identity");
  check(LocalReceiptOcr.decodeCandidates(primary,protocol(balanced,"broken")).getItems().size()==3,"original survives bad enhancement");
  check(LocalReceiptOcr.decodeCandidates(primary,protocol(balanced,balanced.replace("Món A","Món X"))).getItems().get(0).getName().equals("Món A"),"tie retains original");
  check(LocalReceiptOcr.decodeCandidates(primary,protocol("broken",balanced.replace("Tổng 27,000","Tổng 99,000")))==primary,"unbalanced rejected");
  for(String invalid:List.of("RECEIPT_OCR_V2\n%%%%\n%%%%\n","RECEIPT_OCR_V2\n/w==\n/w==\n",protocol(balanced,balanced)+"extra\n","RECEIPT_OCR_V2\n\n\n")){
   var d=LocalReceiptOcr.decodeCandidates(primary,invalid);check(d.getItems().equals(primary.getItems()),"bad protocol preserves values");check(d.getWarnings().size()>primary.getWarnings().size(),"protocol warning");
  }
  check(LocalReceiptOcr.decodeCandidates(primary,"RECEIPT_OCR_V1\n"+balanced).getItems().size()==3,"v1 supported");
  System.out.println("PASS: "+n+" multi-candidate assertions");
 }
}
