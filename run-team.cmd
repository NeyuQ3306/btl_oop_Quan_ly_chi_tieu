@echo off
setlocal
cd /d "%~dp0"
if not defined JAVA_HOME (
  echo Set JAVA_HOME to your JDK 21 installation directory.
  exit /b 1
)
if not exist "%JAVA_HOME%\bin\javac.exe" (
  echo javac.exe not found under JAVA_HOME.
  exit /b 1
)
if not defined JAVAFX_LIB (
  echo Set JAVAFX_LIB to the lib directory of JavaFX SDK 21 for Windows.
  exit /b 1
)
if not exist "%JAVAFX_LIB%\javafx.controls.jar" (
  echo JavaFX controls JAR not found under JAVAFX_LIB.
  exit /b 1
)
if not exist build mkdir build
"%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.fxml -d build src\*.java
if errorlevel 1 exit /b 1
"%JAVA_HOME%\bin\java.exe" --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.fxml -cp build MainMenuWindow
exit /b %errorlevel%
