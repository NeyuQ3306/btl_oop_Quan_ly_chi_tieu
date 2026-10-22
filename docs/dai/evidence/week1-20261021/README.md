# Week 1 — Văn Đại: OCR evidence (2026-10-21)

**Status: OCR source + Windows checks delivered; awaiting Quyền/Trung sign-off.** This directory records verified evidence, not a declaration that the entire team's v0.1 has been accepted.

## 1. Personal Windows laptop: common integration commit
- Commit under test: `6337fd7272bcc9ff202ec7e1a8c4f32cc39314f1` (PR #5 integration SHA at testing time; **not** this PR #4 branch's HEAD).
- JDK Temurin 21.0.12.1 / JavaFX 21.0.2 / Tesseract 5.5.3 (`vie` and `eng`).
- `trung-ui-log.txt`: **156 UI/data assertions PASS**, JVM restart reads 10 rows / 307530.50 VND.
- `quyen-contract-log.txt`: **38 OCR + 23 layout + 30 parser fixture + 20 category + 16 OCR→UI→CSV = 127 checks PASS**, plus model contract.
- Total: **283 assertions PASS** + model contract + JVM restart.
- `dai-ocr-photo-log.txt`: real-image OCR CLI run on personal Windows laptop. **Date 2015-11-04 correct; total null and only 1 item against sample image with 435000 VND / 6 items**. Two warnings; script execution PASS **does not imply recognition accuracy PASS**.
- `windows-environment-summary.md` includes relevant software versions, SHA-256 of original user-supplied ZIP and log files, and note about `?? src/.cph/` untracked IDE output.
- Log files here are transcribed from the uploaded original. Source images, personal data, ZIP and compiled `.class` are not committed.

## 2. SROIE-15 dataset (Malaysian receipts, RM)
- New CI workflow [PASS](https://github.com/NeyuQ3306/expense-tracker-oop/actions/runs/39555293324), full OCR branch commit `8b75ed1526a98e692074e821efbf316ceb82ad5b`, artifact ID `12325266541`.
- Audited 15/15 privacy-masked images, verified 15/15 SHA256, source/date/RM label manifest. See `sroie15-audit.md` and `sroie15-manifest-reviewed.csv`.
- Strict raw OCR substring detection: **8/15 dates**, **11/15 RM totals**. These are **not** Java parser accuracy and **not** VND results.
- Six formerly problematic sample IDs 001, 002, 004, 007, 009, 011 were checked after additional pixel masking. No *obvious* former identifier observed; privacy is not guaranteed. Dataset license/redistribution permission remains unverified.
- Original masked PNGs stay in private GitHub Actions artifact; **no image blobs or ZIPs are committed here**. Do not publicly redistribute.

## Pending acceptance
1. Quyền and Trung review this evidence and PR #4, decide whether sign-off conditions are met.
2. OCR text/layout robustness and GUI photo-picker integration belong to week 2–3.
3. Do not merge without team's chosen integration plan; PR #4 remains draft until reviewers decide.

[PR #4](https://github.com/NeyuQ3306/expense-tracker-oop/pull/4) · [PR #5](https://github.com/NeyuQ3306/expense-tracker-oop/pull/5)

## Supplement — 22/10/2026

[Full original environment/compile/result logs and reconciliation](../week1-20261022/README.md) are now supplied. Seven logs are byte-identical to the uploaded ZIP; one environment log redacts only its absolute Tesseract installation path. The merchant/item demo comparison remains incomplete pending the original receipt image and detailed Java output. No new application test run or final team acceptance is claimed.
