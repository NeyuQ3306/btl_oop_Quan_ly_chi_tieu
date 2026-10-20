# Trung — Windows acceptance at 6337fd7

Tester: Phan Trọng Trung. Actual laptop run, 20/10/2026 21:10:49 local time.
Tested commit: `6337fd7272bcc9ff202ec7e1a8c4f32cc39314f1` (PR #5 head when checked).
Original logs supplied in Trung-week1-6337fd7-logs.zip. Retained environment, compile, test logs and root source list from both evidence folders; generated classes/data omitted.

Environment: Windows 10.0.26200.9711; Temurin JDK/javac 21.0.12; JavaFX 21.0.12. Environment log records clean working tree.

| Check | Result |
|---|---|
| UI, data and regression suite | PASS 156 assertions |
| Separate JVM restart | PASS 10 rows, 307530.50 VND |
| OCR unit tests on Windows | PASS 38 assertions |
| Shared OCR model contract | PASS |
| Receipt layout tests | PASS 23 assertions |
| User-photo text regression tests | PASS 30 assertions |
| Category tests | PASS 20 assertions |
| OCR → UI → CSV contract | PASS 16 checks |

Total: **283 numbered checks**, plus model contract and JVM restart. Compiler reports deprecated API notes only. Both evidence folders are retained below.

Manual UI screenshots/checklist are in [the earlier acceptance record](../windows-shared-20261020/README.md) and were performed at **722903e**, not this newer commit. Do not relabel those screenshots as a manual run of 6337fd7. These Java tests do not prove real-image OCR accuracy. Review/approval of PR #1 and PR #5 remains separate from these test results.
