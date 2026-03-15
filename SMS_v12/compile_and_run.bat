@echo off
title Student Management System v3.1 - EST Sidi Bennour
color 0A
echo.
echo  =====================================================
echo   Student Management System v3.1
echo   EST Sidi Bennour
echo  =====================================================
echo   What's new in v3.1:
echo     * Multi-user login system (roles: admin/student)
echo     * Admin can create/manage user accounts
echo     * Student role: read-only view
echo     * Users saved in: %%USERPROFILE%%\.sms_data\users_data.csv
echo  =====================================================
echo.

where javac >nul 2>&1
IF %ERRORLEVEL% NEQ 0 (
    echo  [ERROR] javac not found.
    echo  Install JDK 11+ from https://adoptium.net
    pause & exit /b 1
)

for /f "tokens=*" %%i in ('javac -version 2^>^&1') do echo  Java: %%i
echo.

if not exist "out" mkdir "out"
echo  Compiling 24 source files...
javac -encoding UTF-8 -d out src\*.java

IF %ERRORLEVEL% NEQ 0 (
    echo.
    echo  [FAILED] Compilation errors above.
    pause & exit /b 1
)

echo  [OK] Compilation successful!
echo.
echo  Default login: admin / admin123
echo  Create more users from: Dashboard ^> Manage Users ^> Create New User
echo.
java -cp out Main
pause
