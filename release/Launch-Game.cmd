@echo off
cd /d "%~dp0"
java -jar Doodle-Jump-Adventure.jar
if errorlevel 1 pause
