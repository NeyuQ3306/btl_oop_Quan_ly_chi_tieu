$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
Push-Location $root
try {
    if (-not $env:JAVA_HOME -or -not $env:JAVAFX_LIB) { throw 'Set JAVA_HOME and JAVAFX_LIB first.' }
    $compiler = Join-Path $env:JAVA_HOME 'bin\javac.exe'
    $runtime = Join-Path $env:JAVA_HOME 'bin\java.exe'
    $output = Join-Path $root 'build\trung-week1-ui'
    $data = Join-Path $root ('build\trung-week1-run-' + [guid]::NewGuid().ToString('N'))
    New-Item -ItemType Directory -Force $output, $data | Out-Null
    $sources = @(Get-ChildItem src\*.java | ForEach-Object { $_.FullName })
    & $compiler -encoding UTF-8 --module-path $env:JAVAFX_LIB --add-modules javafx.controls,javafx.swing -d $output @sources tests\TrungWeek1UiTest.java tests\TrungWeek1ReopenCheck.java tests\TrungWeek1RegressionTest.java
    if ($LASTEXITCODE -ne 0) { throw 'UI test compilation failed.' }
    Copy-Item categories.txt (Join-Path $data 'categories.txt')
    Copy-Item tests\fixtures\spendings-trung-demo.csv (Join-Path $data 'fixture.csv')
    Push-Location $data
    try {
        & $runtime --module-path $env:JAVAFX_LIB --add-modules javafx.controls,javafx.swing -cp $output TrungWeek1UiTest
        if ($LASTEXITCODE -ne 0) { throw 'UI checks failed.' }
        & $runtime -cp $output TrungWeek1ReopenCheck
        if ($LASTEXITCODE -ne 0) { throw 'Restart check failed.' }
    } finally { Pop-Location }
    $regression = Join-Path $data 'regression'
    New-Item -ItemType Directory -Force $regression | Out-Null
    Push-Location $regression
    try {
        & $runtime --module-path $env:JAVAFX_LIB --add-modules javafx.controls,javafx.swing -cp $output TrungWeek1RegressionTest
        if ($LASTEXITCODE -ne 0) { throw 'Regression checks failed.' }
    } finally { Pop-Location }
    Write-Host "Test data and screenshots: $data"
} finally { Pop-Location }
