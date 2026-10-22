$ErrorActionPreference = 'Stop'
Push-Location (Split-Path $PSScriptRoot -Parent)
try {
    if (-not $env:JAVA_HOME -or -not $env:JAVAFX_LIB) { throw 'Set JAVA_HOME and JAVAFX_LIB first.' }
    $outDir = 'build\trung-ui-demo'
    New-Item -ItemType Directory -Force $outDir | Out-Null
    $sources = @(Get-ChildItem src\*.java | ForEach-Object { $_.FullName })
    & "$env:JAVA_HOME\bin\javac.exe" -encoding UTF-8 --module-path $env:JAVAFX_LIB --add-modules javafx.controls,javafx.fxml -d $outDir @sources tests\ReceiptUiDemo.java
    if ($LASTEXITCODE -ne 0) { throw 'UI compilation failed.' }
    & "$env:JAVA_HOME\bin\java.exe" --module-path $env:JAVAFX_LIB --add-modules javafx.controls,javafx.fxml -cp $outDir ReceiptUiDemo
    if ($LASTEXITCODE -ne 0) { throw 'UI demo failed.' }
} finally { Pop-Location }
