@echo off
setlocal
cd /d "%~dp0.."
if not exist out mkdir out
if exist out\sources.txt del out\sources.txt
for /r src\main\java %%f in (*.java) do echo "%%f">>out\sources.txt
javac --release 17 -encoding UTF-8 -d out @out\sources.txt
if errorlevel 1 exit /b 1
java -cp out ru.edu.campus.App %*
