@echo off
setlocal
cd /d "%~dp0.."
where javac >nul 2>nul
if errorlevel 1 (
    echo ERROR: Install JDK 17 or newer and add its bin folder to PATH.
    exit /b 1
)
if not exist build\text-parser mkdir build\text-parser
javac -encoding UTF-8 -d build\text-parser src\KeywordClassifier.java src\VietnameseExpenseParser.java tests\VietnameseExpenseParserTest.java
if errorlevel 1 exit /b 1
java -cp build\text-parser VietnameseExpenseParserTest
exit /b %errorlevel%
