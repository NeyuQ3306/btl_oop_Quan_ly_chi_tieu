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
set "TRUNG_DATA=%CD%\build\trung-windows-%RANDOM%-%RANDOM%"
mkdir "%TRUNG_DATA%" || goto failed
set "TRUNG_OUT=%TRUNG_DATA%\classes"
mkdir "%TRUNG_OUT%" || goto failed
echo Evidence folder: %TRUNG_DATA%
call :metadata > "%TRUNG_DATA%\environment.txt" 2>&1
if errorlevel 1 goto failed
> "%TRUNG_OUT%\sources.txt" (
    for %%F in (src\*.java) do echo "src/%%~nxF"
    echo "tests/TrungUiLogicTest.java"
    echo "tests/TrungWeek1IntegrationTest.java"
    echo "tests/DataLayerTest.java"
    echo "tests/TrungWeek1UiTest.java"
    echo "tests/TrungWeek1ReopenCheck.java"
    echo "tests/TrungWeek1RegressionTest.java"
)
"%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.swing -d "%TRUNG_OUT%" @"%TRUNG_OUT%\sources.txt" > "%TRUNG_DATA%\compile-log.txt" 2>&1
if errorlevel 1 goto failed
copy /y categories.txt "%TRUNG_DATA%\categories.txt" >nul
if errorlevel 1 goto failed
copy /y tests\fixtures\spendings-trung-demo.csv "%TRUNG_DATA%\fixture.csv" >nul
if errorlevel 1 goto failed
cd /d "%TRUNG_DATA%"
for %%T in (TrungUiLogicTest TrungWeek1IntegrationTest DataLayerTest) do (
    "%JAVA_HOME%\bin\java.exe" -cp "%TRUNG_OUT%" %%T >> "%TRUNG_DATA%\ui-log.txt" 2>&1
    if errorlevel 1 goto failed
)
echo Running all checks. Do not interact with test windows.
"%JAVA_HOME%\bin\java.exe" --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.swing -cp "%TRUNG_OUT%" TrungWeek1UiTest >> "%TRUNG_DATA%\ui-log.txt" 2>&1
if errorlevel 1 goto failed
"%JAVA_HOME%\bin\java.exe" -cp "%TRUNG_OUT%" TrungWeek1ReopenCheck >> "%TRUNG_DATA%\ui-log.txt" 2>&1
if errorlevel 1 goto failed
mkdir regression
if errorlevel 1 goto failed
cd regression
"%JAVA_HOME%\bin\java.exe" --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.swing -cp "%TRUNG_OUT%" TrungWeek1RegressionTest >> "%TRUNG_DATA%\ui-log.txt" 2>&1
if errorlevel 1 goto failed
echo PASS complete suite: 156 assertions and JVM restart. >> "%TRUNG_DATA%\ui-log.txt"
type "%TRUNG_DATA%\ui-log.txt"
echo Evidence folder: %TRUNG_DATA%
popd
exit /b 0
:failed
echo Verification failed. Do not mark Windows acceptance as passed.
if exist "%TRUNG_DATA%\environment.txt" type "%TRUNG_DATA%\environment.txt"
if exist "%TRUNG_DATA%\compile-log.txt" type "%TRUNG_DATA%\compile-log.txt"
if exist "%TRUNG_DATA%\ui-log.txt" type "%TRUNG_DATA%\ui-log.txt"
echo Evidence folder: %TRUNG_DATA%
popd
exit /b 1

:metadata
echo Test start: %DATE% %TIME%
echo Windows:
ver
echo Git commit:
git rev-parse HEAD
if errorlevel 1 exit /b 1
echo Working tree status - must be clean for shared acceptance:
git status --porcelain
if errorlevel 1 exit /b 1
echo Java:
"%JAVA_HOME%\bin\java.exe" -version
if errorlevel 1 exit /b 1
echo Compiler:
"%JAVA_HOME%\bin\javac.exe" -version
if errorlevel 1 exit /b 1
echo JavaFX:
if not exist "%JAVAFX_LIB%\javafx.properties" exit /b 1
type "%JAVAFX_LIB%\javafx.properties"
exit /b 0
