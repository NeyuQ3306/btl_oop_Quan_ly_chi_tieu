import java.math.BigDecimal;
/** General layout tests use different values/names from development photos. */
public final class ReceiptMultilineRealTest {
 private static int checks;
 private static void check(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
 private static ReceiptDraft parse(String s){return new ReceiptTextParser().parse(s);}
 private static void item(ReceiptDraft d,int i,int q,long amount){var x=d.getItems().get(i);check(x.getQuantity()!=null&&x.getQuantity().compareTo(BigDecimal.valueOf(q))==0,"qty");check(Long.valueOf(amount).equals(x.getLineAmountVnd()),"amount");}
 public static void main(String[] a){
  var d=parse("CỬA HÀNG ABC\nNgày 03/11/2026\nTên hàng SL ĐVT Đơn giá Thành tiền\n123456789012 Bánh mới\n3 HOP 9,000 27,000\n123456789013 Trà mới\nGiá đăng ký: 15,000\nGiá bán: 2 CHAI 12,000 24,000\n123456789014 Kẹo\n1 GOI 5,000 5,000\nTổng tiền: 56,000");
  check(d.getItems().size()==3,"three unit-column rows");item(d,0,3,27000);item(d,1,2,24000);item(d,2,1,5000);check(Long.valueOf(56000).equals(d.getTotalVnd()),"total");
  d=parse("Cửa hàng XYZ\nNgày 03/11/2026\nSL Đơn giá Thành tiền\nMón A\nI 9,000 9,000\nMón B\n2 6,000 12,000\nCông tin hàng 21,000");
  check(d.getItems().size()==2,"vertical stroke retained");item(d,0,1,9000);check(Long.valueOf(21000).equals(d.getTotalVnd()),"noisy subtotal");
  d=parse("SHOP\nSL Đơn giá Thành tiền\nMón A\nI 9,000 18,000\nTổng 18,000");check(d.getItems().stream().noneMatch(i->i.getQuantity()!=null&&i.getQuantity().compareTo(BigDecimal.ONE)==0),"do not repair unequal values");
  d=parse("SHOP\nSL Đơn giá Thành tiền\nMón A\n9,000 9,000\nTổng 9,000");check(d.getItems().stream().noneMatch(i->i.getQuantity()!=null),"do not invent missing qty");
  d=parse("SHOP\nTên hàng SL Đơn giá\nTng tin trà 1 8,000 8,000\nTng tin 8,000\nNOW 7,000\nDELIVERY 1,000");check(d.getItems().size()==1,"summary stops extra rows");check(d.getItems().get(0).getName().equals("Tng tin trà"),"do not rewrite product name");check(Long.valueOf(8000).equals(d.getTotalVnd()),"noisy total");
  d=parse("SHOP\nTên hàng SL Giá CK Thành tiền\nVở mới 2 7,000 0 14,000\nTổng 14,000");check(d.getItems().size()==1,"discount header");item(d,0,2,14000);
  d=parse("SHOP\nTên hàng SL Giá CK Thành tiền\nVở mới 2 7,000 1000 13,000\nTổng 13,000");check(d.getItems().isEmpty(),"nonzero discount not ignored");
  d=parse("SHOP\nTên hàng SL Đơn giá\nTrà 1 10,000 10,000\nTHNH TIN 10,000\nVAT 10% 1,000\nTổng thanh toán 11,000");check(Long.valueOf(11000).equals(d.getTotalVnd()),"noisy subtotal preserves VAT");
  System.out.println("PASS: "+checks+" multiline layout assertions");
 }
}
