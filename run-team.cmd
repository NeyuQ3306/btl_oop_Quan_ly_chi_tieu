@echo off
setlocal
chcp 65001 >nul
title Quan ly chi tieu
cd /d "%~dp0"
if not defined RECEIPT_OCR_PYTHON if exist ".venv-ocr\Scripts\python.exe" if exist "runtime\receipt-ocr-models\latin_PP-OCRv5_mobile_rec\inference.pdiparams" set "RECEIPT_OCR_PYTHON=%CD%\.venv-ocr\Scripts\python.exe"
if not defined JAVA_HOME (
  echo Hay dat JAVA_HOME den thu muc cai JDK 21.
  exit /b 1
)
if not exist "%JAVA_HOME%\bin\javac.exe" (
  echo Khong tim thay javac.exe trong JAVA_HOME.
  exit /b 1
)
if not defined JAVAFX_LIB (
  echo Hay dat JAVAFX_LIB den thu muc lib cua JavaFX SDK 21 cho Windows.
  exit /b 1
)
if not exist "%JAVAFX_LIB%\javafx.controls.jar" (
  echo Khong tim thay thu vien JavaFX trong JAVAFX_LIB.
  exit /b 1
)
if not exist build mkdir build
"%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.fxml -d build src\*.java
if errorlevel 1 exit /b 1
set "TEAM_BUILD=%CD%\build"
if /i "%~1"=="--demo" (
  set "TEAM_DEMO_SOURCE=%CD%\demo"
  call :prepare_demo
  if errorlevel 1 exit /b 1
)
"%JAVA_HOME%\bin\java.exe" --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.fxml -cp "%TEAM_BUILD%" MainMenuWindow
exit /b %errorlevel%

:prepare_demo
set "TEAM_DEMO_DATA=%LOCALAPPDATA%\ExpenseTrackerOOP\Demo2026"
if not exist "%TEAM_DEMO_DATA%\" mkdir "%TEAM_DEMO_DATA%"
if not exist "%TEAM_DEMO_DATA%\spendings.csv" (
  copy /y "%TEAM_DEMO_SOURCE%\expenses-sep-nov-2026.csv" "%TEAM_DEMO_DATA%\spendings.csv" >nul
  if errorlevel 1 exit /b 1
)
if not exist "%TEAM_DEMO_DATA%\categories.txt" (
  copy /y "categories.txt" "%TEAM_DEMO_DATA%\categories.txt" >nul
  if errorlevel 1 exit /b 1
)
cd /d "%TEAM_DEMO_DATA%" || exit /b 1
echo Dang dung du lieu demo tai "%TEAM_DEMO_DATA%".
exit /b 0
