@echo off
title JobPilot Backend
call "%~dp0local-settings.bat"
cd /d "%~dp0backend"
echo Starting the JobPilot backend. Wait for the line "Started JobPilotApplication".
echo Keep this window open. Press Ctrl+C to stop it.
echo.
call mvn spring-boot:run
echo.
echo The backend has stopped. Scroll up to see why.
pause
