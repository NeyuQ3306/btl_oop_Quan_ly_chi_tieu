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

## Manual acceptance — 21/10/2026, Trung's Windows laptop

Tested application commit: `6337fd7272bcc9ff202ec7e1a8c4f32cc39314f1`, launched from the week-1 acceptance worktree with `run-team.cmd`. This session is separate from the earlier 722903e screenshots.

| Check | Observed result / source |
|---|---|
| Save three sample items in two categories | PASS: history increased from 4 to 7 rows; new items 40,000 Food + 25,000 Food + 30,000 Education. [Original screenshot](manual-20261021/history-saved.png) |
| Reject mismatched receipt total | PASS, explicitly confirmed by Trung in conversation: total 95,001 VND was blocked before saving the correct 95,000 VND. No rejection-dialog screenshot supplied for this session. |
| History after closing and reopening the application | PASS: 7 rows, total 202,345 VND. Trung explicitly confirmed this screenshot was after restart. [Original screenshot](manual-20261021/history-reopened.png) |
| Financial report | PASS: 7 transactions; Food 142,345 VND, Education 60,000 VND, total 202,345 VND. [Original screenshot](manual-20261021/report.png) |

The existing 12,345 VND manual-entry row remained present. This session demonstrates persistence of that row; it does not separately document creating a fresh manual-entry row at 6337fd7.

Trung's sample-receipt save, total validation, history, report and restart checks above are complete. Combined with the automated Windows results retained here, these are the evidence for Trung's week-1 handoff. Group-wide acceptance, other members' laptop/OCR evidence and merge remain the coordinator's responsibility. Real-image OCR through the GUI is outside this week-1 manual session.
