@echo off
setlocal
if /I "%~1"=="backend" goto backend
if /I "%~1"=="frontend" goto frontend

title KarenReserve Launcher
cd /d "%~dp0"
if not exist "backend\mvnw.cmd" goto wrongfolder
if not exist "frontend\package.json" goto wrongfolder

echo Checking MySQL Server...
powershell.exe -NoProfile -Command "$c=New-Object System.Net.Sockets.TcpClient; try { $c.Connect('127.0.0.1',3306); exit 0 } catch { exit 1 } finally { $c.Dispose() }"
if errorlevel 1 (
    echo MySQL is not running on port 3306.
    echo Start your MySQL80 service in Windows Services, then try again.
    pause
    exit /b 1
)

echo Starting KarenReserve...
echo Type your MySQL password when the backend window asks for it.
start "KarenReserve Backend" "%ComSpec%" /k call "%~f0" backend
start "KarenReserve Frontend" "%ComSpec%" /k call "%~f0" frontend

echo Waiting for both servers. The browser will open automatically.
powershell.exe -NoProfile -Command "$end=(Get-Date).AddMinutes(3); do { try { $null=Invoke-WebRequest -UseBasicParsing -Uri 'http://localhost:8080/api/tables' -TimeoutSec 2; $null=Invoke-WebRequest -UseBasicParsing -Uri 'http://localhost:5173/' -TimeoutSec 2; Start-Process 'http://localhost:5173'; exit 0 } catch { Start-Sleep -Seconds 2 } } while ((Get-Date) -lt $end); exit 1"
if errorlevel 1 (
    echo Could not confirm both servers started.
    echo Check the backend and frontend windows for errors.
    pause
)
exit /b

:backend
title KarenReserve Backend
cd /d "%~dp0backend"
powershell.exe -NoProfile -Command "$env:DB_USER='root'; $p=Read-Host 'Enter MySQL password' -AsSecureString; $env:DB_PASSWORD=([System.Net.NetworkCredential]::new('', $p)).Password; & '.\mvnw.cmd' 'spring-boot:run'"
exit /b

:frontend
title KarenReserve Frontend
cd /d "%~dp0frontend"
if not exist "node_modules\vite\bin\vite.js" (
    call npm.cmd install
    if errorlevel 1 exit /b 1
)
call npm.cmd run dev
exit /b

:wrongfolder
echo Please move START-KarenReserve.bat into the KarenReserve folder
echo alongside backend and frontend, then double-click it again.
pause
exit /b 1
