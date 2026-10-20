#!/usr/bin/env python3
"""Download 5 public SROIE scans + labels, run real OCR and compare fields.

Do not use these Malaysian RM amounts as VND accuracy evidence.
"""
import json
import pathlib
import re
import subprocess
import unicodedata
import urllib.request

ROOT = pathlib.Path("build/ocr-benchmark")
ROOT.mkdir(parents=True, exist_ok=True)
BASE = "https://raw.githubusercontent.com/metatatt/sorie/master/data/"
IDS = ["000", "001", "002", "003", "004"]

def norm(s):
    return re.sub(r"[^a-z0-9]", "", unicodedata.normalize("NFKD", s).lower())

def download(name, url):
    with urllib.request.urlopen(url, timeout=45) as r:
        payload = r.read()
    name.write_bytes(payload)

rows = []
for key in IDS:
    image = ROOT / (key + ".jpg")
    labels = ROOT / (key + ".json")
    download(image, BASE + "img/" + key + ".jpg")
    download(labels, BASE + "key/" + key + ".json")
    expected = json.loads(labels.read_text())
    ocr = subprocess.run(["tesseract", str(image), "stdout", "-l", "eng", "--psm", "6"],
                         capture_output=True, text=True, timeout=60, check=True).stdout
    (ROOT / (key + ".ocr.txt")).write_text(ocr)
    java = subprocess.run(["java", "-cp", "build", "ReceiptOcrBenchmark", str(image)],
                          capture_output=True, text=True, timeout=60, check=True)
    line = next((s for s in java.stdout.splitlines() if s.startswith("RESULT\t")), None)
    if line is None:
        raise RuntimeError("Java did not produce a result for " + key + ": " + java.stdout + java.stderr)
    _, merchant, date, total, count, warnings = line.split("\t")
    company_tokens = [norm(t) for t in expected["company"].split() if len(norm(t)) >= 3]
    matched = sum(1 for t in company_tokens if t in norm(ocr))
    company_token_recall = matched / len(company_tokens) if company_tokens else 0
    date_visible = norm(expected["date"]) in norm(ocr)
    # RM decimal receipts: raw OCR decimal detection, not VND parse accuracy.
    total_visible = expected["total"] in ocr or expected["total"].replace(".", ",") in ocr
    rows.append(dict(id=key, company_token_recall=round(company_token_recall, 3),
                     date_in_ocr=date_visible, total_in_ocr=total_visible,
                     parsed_merchant=merchant, parsed_date=None if date == 'null' else date,
                     parsed_total_vnd=None if total == 'null' else int(total),
                     parsed_items=int(count), warnings=int(warnings), expected=expected))
    print(f'{key}: company token recall {company_token_recall:.0%}, OCR date {date_visible}, OCR total {total_visible}; Java date={date or "-"} totalVnd={total}, items={count}', flush=True)

(ROOT / "results.json").write_text(json.dumps(rows, ensure_ascii=False, indent=2))
md = ["# Đánh giá OCR bằng 5 ảnh hóa đơn SROIE thực tế", "",
      "Nguồn: https://github.com/metatatt/sorie/tree/master/data (000–004); ảnh quét hóa đơn Malaysia, không phải hóa đơn Việt Nam.",
      "Bộ dữ liệu SROIE có làm mờ một số thông tin nhạy cảm; không commit ảnh vào repo.",
      "Đánh giá trên GitHub Actions, Tesseract eng (--psm 6) và Java TesseractReceiptExtractor (vie+eng).",
      "Cột company = tỷ lệ từ >=3 ký tự trong tên công ty xuất hiện trong OCR sau chuẩn hóa.",
      "Ngày/tổng OCR = chuỗi đáp án xuất hiện trực tiếp trong text; phép đo nghiêm ngặt, chưa tính biến thể OCR.",
      "Tổng VND do Java xuất ra **không tương đương** tổng tiền RM có phần thập phân.",
      "", "| Ảnh | Company token recall | Ngày có trong OCR | Tổng có trong OCR | Java ngày | Java VND | Số món |",
      "|---|---:|---|---|---|---:|---:|"]
for r in rows:
    md.append(f"| {r['id']} | {r['company_token_recall']:.0%} | {'Có' if r['date_in_ocr'] else 'Không'} | {'Có' if r['total_in_ocr'] else 'Không'} | {r['parsed_date'] or 'Thiếu'} | {r['parsed_total_vnd'] if r['parsed_total_vnd'] is not None else 'Thiếu (null)'} | {r['parsed_items']} |")
md += ["", "## Tổng kết",
       f"- Có ngày trong OCR: {sum(r['date_in_ocr'] for r in rows)}/5.",
       f"- Có tổng tiền trong OCR: {sum(r['total_in_ocr'] for r in rows)}/5.",
       f"- Trung bình recall từ khóa cửa hàng: {sum(r['company_token_recall'] for r in rows)/5:.1%}.",
       "- Không thể coi các số này là độ chính xác hoàn chỉnh trên hóa đơn Việt Nam.",
       "- Ảnh, text OCR và JSON chi tiết được lưu trong artifact riêng của lần chạy CI (không commit dữ liệu ảnh).",
       "- Cần bổ sung 5 ảnh hóa đơn Việt Nam đã che thông tin riêng và đối chiếu thủ công trước khi nghiệm thu chính thức."]
(ROOT / "report.md").write_text("\n".join(md) + "\n")
print("\n".join(md), flush=True)
