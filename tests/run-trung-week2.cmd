@echo off
setlocal
chcp 65001 >nul
pushd "%~dp0.."
call tests\run-quyen-week1.cmd
if errorlevel 1 goto failed
set "TRUNG_W2_OUT=%CD%\build\trung-week2-%RANDOM%-%RANDOM%"
mkdir "%TRUNG_W2_OUT%" || goto failed
> "%TRUNG_W2_OUT%\environment.txt" (
    git rev-parse HEAD
    git status --porcelain
    ver
    "%JAVA_HOME%\bin\java.exe" -version 2>&1
    "%JAVA_HOME%\bin\javac.exe" -version 2>&1
)
> "%TRUNG_W2_OUT%\sources.txt" (
    for %%F in (src\*.java) do echo "src/%%~nxF"
    echo "tests/TrungWeek2OcrUiTest.java"
)
"%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.swing -d "%TRUNG_W2_OUT%\classes" @"%TRUNG_W2_OUT%\sources.txt" > "%TRUNG_W2_OUT%\compile-log.txt" 2>&1
if errorlevel 1 goto failed
"%JAVA_HOME%\bin\java.exe" --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.swing -cp "%TRUNG_W2_OUT%\classes" TrungWeek2OcrUiTest > "%TRUNG_W2_OUT%\ui-log.txt" 2>&1
if errorlevel 1 goto failed
type "%TRUNG_W2_OUT%\ui-log.txt"
echo Week2 evidence: %TRUNG_W2_OUT%
popd
exit /b 0
:failed
if defined TRUNG_W2_OUT (
    if exist "%TRUNG_W2_OUT%\compile-log.txt" type "%TRUNG_W2_OUT%\compile-log.txt"
    if exist "%TRUNG_W2_OUT%\ui-log.txt" type "%TRUNG_W2_OUT%\ui-log.txt"
)
echo FAIL week2 verification.
popd
exit /b 1
