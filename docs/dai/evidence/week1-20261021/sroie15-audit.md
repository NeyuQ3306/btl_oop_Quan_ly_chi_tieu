# SROIE-15 final manual review — 2026-10-21

## Provenance
- Private repo branch: `feat/dai-ocr-week1`.
- Workflow: https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/39555293324 — PASS.
- **Artifact source SHA**: `8b75ed1526a98e692074e821efbf316ceb82ad5b`.
- Artifact ID: `12325266541`, name `dai-sroie15-masked-PENDING-manual-privacy-review`.
- Sources: 15 distinct ICDAR SROIE 2019 receipts (Malaysia, **RM**), IDs 000–014; exact source URLs, expected date/total and hash in `sroie15-manifest-reviewed.csv`.

## Verification
- Inspected actual extracted artifact: **15 of 15 PNG**, no raw original receipt image in audit package.
- SHA256 computed for each PNG and compared against the workflow `manifest.json`: **15/15 identical**.
- Date string detected in OCR of masked images: **8/15** (not found: 002, 004, 007, 008, 010, 011, 014).
- RM total string detected in OCR of masked images: **11/15** (not found: 004, 008, 010, 013).
- Previous **13/15 dates** was a different, less-masked artifact; do not mix historical metrics.

## Privacy visual review
All 15 images viewed, with individual/full-resolution rechecks of the prior high-risk IDs **001, 002, 004, 007, 009, 011**. No previously observed obvious transaction/register/cashier IDs were visible after masking. This is a **visual review**, not a guarantee that small characters or every identifier are impossible to recover. Avoid externally publishing source or masked images until rights and privacy have been independently assessed.

The workflow-created manifest had `privacy_manual=PENDING` before the separate inspection. This review adds an audit annotation, **not a retroactive modification of the original artifact**. Source images remain in the artifact, not this Git tree. Redistribution rights for SROIE images are not established by a mirror repository's software license.

## Handoff status
Text results and hash table: checked. Workflow run: PASS. Images: reviewed only, **not uploaded to repo**. Quyền/Trung must approve actual week-1 acceptance.
