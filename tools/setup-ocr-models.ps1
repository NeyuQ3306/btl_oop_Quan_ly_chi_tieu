param([string]$Destination = (Join-Path $PSScriptRoot '..\runtime\ocr-fast'))
$ErrorActionPreference = 'Stop'
# Official, pinned Tesseract fast models; do not modify the system installation.
$revision = '87416418657359cb625c412a48b6e1d6d41c29bd'
$hashes = @{
    eng = '7d4322bd2a7749724879683fc3912cb542f19906c83bcc1a52132556427170b2'
    vie = '79df64caf7bcfb2a27df5042ecb6121e196eada34da774956995747636d5bfa1'
}
New-Item -ItemType Directory -Force $Destination | Out-Null
foreach ($lang in @('vie', 'eng')) {
    $file = Join-Path $Destination "$lang.traineddata"
    if ((Test-Path $file) -and ((Get-FileHash $file -Algorithm SHA256).Hash -eq $hashes[$lang])) { continue }
    $temp = Join-Path $Destination ("$lang-" + [guid]::NewGuid().ToString() + '.download')
    try {
        Invoke-WebRequest "https://raw.githubusercontent.com/tesseract-ocr/tessdata_fast/$revision/$lang.traineddata" -OutFile $temp -TimeoutSec 120 -UseBasicParsing
        if ((Get-FileHash $temp -Algorithm SHA256).Hash -ne $hashes[$lang]) { throw "Hash mismatch for $lang; model was not installed" }
        Move-Item -Force $temp $file
    } finally {
        if (Test-Path $temp) { Remove-Item $temp -Force }
    }
}
Write-Output "Verified Tesseract vie+eng models: $((Resolve-Path $Destination).Path)"
