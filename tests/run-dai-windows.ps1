<#
Windows-only OCR verification for Dai. Run from any directory:
  powershell -ExecutionPolicy Bypass -File .\tests\run-dai-windows.ps1
  powershell -ExecutionPolicy Bypass -File .\tests\run-dai-windows.ps1 -PhotoFolder .\private-photos
No source files are modified and no private images or OCR text are uploaded.
#>
param([string] $PhotoFolder = "")
Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"
$root = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$build = Join-Path $root "build\dai-windows"
$classes = Join-Path $build "classes"
New-Item -ItemType Directory -Force -Path $build,$classes | Out-Null
$envLog = Join-Path $build "environment.txt"
$testLog = Join-Path $build "test-results.txt"
"Windows OCR acceptance attempt $(Get-Date -Format 'yyyy-MM-ddTHH:mm:ssK')" | Set-Content -Encoding UTF8 $envLog
"New isolated test run" | Set-Content -Encoding UTF8 $testLog
Push-Location $root
try {
    $sha = (& git rev-parse HEAD).Trim()
    if ($LASTEXITCODE -ne 0) { throw "Không tìm thấy commit Git hiện tại." }
    $tracked = @(& git status --porcelain --untracked-files=no)
    if ($tracked.Count -gt 0 -and ($tracked -join "").Trim().Length -gt 0) {
        throw "Working tree có thay đổi tracked; hãy commit/stash rồi thử để ghi SHA tái lập được."
    }
    "GIT_FULL_SHA=$sha" | Add-Content -Encoding UTF8 $envLog
    "OS=$([System.Environment]::OSVersion.VersionString)" | Add-Content -Encoding UTF8 $envLog
    "JDK:" | Add-Content $envLog
    (& java -version 2>&1 | Out-String) | Add-Content -Encoding UTF8 $envLog
    if ($LASTEXITCODE -ne 0) { throw "java không chạy được. Cài JDK21 và JAVA_HOME." }
    (& javac -version 2>&1 | Out-String) | Add-Content -Encoding UTF8 $envLog
    if ($LASTEXITCODE -ne 0) { throw "javac không chạy được. Cài JDK21, không chỉ JRE." }
    $tesseract = "tesseract"
    if ($env:TESSERACT_CMD) { $tesseract = $env:TESSERACT_CMD }
    if (-not (Get-Command $tesseract -ErrorAction SilentlyContinue)) {
        throw "Chưa tìm thấy Tesseract. Cài phần mềm, thêm PATH hoặc đặt TESSERACT_CMD."
    }
    "TESSERACT:" | Add-Content $envLog
    (& $tesseract --version 2>&1 | Out-String) | Add-Content -Encoding UTF8 $envLog
    $langs = (& $tesseract --list-langs 2>&1 | Out-String)
    $langs | Add-Content -Encoding UTF8 $envLog
    if ($langs -notmatch "(?m)^\s*eng\s*$" -or $langs -notmatch "(?m)^\s*vie\s*$") {
        throw "Tesseract thiếu eng/vie.traineddata; xem environment.txt."
    }
    $files = @(
        "src/ReceiptDraft.java","src/ReceiptItemDraft.java","src/ReceiptExtractor.java",
        "src/KeywordClassifier.java","src/MockReceiptExtractor.java",
        "src/ReceiptTextParser.java","src/TesseractReceiptExtractor.java",
        "tests/ReceiptOcrWeek1Test.java","tests/OcrContractCompileTest.java",
        "tests/ReceiptOcrLayoutTest.java","tests/ReceiptOcrPhotoTest.java",
        "tests/ReceiptOcrCategoryTest.java","tests/DaiOcrSummary.java"
    )
    (& javac -encoding UTF-8 -d $classes $files 2>&1 | Out-String) | Add-Content -Encoding UTF8 $testLog
    if ($LASTEXITCODE -ne 0) { throw "Biên dịch Java thất bại, xem test-results.txt" }
    foreach ($test in @("ReceiptOcrWeek1Test","OcrContractCompileTest",
                        "ReceiptOcrLayoutTest","ReceiptOcrPhotoTest","ReceiptOcrCategoryTest")) {
        ("TEST " + $test) | Add-Content -Encoding UTF8 $testLog
        (& java -cp $classes $test 2>&1 | Out-String) | Add-Content -Encoding UTF8 $testLog
        if ($LASTEXITCODE -ne 0) { throw "$test FAIL; xem test-results.txt" }
    }
    if ($PhotoFolder) {
        $photos = @(Get-ChildItem -LiteralPath (Resolve-Path $PhotoFolder).Path -File |
                    Where-Object { $_.Extension -match '^\.(jpg|jpeg|png|bmp|tiff|webp)$' } |
                    Sort-Object Name)
        if ($photos.Count -eq 0) { throw "Không tìm thấy ảnh hợp lệ trong PhotoFolder." }
        "PRIVATE_IMAGES_TESTED=$($photos.Count)" | Add-Content -Encoding UTF8 $envLog
        $index = 0
        foreach ($photo in $photos) {
            $index++
            ("IMAGE_INDEX=$index") | Add-Content -Encoding UTF8 $testLog
            # The summary intentionally excludes source name, merchant, and raw OCR text.
            (& java -cp $classes DaiOcrSummary $photo.FullName 2>&1 | Out-String) |
                Add-Content -Encoding UTF8 $testLog
            if ($LASTEXITCODE -ne 0) { throw "Ảnh số $index OCR FAIL; xem log." }
        }
    } else {
        "PRIVATE_IMAGES_TESTED=0 (provide -PhotoFolder for local OCR evidence)" |
            Add-Content -Encoding UTF8 $envLog
    }
    "PASS: Java tests; Windows/Tesseract environment recorded." |
        Add-Content -Encoding UTF8 $testLog
    Write-Host "PASS - Git SHA: $sha"
    Write-Host "Log môi trường: $envLog"
    Write-Host "Log Java và ảnh: $testLog"
} catch {
    ("FAIL: " + $_.Exception.Message) | Add-Content -Encoding UTF8 $testLog
    Write-Error $_
    throw
} finally {
    Pop-Location
}
