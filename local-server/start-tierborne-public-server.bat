@echo off
cd /d "%~dp0"

tasklist /FI "IMAGENAME eq playit-agent.exe" 2>NUL | find /I "playit-agent.exe" >NUL
if errorlevel 1 start "Tierborne Public Tunnel" /D "%~dp0playit" "%~dp0playit\playit-agent.exe"

call "%~dp0run.bat"
