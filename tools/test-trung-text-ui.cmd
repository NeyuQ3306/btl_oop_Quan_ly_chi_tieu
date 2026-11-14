@echo off
setlocal
chcp 65001 >nul
cd /d "%~dp0.."
if not defined JAVA_HOME exit /b 1
if not defined JAVAFX_LIB exit /b 1
if not exist build mkdir build
set "TEXT_REPO=%CD%"
"%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.fxml,javafx.swing -d build src\*.java tests\VietnameseExpenseParserTest.java tests\TextExpenseBatchTest.java tests\TextEntryLogicTest.java tests\TextEntryUiTest.java tests\TextEntryStorageIntegrationTest.java tests\TextEntryReopenCheck.java tests\TextEntryRealUiTest.java
if errorlevel 1 exit /b 1
for %%T in (VietnameseExpenseParserTest TextExpenseBatchTest TextEntryLogicTest TextEntryStorageIntegrationTest) do (
  "%JAVA_HOME%\bin\java.exe" -cp "%TEXT_REPO%\build" %%T
  if errorlevel 1 exit /b 1
)
"%JAVA_HOME%\bin\java.exe" --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.fxml,javafx.swing -cp "%TEXT_REPO%\build" TextEntryUiTest
if errorlevel 1 exit /b 1
set "TEXT_TMP=%TEMP%\trung-text-%RANDOM%-%RANDOM%"
mkdir "%TEXT_TMP%" || exit /b 1
pushd "%TEXT_TMP%"
"%JAVA_HOME%\bin\java.exe" --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.fxml,javafx.swing -Dtext.evidence="%TEXT_REPO%\build\text-real-evidence" -cp "%TEXT_REPO%\build" TextEntryRealUiTest
set "TEXT_EXIT=%ERRORLEVEL%"
popd
rmdir /s /q "%TEXT_TMP%"
exit /b %TEXT_EXIT%
