param(
    [string]$JdkHome = $env:JAVA_HOME,
    [string]$JavaFxLib = $env:JAVAFX_LIB,
    [string]$TesseractCmd = $env:TESSERACT_CMD,
    [switch]$CheckOnly,
    [switch]$RequireSupplemental
)
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
Push-Location $root
try {
    $candidates = @($JdkHome)
    $compiler = Get-Command javac.exe -ErrorAction SilentlyContinue
    if ($compiler) { $candidates += Split-Path (Split-Path $compiler.Source -Parent) -Parent }
    foreach ($base in @((Join-Path $env:ProgramFiles 'Eclipse Adoptium'), (Join-Path $env:ProgramFiles 'Java'))) {
        if (Test-Path -LiteralPath $base -PathType Container) {
            $candidates += @(Get-ChildItem -LiteralPath $base -Directory | Select-Object -ExpandProperty FullName)
        }
    }
    $selectedJdk = $null
    foreach ($candidate in $candidates) {
        if (!$candidate) { continue }
        $javac = Join-Path $candidate 'bin\javac.exe'
        if (!(Test-Path -LiteralPath $javac -PathType Leaf)) { continue }
        $version = & $javac --version
        if ($LASTEXITCODE -eq 0 -and "$version" -match '^javac 21(?:\.|\s|$)') {
            $selectedJdk = $candidate
            break
        }
    }
    if (!$selectedJdk) { throw 'JDK 21 not found. Supply -JdkHome with the JDK 21 folder.' }
    if (!$JavaFxLib -or !(Test-Path -LiteralPath (Join-Path $JavaFxLib 'javafx.controls.jar') -PathType Leaf)) {
        throw 'JavaFX not found. Supply -JavaFxLib with the JavaFX 21 SDK lib folder.'
    }
    if (!$TesseractCmd) {
        $native = Get-Command tesseract.exe -ErrorAction SilentlyContinue
        if ($native) { $TesseractCmd = $native.Source }
        else { $TesseractCmd = Join-Path $env:ProgramFiles 'Tesseract-OCR\tesseract.exe' }
    }
    if (!(Test-Path -LiteralPath $TesseractCmd -PathType Leaf)) {
        throw 'Tesseract not found. Supply -TesseractCmd with the executable path.'
    }
    $languages = @(& $TesseractCmd --list-langs 2>&1)
    if ($LASTEXITCODE -ne 0 -or 'vie' -notin $languages -or 'eng' -notin $languages) {
        throw 'Tesseract cannot load vie+eng. Check tessdata and TESSDATA_PREFIX before starting.'
    }
    $env:JAVA_HOME = $selectedJdk
    $env:JAVAFX_LIB = (Resolve-Path -LiteralPath $JavaFxLib).Path
    $env:TESSERACT_CMD = (Resolve-Path -LiteralPath $TesseractCmd).Path
    $worker = $env:RECEIPT_OCR_PYTHON
    if (!$worker -and (Test-Path -LiteralPath '.venv-ocr\Scripts\python.exe')) {
        $worker = Join-Path $root '.venv-ocr\Scripts\python.exe'
    }
    $modelFiles = @('inference.json', 'inference.pdiparams', 'inference.yml')
    $modelsPresent = $true
    foreach ($model in @('PP-OCRv5_mobile_det', 'latin_PP-OCRv5_mobile_rec')) {
        foreach ($file in $modelFiles) {
            if (!(Test-Path -LiteralPath (Join-Path $root "runtime\receipt-ocr-models\$model\$file"))) {
                $modelsPresent = $false
            }
        }
    }
    Write-Host "App directory: $root"
    Write-Host "JDK: $selectedJdk"
    Write-Host "JavaFX: $env:JAVAFX_LIB"
    Write-Host "Tesseract: $env:TESSERACT_CMD (vie+eng available)"
    if ($worker -and (Test-Path -LiteralPath $worker) -and $modelsPresent) {
        $env:RECEIPT_OCR_PYTHON = $worker
        if ($RequireSupplemental) {
            if ($env:TESSERACT_PSM) { throw 'Clear TESSERACT_PSM: forced PSM disables supplemental OCR in the app.' }
            $ready = @(& $worker tools/receipt_ocr.py --check --models runtime/receipt-ocr-models)
            if ($LASTEXITCODE -ne 0 -or 'RECEIPT_OCR_READY_V1' -notin $ready) {
                throw 'Supplemental OCR could not load verified models. Run setup-ocr-local.ps1 and retry; do not claim demo readiness.'
            }
            $ready | Write-Host
        }
        Write-Host 'Supplemental OCR: configured; model hashes are verified by the worker at inference.'
    } elseif ($env:RECEIPT_OCR_PYTHON) {
        throw 'Supplemental OCR was requested but Python/models are missing. Run tools/setup-ocr-local.ps1 first.'
    } else {
        if ($RequireSupplemental) { throw 'This demo requires supplemental OCR. Run setup-ocr-local.ps1 with Python 3.11 first.' }
        Write-Host 'Supplemental OCR: NOT configured. This run uses Tesseract only.'
        Write-Host 'For the optional engine, run tools/setup-ocr-local.ps1 with Python 3.11, then restart.'
    }
    if ($env:TESSERACT_PSM) { Write-Host "Forced PSM: $env:TESSERACT_PSM (disables automatic/supplemental selection)." }
    else { Write-Host 'PSM: automatic.' }
    Write-Host 'Expense CSV is preserved. This launcher does not seed/reset data or install dependencies.'
    if ($CheckOnly) { return }
    & (Join-Path $root 'run-team.cmd')
    if ($LASTEXITCODE -ne 0) { throw "App exited with code $LASTEXITCODE" }
} finally { Pop-Location }
