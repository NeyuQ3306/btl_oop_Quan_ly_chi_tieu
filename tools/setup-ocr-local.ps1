param([string]$Python = 'python')
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
Push-Location $root
try {
    & $Python -c "import sys; assert sys.version_info[:2] == (3,11), 'Use Python 3.11 (64-bit)'"
    if ($LASTEXITCODE -ne 0) { throw 'Install Python 3.11 (64-bit), then run setup again.' }
    if (!(Test-Path '.venv-ocr\Scripts\python.exe')) {
        & $Python -m venv .venv-ocr
        if ($LASTEXITCODE -ne 0) { throw 'Cannot create OCR environment' }
    }
    $worker = Join-Path $root '.venv-ocr\Scripts\python.exe'
    & $worker -m pip install -r tools/requirements-ocr.txt
    if ($LASTEXITCODE -ne 0) { throw 'OCR dependency installation failed' }
    & $worker tools/receipt_ocr.py --setup --models runtime/receipt-ocr-models
    if ($LASTEXITCODE -ne 0) { throw 'OCR model setup/verification failed' }
    Write-Host 'OCR local ready. Start run-team.cmd; no receipt images are uploaded.'
} finally { Pop-Location }
