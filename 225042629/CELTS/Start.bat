@echo off
cd /d "%~dp0"
java -cp "app/CELTS.jar;lib/mariadb.jar" celts.MainApp
if errorlevel 1 pause
