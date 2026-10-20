# Trung — Windows shared acceptance, 20/10/2026

Tested commit: `722903e87c7de8dee5cf4e1923cc80cf5e36034c`.
Tester: Phan Trọng Trung, own Windows laptop. Logs supplied as Trung-week1-logs.zip; text files retained from the archive, without compiled classes or generated test data.

Environment: Windows 10.0.26200.9711, Temurin JDK/javac 21.0.12, JavaFX 21.0.12. Working tree clean in environment log.
- [x] 156 UI/data/regression assertions.
- [x] Separate JVM restart: 10 rows, 307530.50 VND.
- [x] 38 Windows OCR assertions.
- [x] OCR shared model contract.
- [x] 16 OCR → UI → CSV contract checks.
Total: 210 numbered assertions, plus model contract and restart check. Compilation contains deprecated API notes, no compilation failure.

## Manual checklist

User performed the following steps on the same acceptance worktree and supplied screenshots:
- [x] Manual entry 12345 VND, Food; user confirmed retained after reopening.
- [x] Receipt sample: line amounts 40000 + 25000 + 30000 = 95000 VND. Total 95001 produces mismatch warning and blocks confirmation ([image](mismatch-blocked.png)).
- [x] Correct total to 95000; Bánh mì category Food; save once. History shows exactly 4 rows totaling 107345 VND ([image](history-saved.png)).
- [x] Report: Food 77345, Education 30000, total 107345 VND ([image](report.png)).
- [x] Following instructions to close and relaunch, user supplied history with the same 4 rows and total ([image](history-reopened.png)).
These observations show no duplicate addition during this save/reopen flow; they do not establish deduplication of unrelated newly imported receipts.

## Version limitation and remaining handoff

The coordinator's newer target is `6337fd7272bcc9ff202ec7e1a8c4f32cc39314f1`, 12 commits after the tested commit, including OCR source and test changes. This evidence does NOT certify that target. Run the shared suite on that target and retain its new logs. PR #1 and PR #5 still need actual independent review; this checklist is not an approval. No real-image OCR accuracy claim is made here.
