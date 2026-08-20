@echo off
setlocal
echo =======================================================
echo    Compiling and Launching Student Management System
echo =======================================================

if not exist bin mkdir bin

REM Compile all java sources
dir /s /b src\*.java > sources.txt
javac -d bin -sourcepath src @sources.txt
del sources.txt

if %errorlevel% neq 0 (
    echo Compilation failed!
    pause
    exit /b %errorlevel%
)

REM Run application
java -cp bin com.sms.Main

endlocal
