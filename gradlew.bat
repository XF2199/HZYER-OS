@echo off
setlocal
set GRADLE_VERSION=8.13
set DIST_ROOT=%USERPROFILE%\.win10-desktop-gradle
set DIST_DIR=%DIST_ROOT%\gradle-%GRADLE_VERSION%
set GRADLE_EXE=%DIST_DIR%\bin\gradle.bat
if not exist "%GRADLE_EXE%" (
  echo [Windows10 Desktop] Downloading Gradle %GRADLE_VERSION% ...
  if not exist "%DIST_ROOT%" mkdir "%DIST_ROOT%"
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip' -OutFile '%DIST_ROOT%\gradle.zip'; Expand-Archive -Force '%DIST_ROOT%\gradle.zip' '%DIST_ROOT%'"
  if errorlevel 1 exit /b 1
)
call "%GRADLE_EXE%" %*
exit /b %ERRORLEVEL%
