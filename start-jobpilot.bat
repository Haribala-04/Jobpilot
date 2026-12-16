@echo off
rem Double-click this file to start JobPilot (backend + frontend) and open it in your browser.
rem Needs: MySQL running, and the database "jobpilot" already created.

start "JobPilot Backend" "%~dp0run-backend.bat"
start "JobPilot Frontend" "%~dp0run-frontend.bat"

echo Starting JobPilot. The browser opens in about 30 seconds.
echo If the page says it cannot reach the server, wait a little and refresh.
timeout /t 30 /nobreak >nul
start "" http://localhost:5173
