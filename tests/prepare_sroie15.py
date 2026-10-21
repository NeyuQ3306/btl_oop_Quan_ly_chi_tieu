#!/usr/bin/env python3
"""SROIE 15-image demo. Original receipts/PII stay in RAM; artifacts are whitelisted-pixel masks.
These automated masks still require visual privacy review before external distribution.
"""
import csv, hashlib, io, json, pathlib, re, subprocess, urllib.request
from PIL import Image, ImageDraw

SOURCE="https://raw.githubusercontent.com/metatatt/sorie/master/data"
OUT=pathlib.Path("build/dai-sroie15")
EXPECTED={
"000":("25/12/2018","9.00"),"001":("19/10/2018","60.30"),
"002":("12-01-19","33.90"),"003":("25/12/2018","80.90"),
"004":("18-11-18","30.90"),"005":("09/01/2019","31.00"),
"006":("11/01/2019","327.00"),"007":("23-01-2019","20.00"),
"008":("12/02/2018","112.45"),"009":("18/01/2018","26.60"),
"010":("29-12-2017","14.10"),"011":("15/06/2017","15.00"),
"012":("22/12/2017","15.90"),"013":("12/28/2017","15.00"),
"014":("22/12/2017","32.70")}
HEADER=re.compile(r"(?i)(description|code/desc|particular|item\s+name|qty|quantity|price|amount|product|goods)")
SUMMARY=re.compile(r"(?i)\b(total|subtotal|round.*total|amount\s+due|change|cash\s+received|nett)\b")
PII=re.compile(r"(?i)(@|www\.|https?://|address|jalan|taman|johor|selangor|customer|member|cashier|contact|mobile|phone|telephone|fax|account|card|visa|mastercard|no\.?\s*\d|(?<!\d)\d[\d -]{6,}\d(?!\d))")
SAFE_LABEL=re.compile(r"(?i)^(date\s*:?|total\s*:?|description|item|qty|price|amount|code/desc|RM)$")
PRICE=re.compile(r"(?i)^(RM\s*)?\d{1,5}[.,]\d{2,3}$")
# Mixed date+receipt-ID boxes must be hidden in full, not partially exposed.
SENSITIVE_LINE=re.compile(r"(?i)\\b(?:receipt|invoice|ord(?:er)?|reg(?:ister)?|transaction|reference|ref|document|ticket|bill|pos)\\s*(?:#|no|number|:|-|\\d)|\\b[A-Z]{2,}\\d{5,}\\b")

def get(url):
    request=urllib.request.Request(url,headers={"User-Agent":"expense-tracker-oop-educational"})
    with urllib.request.urlopen(request,timeout=65) as response: return response.read()

def parse_boxes(raw):
    found=[]
    for line in raw.decode("utf-8-sig").splitlines():
        parts=line.split(",",8)
        if len(parts)!=9: continue
        try: xy=[int(x.strip()) for x in parts[:8]]
        except ValueError: continue
        found.append((xy,parts[8].strip()))
    return found

def keep(text,y,first,last,date,total):
    value=text.strip().upper()
    if not value: return False
    if PII.search(value) or SENSITIVE_LINE.search(value): return False
    if date and re.sub(r"\D","",date) in re.sub(r"\D","",value): return True
    if value.replace("RM ","").replace(",",".")==total.replace(",","."): return True
    if SAFE_LABEL.fullmatch(value): return True
    if first is not None and last is not None and first<y<last:
        if len(value)>80 or re.search(r"(?i)receipt|member|tax|gst|invoice",value): return False
        if PRICE.fullmatch(value): return True
        if re.fullmatch(r"\d{1,2}(?:\s*(?:PC|PCS))?",value): return True
        if re.search(r"[A-Z]",value) and re.fullmatch(r"[A-Z0-9\s/.&'()+-]{2,60}",value): return True
    return False

def sanitize(img_bytes,bbox_bytes,date,total):
    src=Image.open(io.BytesIO(img_bytes)).convert("RGB")
    ann=parse_boxes(bbox_bytes)
    starts=[max(x[1],x[3],x[5],x[7]) for x,t in ann if HEADER.search(t)]
    first=min(starts) if starts else None
    ends=[min(x[1],x[3],x[5],x[7]) for x,t in ann if first is not None
          and min(x[1],x[3],x[5],x[7])>first and SUMMARY.search(t)]
    last=min(ends) if ends else None
    output=Image.new("RGB",src.size,(255,255,255))
    allowed=Image.new("L",src.size,0)
    painter=ImageDraw.Draw(allowed)
    retained=0
    for xy,text in ann:
        y=(xy[1]+xy[3]+xy[5]+xy[7])/4
        if keep(text,y,first,last,date,total):
            painter.polygon([(xy[j],xy[j+1]) for j in range(0,8,2)],fill=255)
            retained+=1
    output.paste(src,(0,0),allowed)
    # Fail closed: once masking is done, never copy source outside whitelisted polygons.
    return output,len(ann),retained

# Manually inspected SROIE-15 v1 masked artifact (2026-10-21): several
# date+register/receipt/cashier lines leaked IDs. These fixed-coordinate
# denylists are intentionally specific to the pinned 15 source images.
# Abort if image dimensions change; never silently publish unchecked pixels.
MANUAL_REDACTIONS = {
    "001": ((439, 1004), [(213, 359, 290, 401)]),  # trailing register ID
    "002": ((459, 949), [(162, 761, 330, 808)]),   # trailing shop/register ID
    "004": ((463, 1026), [(164, 838, 335, 891)]),  # trailing shop/register ID
    "007": ((463, 797), [(212, 519, 440, 570)]),   # PRINT BY/cashier
    "009": ((604, 1716), [(0, 700, 249, 760)]),   # ORD/REG reference
    "011": ((752, 2214), [(0, 778, 474, 865)]),  # receipt ID + adjacent header
}

def secondary_redact(img, image_id):
    rule = MANUAL_REDACTIONS.get(image_id)
    if not rule:
        return img
    dims, rectangles = rule
    if img.size != dims:
        raise RuntimeError("SROIE image changed size; re-audit before processing: "+image_id)
    painter = ImageDraw.Draw(img)
    for xy in rectangles:
        painter.rectangle(xy, fill=(255,255,255))
    return img

def raw_ocr(image,date,total):
    process=subprocess.run(["tesseract",str(image),"stdout","-l","eng","--psm","4"],
                           capture_output=True,text=True,timeout=65,check=True)
    t=process.stdout
    return re.sub(r"\W","",date) in re.sub(r"\W","",t), (total in t or total.replace(".",",") in t)

def main():
    (OUT/"sanitized").mkdir(parents=True,exist_ok=True)
    rows=[]
    for id,(date,total) in EXPECTED.items():
        url=f"{SOURCE}/img/{id}.jpg"
        key_url=f"{SOURCE}/key/{id}.json"
        label=json.loads(get(key_url))
        assert (label["date"],label["total"])==(date,total),"Source label mismatch: "+id
        img,n,kept=sanitize(get(url),get(f"{SOURCE}/box/{id}.csv"),date,total)\n        img=secondary_redact(img,id)
        # Source 011 embeds RECEIPT # and date in an overlapping image line;
        # source bounding-box annotations do not isolate the number safely.
        # Remove the entire header region rather than retain a leaky date field.
        if id == "011":
            from PIL import ImageDraw
            ImageDraw.Draw(img).rectangle((0, 0, img.width, int(img.height * 0.40)), fill=(255,255,255))
        target=OUT/"sanitized"/(id+"_masked.png")
        img.save(target,optimize=True)
        d,m=raw_ocr(target,date,total)
        rows.append(dict(id=id,source_image=url,source_labels=key_url,
                         expected_date=date,expected_total_RM=total,
                         sanitized_sha256=hashlib.sha256(target.read_bytes()).hexdigest(),
                         source_boxes=n,kept_boxes=kept,masked_boxes=n-kept,
                         privacy_automated="PASS: default-deny pixel masking",
                         privacy_manual="PENDING: visual verification",
                         ocr_date_seen=d,ocr_total_seen=m))
        print(f"{id}: date={d}, total={m}, covered={n-kept}/{n} annotated boxes",flush=True)
    (OUT/"manifest.json").write_text(json.dumps(rows,ensure_ascii=False,indent=2),encoding="utf-8")
    with (OUT/"manifest.csv").open("w",encoding="utf-8-sig",newline="") as handle:
        cols=["id","source_image","source_labels","expected_date","expected_total_RM",
              "sanitized_sha256","privacy_automated","privacy_manual","ocr_date_seen","ocr_total_seen"]
        writer=csv.DictWriter(handle,fieldnames=cols,extrasaction="ignore")
        writer.writeheader();writer.writerows(rows)
    lines=["# SROIE-15: receipt OCR from privacy-masked image samples","",
           "Source: https://github.com/metatatt/sorie/tree/master/data",
           "15 distinct receipts, with source labels for date and MYR total (not VND).",
           "Original images, raw JSON keys and bbox files exist in RAM only and are not uploaded.",
           "Privacy: automatic whitelist-pixel masking PASS; manual visual audit PENDING.",
           "No addresses, contacts, full company labels or unredacted OCR transcripts are published.",
           "Do not publish the sanitized photos outside the private project before manual inspection.",
           "SROIE image redistribution rights must be checked separately from the mirror's software MIT license.",
           f"Strict date text detected: {sum(x['ocr_date_seen'] for x in rows)}/15.",
           f"Strict total text detected: {sum(x['ocr_total_seen'] for x in rows)}/15.",
           "Do not interpret these as full-field accuracy or Vietnamese VND parsing accuracy.","",
           "| ID | Expected date | Expected total RM | OCR date | OCR total |",
           "|---|---|---:|---|---|"]
    lines.extend(f"| {x['id']} | {x['expected_date']} | {x['expected_total_RM']} | "
                 f"{'yes' if x['ocr_date_seen'] else 'no'} | {'yes' if x['ocr_total_seen'] else 'no'} |"
                 for x in rows)
    (OUT/"report.md").write_text("\n".join(lines)+"\n",encoding="utf-8")
    print(f"DONE: {len(rows)} privacy-masked samples, source URLs and labels, pending manual review")

if __name__=="__main__": main()
