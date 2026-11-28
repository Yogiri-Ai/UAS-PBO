@echo off
cd /d "%~dp0"
if not exist out mkdir out
dir /s /B src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
del sources.txt
if %errorlevel% neq 0 (
    echo Kompilasi gagal!
    pause
    exit /b 1
)
start "" javaw -cp out finsim.app.MainApp
