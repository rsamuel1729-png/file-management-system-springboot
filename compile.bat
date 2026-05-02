@echo off
echo ================================================
echo  Secure File Management System - Compilation
echo ================================================
echo.

echo Compiling Java files via Maven...
call mvn clean compile

if %errorlevel% equ 0 (
    echo.
    echo ================================================
    echo  Compilation Successful!
    echo ================================================
    echo.
    echo To run the application, execute: run.bat
    echo.
) else (
    echo.
    echo ================================================
    echo  Compilation Failed!
    echo ================================================
    echo Please check the error messages above.
    echo.
)

pause
