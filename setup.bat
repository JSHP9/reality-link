
@echo off
setlocal

cd /d "%~dp0REALITY-LINK-YOLO" || goto error

set "PATH=%LOCALAPPDATA%\Microsoft\WindowsApps;%PATH%"

if not exist "requirements.txt" goto error

echo [1/4] Checking Python 3.12...

py -V:3.12-64 -c "import sys, struct; assert sys.version_info[:2] == (3, 12) and struct.calcsize('P') == 8; print('PYTHON_OK')" 2>nul | findstr /x /c:"PYTHON_OK" >nul
if "%errorlevel%"=="0" goto venv

where pymanager >nul 2>&1
if "%errorlevel%"=="0" goto install_python

echo Installing Python Install Manager...

winget install --id 9NQ7512CXL7T -e --source msstore --accept-package-agreements --accept-source-agreements

where pymanager >nul 2>&1
if not "%errorlevel%"=="0" goto error

:install_python
echo Installing Python 3.12...

pymanager install 3.12-64
if not "%errorlevel%"=="0" goto error

:venv
echo [2/4] Creating virtual environment...

call :check_venv
if "%errorlevel%"=="0" goto packages

py -V:3.12-64 -m venv --clear .venv

call :check_venv
if "%errorlevel%"=="0" goto packages

echo Retrying with Python Install Manager...

pymanager exec -V:3.12-64 -m venv --clear .venv

call :check_venv
if not "%errorlevel%"=="0" goto error

:packages
echo [3/4] Installing libraries...

if not exist ".venv\Scripts\python.exe" goto error

".venv\Scripts\python.exe" -m pip install -r requirements.txt
if not "%errorlevel%"=="0" goto error

echo [4/4] Checking libraries...

".venv\Scripts\python.exe" -c "import cv2; import torch; import torchvision; import ultralytics; import numpy; print('LIBRARIES_OK')" | findstr /x /c:"LIBRARIES_OK"

if not "%errorlevel%"=="0" goto error

echo.
echo Setup complete!
pause
exit /b 0

:check_venv
if not exist ".venv\Scripts\python.exe" exit /b 1

".venv\Scripts\python.exe" -c "import sys, struct; assert sys.version_info[:2] == (3, 12) and struct.calcsize('P') == 8 and sys.prefix != sys.base_prefix; print('VENV_OK')" 2>nul | findstr /x /c:"VENV_OK" >nul

exit /b %errorlevel%

:error
echo.
echo Setup failed!
pause
exit /b 1
