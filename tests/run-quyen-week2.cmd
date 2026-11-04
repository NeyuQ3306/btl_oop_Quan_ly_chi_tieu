@echo off
setlocal
chcp 65001 >nul
pushd "%~dp0.."
call tests\run-trung-week2.cmd
if errorlevel 1 goto failed
set "QUYEN_W2_OUT=%CD%\build\quyen-week2-%RANDOM%-%RANDOM%"
mkdir "%QUYEN_W2_OUT%" || goto failed
> "%QUYEN_W2_OUT%\environment.txt" (
    git rev-parse HEAD
    git status --porcelain
    ver
    "%JAVA_HOME%\bin\java.exe" -version 2>&1
    "%JAVA_HOME%\bin\javac.exe" -version 2>&1
)
> "%QUYEN_W2_OUT%\sources.txt" (
    for %%F in (src\*.java) do echo "src/%%~nxF"
    for %%F in (tests\*.java) do echo "tests/%%~nxF"
)
"%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.swing -d "%QUYEN_W2_OUT%\classes" @"%QUYEN_W2_OUT%\sources.txt" > "%QUYEN_W2_OUT%\compile-log.txt" 2>&1
if errorlevel 1 goto failed
for %%T in (ReceiptOcrWeek2Test ReceiptOcrAccuracyTest ReceiptNoisyHeaderTest ReceiptMultilineRealTest LocalReceiptOcrTest LocalReceiptCandidatesTest LocalReceiptOcrLifecycleTest Demo4ConfirmedSaveTest DaiOcrEvaluateTest DaiOcrBatchReportTest TesseractUnicodePathTest) do (
    "%JAVA_HOME%\bin\java.exe" -cp "%QUYEN_W2_OUT%\classes" %%T >> "%QUYEN_W2_OUT%\integration-log.txt" 2>&1
    if errorlevel 1 goto failed
)
"%JAVA_HOME%\bin\java.exe" -cp "%QUYEN_W2_OUT%\classes" DaiOcrSyntheticDemo "%QUYEN_W2_OUT%\synthetic photos" >> "%QUYEN_W2_OUT%\integration-log.txt" 2>&1
if errorlevel 1 goto failed
"%JAVA_HOME%\bin\java.exe" --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.swing -cp "%QUYEN_W2_OUT%\classes" QuyenWeek2NativeReceiptTest "%QUYEN_W2_OUT%\synthetic photos\synthetic.png" "%QUYEN_W2_OUT%\native-receipt.csv" >> "%QUYEN_W2_OUT%\integration-log.txt" 2>&1
if errorlevel 1 goto failed
"%JAVA_HOME%\bin\java.exe" --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.swing -cp "%QUYEN_W2_OUT%\classes" VietnameseUiTest "%QUYEN_W2_OUT%\vietnamese-ui" >> "%QUYEN_W2_OUT%\integration-log.txt" 2>&1
if errorlevel 1 goto failed
type "%QUYEN_W2_OUT%\integration-log.txt"
echo PASS Quyen week2 integration. Native OCR uses an artificial receipt; real-photo acceptance remains separate.
echo Evidence: %QUYEN_W2_OUT%
popd
exit /b 0
:failed
if defined QUYEN_W2_OUT (
    if exist "%QUYEN_W2_OUT%\compile-log.txt" type "%QUYEN_W2_OUT%\compile-log.txt"
    if exist "%QUYEN_W2_OUT%\integration-log.txt" type "%QUYEN_W2_OUT%\integration-log.txt"
    echo Evidence: %QUYEN_W2_OUT%
)
echo FAIL Quyen week2 integration.
popd
exit /b 1

