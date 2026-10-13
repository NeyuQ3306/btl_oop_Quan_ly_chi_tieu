$ErrorActionPreference = 'Stop'
Push-Location (Split-Path $PSScriptRoot -Parent)
try {
    if (-not $env:JAVA_HOME) { throw 'Set JAVA_HOME to JDK 21 first.' }
    $compiler = Join-Path $env:JAVA_HOME 'bin\javac.exe'
    $runtime = Join-Path $env:JAVA_HOME 'bin\java.exe'
    $outDir = 'build\trung-tests'
    New-Item -ItemType Directory -Force $outDir | Out-Null
    & $compiler -encoding UTF-8 -sourcepath src -d $outDir tests\TrungUiLogicTest.java tests\TrungWeek1IntegrationTest.java tests\DataLayerTest.java
    if ($LASTEXITCODE -ne 0) { throw 'Test compilation failed.' }
    foreach ($test in @('TrungUiLogicTest', 'TrungWeek1IntegrationTest', 'DataLayerTest')) {
        & $runtime -cp $outDir $test
        if ($LASTEXITCODE -ne 0) { throw "Tests failed: $test" }
    }
} finally { Pop-Location }
