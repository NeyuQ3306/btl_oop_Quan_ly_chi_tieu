@echo off
setlocal
cd /d "%~dp0.."
where javac >nul 2>nul
if errorlevel 1 (
    echo ERROR: Install JDK 17 or newer and add its bin folder to PATH.
    exit /b 1
)
if not exist build\text-parser mkdir build\text-parser
javac -encoding UTF-8 -d build\text-parser src\KeywordClassifier.java src\VietnameseExpenseParser.java src\TextExpenseParser.java src\TextExpenseDraft.java src\ExpenseCsvStore.java src\CSVReader.java src\CsvCodec.java src\AtomicFiles.java src\ReceiptDraft.java src\ReceiptItemDraft.java src\ReceiptService.java tests\VietnameseExpenseParserTest.java tests\TextExpenseBatchTest.java tests\TextExpenseParserIntegrationTest.java
if errorlevel 1 exit /b 1
java -cp build\text-parser VietnameseExpenseParserTest
if errorlevel 1 exit /b 1
java -cp build\text-parser TextExpenseBatchTest
if errorlevel 1 exit /b 1
java -cp build\text-parser TextExpenseParserIntegrationTest
exit /b %errorlevel%
