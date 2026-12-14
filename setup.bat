
@echo off
setlocal
cd /d "%~dp0REALITY-LINK-YOLO" || goto error

echo [1/4] Checking Python 3.12...

py -3.12-64 --version >nul 2>&1
if not errorlevel 1 goto venv

where pymanager >nul 2>&1
if not errorlevel 1 goto install_python

winget install --id 9NQ7512CXL7T -e --source msstore --accept-package-agreements --accept-source-agreements
if errorlevel 1 goto error

set "PATH=%LOCALAPPDATA%\Microsoft\WindowsApps;%PATH%"

:install_python
pymanager install 3.12-64 || goto error

:venv
echo [2/4] Creating virtual environment...

if exist ".venv\Scripts\python.exe" (
    ".venv\Scripts\python.exe" -c "import sys; assert sys.version_info[:2] == (3, 12) and sys.maxsize > 2**32"
    if not errorlevel 1 goto packages
)

py -3.12-64 -m venv --clear .venv
if errorlevel 1 (
    pymanager exec -V:3.12-64 -m venv --clear .venv
    if errorlevel 1 goto error
)

:packages
echo [3/4] Installing libraries...

.venv\Scripts\python.exe -m pip install -r requirements.txt || goto error

echo [4/4] Checking libraries...

.venv\Scripts\python.exe -c "import cv2; import torch; import torchvision; import ultralytics; import numpy; print('OK')" || goto error

echo Setup complete!
pause
exit /b 0

:error
echo Setup failed!
pause
exit /b 1
