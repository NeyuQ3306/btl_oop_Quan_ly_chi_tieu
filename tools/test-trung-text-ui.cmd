@echo off
setlocal
chcp 65001 >nul
cd /d "%~dp0.."
if not defined JAVA_HOME exit /b 1
if not defined JAVAFX_LIB exit /b 1
if not exist build mkdir build
"%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.fxml,javafx.swing -d build src\*.java tests\VietnameseExpenseParserTest.java tests\TextEntryLogicTest.java tests\TextEntryUiTest.java
if errorlevel 1 exit /b 1
"%JAVA_HOME%\bin\java.exe" -cp build VietnameseExpenseParserTest
if errorlevel 1 exit /b 1
"%JAVA_HOME%\bin\java.exe" -cp build TextEntryLogicTest
if errorlevel 1 exit /b 1
"%JAVA_HOME%\bin\java.exe" --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.fxml,javafx.swing -cp build TextEntryUiTest
exit /b %errorlevel%
