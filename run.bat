@echo off
setlocal EnableDelayedExpansion
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo Java JDK was not found. Install a JDK and add it to PATH.
    pause
    exit /b 1
)
where java >nul 2>nul
if errorlevel 1 (
    echo Java runtime was not found. Install a JDK and add it to PATH.
    pause
    exit /b 1
)

if not exist "lib\jcalendar-1.4.jar" (
    echo Missing dependency: lib\jcalendar-1.4.jar
    echo Run: powershell -NoProfile -ExecutionPolicy Bypass -File ".\fetch-libs.ps1"
    pause
    exit /b 1
)
if not exist "lib\sqlite-jdbc-3.45.3.0.jar" (
    echo Missing dependency: lib\sqlite-jdbc-3.45.3.0.jar
    echo Run: powershell -NoProfile -ExecutionPolicy Bypass -File ".\fetch-libs.ps1"
    pause
    exit /b 1
)
if not exist "lib\slf4j-api-2.0.12.jar" (
    echo Missing dependency: lib\slf4j-api-2.0.12.jar
    echo Run: powershell -NoProfile -ExecutionPolicy Bypass -File ".\fetch-libs.ps1"
    pause
    exit /b 1
)
if not exist "lib\slf4j-simple-2.0.12.jar" (
    echo Missing dependency: lib\slf4j-simple-2.0.12.jar
    echo Run: powershell -NoProfile -ExecutionPolicy Bypass -File ".\fetch-libs.ps1"
    pause
    exit /b 1
)
if not exist "lib\jbcrypt-0.4.jar" (
    echo Missing dependency: lib\jbcrypt-0.4.jar
    echo Run: powershell -NoProfile -ExecutionPolicy Bypass -File ".\fetch-libs.ps1"
    pause
    exit /b 1
)

if not exist "build\classes" mkdir "build\classes"

echo Compiling Railway Reservation System...
set "SOURCES="
for %%F in (src\Railway\*.java) do set "SOURCES=!SOURCES! %%F"
javac -encoding UTF-8 -cp "lib\*" -d "build\classes" %SOURCES%
if errorlevel 1 (
    echo.
    echo Compilation failed. Fix the errors shown above and try again.
    pause
    exit /b 1
)

echo Starting Railway Reservation System...
java -cp "build\classes;lib\*" Railway.Home
if errorlevel 1 (
    echo.
    echo The application could not start.
    pause
    exit /b 1
)
