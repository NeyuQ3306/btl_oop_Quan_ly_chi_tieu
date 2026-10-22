# Verified laptop environments (extracted from user-supplied logs)
Date: 2026-10-21.
Origin: uploaded `Dai-Week1-Evidence(1).zip`; sanitized excerpts below, not a verbatim copy of every environment line.

- Shared integration Git SHA in all three environment logs: `6337fd7272bcc9ff202ec7e1a8c4f32cc39314f1`.
- OS reported: Microsoft Windows 10.0.26200.9711 (UI runner); Windows NT 10.0.26200.0 (local OCR script).
- JDK: Temurin 21.0.12.1, `javac 21.0.12.1`.
- JavaFX: 21.0.2 (runtime 21.0.2+5).
- Tesseract: 5.5.3.20260724, with `eng` and `vie` among 161 installed languages.
- OCR local script: `PRIVATE_IMAGES_TESTED=1`.
- `git status --porcelain` showed `?? src/.cph/` (untracked IDE cache). Tracked-source clean checks passed; the cache was **not** deleted.
- Compiler emitted only the usual note that some source files use/depend on deprecated APIs; both compile stages continued successfully.
- Log verification is based on uploaded artifacts and matching screenshots; not an independent forensic audit of the laptop.

## SHA-256 of source material (kept by Đại, not committed)
- Original uploaded `Dai-Week1-Evidence(1).zip`: `e9500a35aeb34cbacca98c7491a2dd2dbcd6dfce3adac55fa3de7abfc8306dfb`.
- Filtered text-only `Dai_Week1_Logs_DaKiemTra.zip`: `ed2f29ce3874647e4f844c9cb2a03b524d6009272efd13c1d081ac7b33580749`.
- Original `01-trung-windows-21660-25015/ui-log.txt`: `7f1ba7f03ec68894702f0e58dae8df093ffe2dbc1e8daf4e1b20efc5de0435f6`.
- Original `02-quyen-contract-1439-30957/contract-log.txt`: `13d76de46a71d64f50cd6c9a01de559a85f75d4e074e901f819c55bf097362d1`.
- Original `03-dai-ocr-local/test-results.txt`: `8a649d66d7a2b83e05c1ca9558be849cf37571cb1543069aeccc28d420cc7343`.

The source files contain Windows/IDE metadata, so the repository stores concise environment facts only. Full logs can be furnished privately to the team on request.
