@echo off
cd /d "%~dp0REALITY-LINK-YOLO" || goto error

if not exist ".venv\Scripts\python.exe" (
    python -m venv .venv || goto error
)

.venv\Scripts\python.exe -m pip install -r requirements.txt || goto error

echo Setup complete!
pause
exit /b 0

:error
echo Setup failed!
pause
exit /b 1