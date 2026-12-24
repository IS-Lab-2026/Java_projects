@echo off
cd /d "%~dp0"
if not exist build\classes mkdir build\classes
javac -encoding UTF-8 -cp "lib/*" -d build\classes src\stepup\*.java
if errorlevel 1 (
  echo.
  echo Could not compile. Check that the Java JDK is installed.
  pause
  exit /b 1
)
java -cp "build\classes;lib/*" stepup.Main
if errorlevel 1 pause
