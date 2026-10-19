@echo off
setlocal
if not defined JAVA_HOME (
    echo Set JAVA_HOME to JDK 21 first.
    exit /b 1
)
if not defined JAVAFX_LIB (
    echo Set JAVAFX_LIB to JavaFX SDK 21 Windows lib first.
    exit /b 1
)
pushd "%~dp0.."
set "TRUNG_OUT=%CD%\build\trung-week1-ui"
set "TRUNG_DATA=%CD%\build\trung-windows-%RANDOM%-%RANDOM%"
mkdir "%TRUNG_OUT%" 2>nul
mkdir "%TRUNG_DATA%" || goto failed
echo Evidence folder: %TRUNG_DATA%
> "%TRUNG_OUT%\sources.txt" (
    for %%F in (src\*.java) do echo "%%~fF"
    echo "%CD%\tests\TrungWeek1UiTest.java"
    echo "%CD%\tests\TrungWeek1ReopenCheck.java"
    echo "%CD%\tests\TrungWeek1RegressionTest.java"
)
"%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.swing -d "%TRUNG_OUT%" @"%TRUNG_OUT%\sources.txt"
if errorlevel 1 goto failed
copy /y categories.txt "%TRUNG_DATA%\categories.txt" >nul
if errorlevel 1 goto failed
copy /y tests\fixtures\spendings-trung-demo.csv "%TRUNG_DATA%\fixture.csv" >nul
if errorlevel 1 goto failed
cd /d "%TRUNG_DATA%"
echo Running UI checks. Do not interact with test windows.
"%JAVA_HOME%\bin\java.exe" --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.swing -cp "%TRUNG_OUT%" TrungWeek1UiTest > "%TRUNG_DATA%\ui-log.txt" 2>&1
if errorlevel 1 goto failed
"%JAVA_HOME%\bin\java.exe" -cp "%TRUNG_OUT%" TrungWeek1ReopenCheck >> "%TRUNG_DATA%\ui-log.txt" 2>&1
if errorlevel 1 goto failed
mkdir regression
if errorlevel 1 goto failed
cd regression
"%JAVA_HOME%\bin\java.exe" --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.swing -cp "%TRUNG_OUT%" TrungWeek1RegressionTest >> "%TRUNG_DATA%\ui-log.txt" 2>&1
if errorlevel 1 goto failed
type "%TRUNG_DATA%\ui-log.txt"
echo Evidence folder: %TRUNG_DATA%
popd
exit /b 0
:failed
echo UI verification failed. Do not mark Windows acceptance as passed.
if exist "%TRUNG_DATA%\ui-log.txt" type "%TRUNG_DATA%\ui-log.txt"
echo Evidence folder: %TRUNG_DATA%
popd
exit /b 1
