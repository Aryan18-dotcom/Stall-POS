@echo off
cd /d "%~dp0"
where py >nul 2>nul
if errorlevel 1 (
  echo Python launcher was not found. Install Python or use VS Code Live Server.
  pause
  exit /b 1
)
start "Nani's Rasoi POS Server" cmd /k py -m http.server 8080
timeout /t 2 >nul
start "" http://localhost:8080
