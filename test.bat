@echo off
setlocal
echo =======================================================
echo    Running SMS Automated Test Suite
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

REM Run test suite
java -cp bin com.sms.StudentManagementSystemTest

endlocal
