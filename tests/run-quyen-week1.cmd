@echo off
setlocal
chcp 65001 >nul
pushd "%~dp0.."
if not defined JAVA_HOME goto environment_error
if not exist "%JAVA_HOME%\bin\javac.exe" goto environment_error
if not defined JAVAFX_LIB goto environment_error
if not exist "%JAVAFX_LIB%\javafx.controls.jar" goto environment_error
git diff --quiet
if errorlevel 1 goto dirty
git diff --cached --quiet
if errorlevel 1 goto dirty
call tests\run-trung-windows-ui.cmd
if errorlevel 1 goto failed
set "QUYEN_OUT=%CD%\build\quyen-contract-%RANDOM%-%RANDOM%"
mkdir "%QUYEN_OUT%" || goto failed
call :metadata > "%QUYEN_OUT%\environment.txt" 2>&1
if errorlevel 1 goto failed
> "%QUYEN_OUT%\sources.txt" (
    for %%F in (src\*.java) do echo "src/%%~nxF"
    echo "tests/ReceiptOcrWeek1Test.java"
    echo "tests/OcrContractCompileTest.java"
    echo "tests/ReceiptOcrLayoutTest.java"
    echo "tests/ReceiptOcrPhotoTest.java"
    echo "tests/ReceiptOcrCategoryTest.java"
    echo "tests/QuyenWeek1ContractTest.java"
    echo "tests/DaiOcrSummary.java"
    echo "tests/DaiOcrSummaryTest.java"
)
"%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.swing -d "%QUYEN_OUT%" @"%QUYEN_OUT%\sources.txt" > "%QUYEN_OUT%\compile-log.txt" 2>&1
if errorlevel 1 goto failed
for %%T in (ReceiptOcrWeek1Test OcrContractCompileTest ReceiptOcrLayoutTest ReceiptOcrPhotoTest ReceiptOcrCategoryTest QuyenWeek1ContractTest DaiOcrSummaryTest) do (
    "%JAVA_HOME%\bin\java.exe" -cp "%QUYEN_OUT%" %%T >> "%QUYEN_OUT%\contract-log.txt" 2>&1
    if errorlevel 1 goto failed
)
type "%QUYEN_OUT%\contract-log.txt"
echo PASS Quyen week-1 verification. Keep BOTH evidence folders printed by the runners.
echo Contract evidence folder: %QUYEN_OUT%
echo OCR Java tests are not evidence of recognizing real receipt images.
popd
exit /b 0
:metadata
git rev-parse HEAD
if errorlevel 1 exit /b 1
git status --porcelain
"%JAVA_HOME%\bin\java.exe" -version
if errorlevel 1 exit /b 1
"%JAVA_HOME%\bin\javac.exe" -version
if errorlevel 1 exit /b 1
ver
exit /b 0
:environment_error
echo Set JAVA_HOME to JDK 21 and JAVAFX_LIB to JavaFX SDK 21 Windows lib.
goto failed
:dirty
echo Tracked files have local changes. Commit or preserve them before shared acceptance.
goto failed
:failed
echo FAIL. Do not mark week-1 acceptance as passed.
if defined QUYEN_OUT (
    if exist "%QUYEN_OUT%\compile-log.txt" type "%QUYEN_OUT%\compile-log.txt"
    if exist "%QUYEN_OUT%\contract-log.txt" type "%QUYEN_OUT%\contract-log.txt"
    echo Evidence folder: %QUYEN_OUT%
)
popd
exit /b 1
