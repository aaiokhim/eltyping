@echo off
setlocal
cd /d "%~dp0"
powershell.exe -NoProfile -NonInteractive -Command "Start-Process -FilePath $env:ComSpec -WindowStyle Hidden -ArgumentList '/d /c call gradlew.bat :app:run --console=plain > zRun.log 2>&1'"
exit /b %errorlevel%
