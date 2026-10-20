@echo off
setlocal
cd /d "%~dp0"
if not defined JAVA_HOME (
  echo Set JAVA_HOME to your JDK 21 directory.
  exit /b 1
)
if not exist "%JAVA_HOME%\bin\javac.exe" (
  echo javac.exe not found under JAVA_HOME.
  exit /b 1
)
if not exist build\tests mkdir build\tests
"%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 -sourcepath src -d build\tests tests\DataLayerTest.java
if errorlevel 1 exit /b 1
"%JAVA_HOME%\bin\java.exe" -cp build\tests DataLayerTest
exit /b %errorlevel%
