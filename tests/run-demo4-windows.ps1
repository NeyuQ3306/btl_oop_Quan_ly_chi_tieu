param([string]$Photos = 'build/demo4/photos', [switch]$TesseractOnly, [switch]$RequireMultiline)
$ErrorActionPreference = 'Stop'
if ($RequireMultiline -and $TesseractOnly) { throw 'The final multiline demo requires supplemental OCR.' }
Set-Location (Join-Path $PSScriptRoot '..')
$expected = @('00002140.jpg','00002906.jpg','00003116.jpg','00005659.jpg')
$actual = @(Get-ChildItem $Photos -File | Where-Object {$_.Extension -match '^\.(jpg|jpeg|png|bmp|tif|tiff)$'} | Sort-Object Name | ForEach-Object {$_.Name})
if (($actual -join ',') -ne ($expected -join ',')) { throw 'Expected exactly the four fixed demo photos. Run prepare-demo4.py first.' }
$manifest = Get-Content tests/fixtures/receiptvqa-12/manifest.json -Raw | ConvertFrom-Json
foreach ($name in $expected) {
    $row = $manifest.receipts | Where-Object {$_.image -eq $name}
    if ((Get-FileHash (Join-Path $Photos $name) -Algorithm SHA256).Hash.ToLower() -ne $row.sha256) { throw "Photo hash mismatch: $name" }
    if ((Get-FileHash (Join-Path $Photos "$name.expected.properties") -Algorithm SHA256).Hash.ToLower() -ne $row.expected_sha256) { throw "Answer hash mismatch: $name" }
}
if ($env:TESSERACT_PSM) { throw 'Clear TESSERACT_PSM to measure the demo automatic mode.' }
if ($TesseractOnly) { Remove-Item Env:RECEIPT_OCR_PYTHON -ErrorAction SilentlyContinue }
else {
    $env:RECEIPT_OCR_PYTHON = (Resolve-Path '.venv-ocr/Scripts/python.exe').Path
    foreach ($model in @('PP-OCRv5_mobile_det','latin_PP-OCRv5_mobile_rec')) {
        foreach ($file in @('inference.json','inference.pdiparams','inference.yml')) {
            if (!(Test-Path "runtime/receipt-ocr-models/$model/$file")) { throw "Missing model: $model/$file; run setup before demo." }
        }
    }
    if ($RequireMultiline) {
        $ready = @(& $env:RECEIPT_OCR_PYTHON tools/receipt_ocr.py --check --models runtime/receipt-ocr-models)
        if ($LASTEXITCODE -ne 0 -or 'RECEIPT_OCR_READY_V1' -notin $ready) { throw 'Supplemental engine cannot load verified models.' }
    }
}
if (!$env:JAVA_HOME -or !$env:JAVAFX_LIB) { throw 'Set JAVA_HOME (JDK 21) and JAVAFX_LIB first, as for run-team.cmd.' }
$out = Join-Path 'build' ('demo4-measure-' + (Get-Date -Format 'yyyyMMdd-HHmmss') + '-' + [guid]::NewGuid().ToString('N').Substring(0,6))
New-Item -ItemType Directory $out | Out-Null
$classes = Join-Path $out 'classes'
$java = Join-Path $env:JAVA_HOME 'bin/java.exe'
$javac = Join-Path $env:JAVA_HOME 'bin/javac.exe'
$sourceList = Join-Path $out 'sources.txt'
[System.IO.File]::WriteAllLines((Join-Path (Get-Location) $sourceList), [string[]]@(Get-ChildItem src,tests -Filter '*.java' -File | ForEach-Object {'"'+$_.FullName.Replace('\','/')+'"'}), (New-Object System.Text.UTF8Encoding($false)))
& $javac -encoding UTF-8 --module-path $env:JAVAFX_LIB --add-modules javafx.controls,javafx.swing -d $classes "@$sourceList"
if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
@("utc=$([DateTime]::UtcNow.ToString('o'))", "computer=$env:COMPUTERNAME", "os=$([Environment]::OSVersion)", "supplemental=$(!$TesseractOnly)", "python=$env:RECEIPT_OCR_PYTHON") | Set-Content -Encoding utf8 (Join-Path $out 'environment.txt')
git rev-parse HEAD | Add-Content (Join-Path $out 'environment.txt')
git status --porcelain | Add-Content (Join-Path $out 'environment.txt')
& $java -version 2>&1 | Add-Content (Join-Path $out 'environment.txt')
& $java -cp $classes DaiOcrBatchReport $Photos (Join-Path $out 'results')
if ($LASTEXITCODE -ne 0) { throw 'Measurement incomplete; do not use partial results' }
Get-Content (Join-Path $out 'results/timings.csv')
Get-Content (Join-Path $out 'results/accuracy.csv')
if ($RequireMultiline) {
    & $env:RECEIPT_OCR_PYTHON tests/check-demo-numerics.py (Join-Path $out 'results')
    if ($LASTEXITCODE -ne 0) { throw "Multiline numeric gate failed. Keep evidence in $out; do not claim demo acceptance." }
}
Write-Host "Evidence: $out. Timing is native OCR extraction on THIS machine, not UI/manual correction time."
