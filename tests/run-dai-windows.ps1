<#
Windows-only OCR verification for Dai. Run from any directory:
  powershell -ExecutionPolicy Bypass -File .\tests\run-dai-windows.ps1
  powershell -ExecutionPolicy Bypass -File .\tests\run-dai-windows.ps1 -PhotoFolder .\private-photos
Add -IncludeDetails with -PhotoFolder to record merchant/items/warnings locally.
Review and redact that detailed log before sharing. Nothing is uploaded by this script.
No source files are modified.
#>
param([string] $PhotoFolder = "", [switch] $IncludeDetails)
if ($IncludeDetails -and [string]::IsNullOrWhiteSpace($PhotoFolder)) {
    throw "-IncludeDetails requires -PhotoFolder."
}
Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"
function Invoke-NativeCapture {
    param([string] $Executable, [string[]] $Arguments)
    # ProcessStartInfo avoids Windows PowerShell 5.1's native stderr ErrorRecord
    # formatting. Read both pipes concurrently and explicitly decode UTF-8.
    function Quote-NativeArgument([string] $Value) {
        if ($Value -notmatch '[\s"]' -and $Value.Length -gt 0) { return $Value }
        $escaped = [regex]::Replace($Value, '(\\*)"', '$1$1\"')
        $escaped = [regex]::Replace($escaped, '(\\+)$', '$1$1')
        return '"' + $escaped + '"'
    }
    $info = New-Object System.Diagnostics.ProcessStartInfo
    $info.FileName = $Executable
    $info.Arguments = (($Arguments | ForEach-Object { Quote-NativeArgument $_ }) -join ' ')
    $info.WorkingDirectory = (Get-Location).Path
    $info.UseShellExecute = $false
    $info.CreateNoWindow = $true
    $info.RedirectStandardOutput = $true
    $info.RedirectStandardError = $true
    $info.StandardOutputEncoding = New-Object System.Text.UTF8Encoding($false)
    $info.StandardErrorEncoding = New-Object System.Text.UTF8Encoding($false)
    $process = New-Object System.Diagnostics.Process
    $process.StartInfo = $info
    try {
        if (-not $process.Start()) { throw "Cannot start $Executable" }
        $stdout = $process.StandardOutput.ReadToEndAsync()
        $stderr = $process.StandardError.ReadToEndAsync()
        $process.WaitForExit()
        return [pscustomobject]@{ Output = $stdout.Result + $stderr.Result; ExitCode = $process.ExitCode }
    } finally { $process.Dispose() }
}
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
    "TESSERACT_PSM=$env:TESSERACT_PSM (blank means 4)" | Add-Content -Encoding UTF8 $envLog
    "JDK:" | Add-Content -Encoding UTF8 $envLog
    $javaVersion = Invoke-NativeCapture "java" @("-version")
    $javaVersion.Output | Add-Content -Encoding UTF8 $envLog
    if ($javaVersion.ExitCode -ne 0) { throw "java không chạy được. Cài JDK21 và JAVA_HOME." }
    $javacVersion = Invoke-NativeCapture "javac" @("-version")
    $javacVersion.Output | Add-Content -Encoding UTF8 $envLog
    if ($javacVersion.ExitCode -ne 0) { throw "javac không chạy được. Cài JDK21, không chỉ JRE." }
    $tesseract = "tesseract"
    if ($env:TESSERACT_CMD) { $tesseract = $env:TESSERACT_CMD }
    if (-not (Get-Command $tesseract -ErrorAction SilentlyContinue)) {
        throw "Chưa tìm thấy Tesseract. Cài phần mềm, thêm PATH hoặc đặt TESSERACT_CMD."
    }
    "TESSERACT:" | Add-Content $envLog
    $tesseractVersion = Invoke-NativeCapture $tesseract @("--version")
    $tesseractVersion.Output | Add-Content -Encoding UTF8 $envLog
    if ($tesseractVersion.ExitCode -ne 0) { throw "Tesseract không chạy được; xem environment.txt." }
    $languageList = Invoke-NativeCapture $tesseract @("--list-langs")
    $langs = $languageList.Output
    $langs | Add-Content -Encoding UTF8 $envLog
    if ($languageList.ExitCode -ne 0) { throw "Không đọc được danh sách ngôn ngữ Tesseract." }
    if ($langs -notmatch "(?m)^\s*eng\s*$" -or $langs -notmatch "(?m)^\s*vie\s*$") {
        throw "Tesseract thiếu eng/vie.traineddata; xem environment.txt."
    }
    $files = @(
        "src/ReceiptDraft.java","src/ReceiptItemDraft.java","src/ReceiptExtractor.java",
        "src/KeywordClassifier.java","src/MockReceiptExtractor.java",
        "src/ReceiptTextParser.java","src/TesseractReceiptExtractor.java","src/LocalReceiptOcr.java","src/ReceiptImagePreparation.java",
        "tests/ReceiptOcrWeek1Test.java","tests/OcrContractCompileTest.java",
        "tests/ReceiptOcrLayoutTest.java","tests/ReceiptOcrPhotoTest.java",
        "tests/ReceiptOcrCategoryTest.java","tests/DaiOcrSummary.java","tests/DaiOcrSummaryTest.java",
        "tests/ReceiptOcrWeek2Test.java","tests/ReceiptOcrAccuracyTest.java","tests/DaiOcrEvaluate.java","tests/DaiOcrEvaluateTest.java","tests/DaiOcrSyntheticDemo.java","tests/DaiOcrBatchReport.java","tests/DaiOcrBatchReportTest.java"
    )
    $compileResult = Invoke-NativeCapture "javac" (@("-encoding", "UTF-8", "-d", $classes) + $files)
    $compileResult.Output | Add-Content -Encoding UTF8 $testLog
    if ($compileResult.ExitCode -ne 0) { throw "Biên dịch Java thất bại, xem test-results.txt" }
    foreach ($test in @("ReceiptOcrWeek1Test","OcrContractCompileTest",
                        "ReceiptOcrLayoutTest","ReceiptOcrPhotoTest","ReceiptOcrCategoryTest","DaiOcrSummaryTest","ReceiptOcrWeek2Test","ReceiptOcrAccuracyTest","DaiOcrEvaluateTest","DaiOcrBatchReportTest")) {
        ("TEST " + $test) | Add-Content -Encoding UTF8 $testLog
        $testResult = Invoke-NativeCapture "java" @("-cp", $classes, $test)
        $testResult.Output | Add-Content -Encoding UTF8 $testLog
        if ($testResult.ExitCode -ne 0) { throw "$test FAIL; xem test-results.txt" }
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
            # Default summary excludes private fields. Details stay local until reviewed.
            $ocrArgs = @($photo.FullName)
            if ($IncludeDetails) {
                ("PHOTO_SHA256=" + (Get-FileHash -LiteralPath $photo.FullName -Algorithm SHA256).Hash.ToLowerInvariant()) | Add-Content -Encoding UTF8 $testLog
                $ocrArgs += "--details"
            }
            $ocrResult = Invoke-NativeCapture "java" (@("-cp", $classes, "DaiOcrSummary") + $ocrArgs)
            $ocrResult.Output | Add-Content -Encoding UTF8 $testLog
            if ($ocrResult.ExitCode -ne 0) { throw "Ảnh số $index OCR FAIL; xem log." }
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
