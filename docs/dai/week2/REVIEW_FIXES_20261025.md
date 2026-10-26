# Follow-up to Trung and Quyền review — 2026-10-25

Based on integration head 5f270456e509b5cb250bf2d7d0d5fc11241a7c95 (common code 34f0088261446b8eb64501ace62e4bf2741f9584). This follow-up targets the integration branch; it does not certify completion of week 2.

## Implemented

- Receipt 00003116: metadata before a recognized item table is no longer parsed as purchases. Recognize Mặt hàng / SL / Số tiền headers, SPT contact metadata and trailing table borders. Preserve receipts without table headers and legitimate high prices; do not guess OCR digits.
- Recompute the historical item-total mismatch warning from the currently edited values. Hide only that warning when totals match, preserve all other warnings, restore it on renewed mismatch, and exclude stale mismatch from a validated saved snapshot.
- Seven parser regression assertions and four UI assertions added. UI exercises mismatch → correction and preservation of unrelated warnings.

## Measured results

Same 12 images / 19 expected items as the prior report, Linux Tesseract 5.3.4 with vie+eng, JDK 21.0.12. After tuning, this is a development/regression set, NOT an untouched holdout. Original visually transcribed answers are unchanged.

| Measure | Before | After |
|---|---:|---:|
| Merchant correct | 3/12 | 3/12 |
| Date correct | 8/12 | 8/12 |
| Total correct | 4/12 | 4/12 |
| Exact item rows | 0/19 | 1/19 |
| Field corrections | 54 | 49 |
| Rows to add | 8 | 9 |
| Rows to delete | 4 | 2 |

00003116 now has correct merchant/date/total and the exact single item Bánh tráng trộn, quantity 1, amount 15000. Other receipts still have material OCR errors; removing a spurious metadata row can increase rows-to-add. These results do not establish production OCR accuracy.

Linux verification: all Java sources/tests compile; parser week-2 suite passes 36 assertions; full Trung headless UI runner passes including 28 week-2 UI checks. Detailed run output and twelve-row accuracy CSV are in evidence/review-fixes-20261025. Windows integration is configured at save delays 800/2500 ms, with a separate actual-image measurement on the 800 ms job. Automated Windows runners are not two physical laptops.

## External answer cross-check

Downloaded the official ReceiptVQA author annotations (train/dev/test CSVs) from the dataset linked by https://github.com/phong-lt/LiGT_VQA (CC BY-NC-SA 4.0). All twelve image IDs have QA entries. These independently authored QAs corroborate selected fields, including 00003116 merchant, item name and price 15000; 00005659 quantity 6 and amount 26400; 00002546 total 8900; 00004895 total 63000; 00002140 total 23000. QA coverage does not constitute complete independent verification of all 19 item tuples. The author QA for 00003116 transcribes the year as 1022; the visual answer and OCR use 2022. Keep this discrepancy visible; do not silently replace the answer or claim unanimous agreement.

## Still required for final week-2 acceptance

- Independent reviewer verification of the complete expected-answer set, with discrepancy resolution.
- Two actual laptops on the same final integration commit, including DPI, restart/persistence and screenshot evidence requested by Trung/Quyền.
- Maintainer integration of this PR and updated common SHA, followed by final acceptance review. No main merge is performed here.
