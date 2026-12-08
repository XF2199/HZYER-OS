@echo off
setlocal
cd /d "%~dp0"
echo ==============================================
echo       HZYEROS - APK BUILDER
echo ==============================================
call gradlew.bat --no-daemon clean assembleDebug
if errorlevel 1 (
  echo.
  echo BUILD FAILED. Read the Gradle error above.
  pause
  exit /b 1
)
if not exist "app\build\outputs\apk\debug\app-debug.apk" (
  echo APK output was not found.
  pause
  exit /b 1
)
copy /Y "app\build\outputs\apk\debug\app-debug.apk" "HZYEROS-debug.apk" >nul
echo.
echo BUILD SUCCESS.
echo APK: %cd%\HZYEROS-debug.apk
pause
