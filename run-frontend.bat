@echo off
title JobPilot Frontend
cd /d "%~dp0frontend"
if not exist node_modules (
  echo First run: installing the frontend packages. This takes a minute.
  call npm install
)
echo Starting the JobPilot frontend. Keep this window open. Press Ctrl+C to stop it.
echo.
call npm run dev
echo.
echo The frontend has stopped. Scroll up to see why.
pause
