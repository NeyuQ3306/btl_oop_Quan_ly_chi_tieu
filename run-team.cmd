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
"%JAVA_HOME%\bin\java.exe" --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.fxml -cp build MainMenuWindow
exit /b %errorlevel%
