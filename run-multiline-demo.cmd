@echo off
setlocal
cd /d "%~dp0"
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0tools\start-trung-demo.ps1" -RequireSupplemental %*
exit /b %errorlevel%
