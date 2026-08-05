@echo off
setlocal ENABLEEXTENSIONS

set TASK=%*
if "%TASK%"=="" set TASK=Debug
echo Running: gradlew assemble%TASK% log in file build-%TASK%.log
call gradlew clean assemble%TASK%  --info 2>&1 1> build-%TASK%.log
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Build failed with exit code %ERRORLEVEL%.
    exit /b %ERRORLEVEL%
)
echo.
echo [SUCCESS] Build completed.
echo APK file(s) location:
for /r app\build\outputs\apk\%TASK% %%I in (*.apk) do (
    echo %%I
)
::    keytool -printcert -jarfile %%I

IF /I "%TASK%"=="Release" (
    scp app\build\outputs\apk\Release\app-release.apk mecool:tmp
    echo "Copied app-release.apk ==> mecool:tmp"
    )

IF /I "%TASK%"=="Debug" (
    scp app\build\outputs\apk\debug\app-debug.apk mecool::tmp
    echo "Copied app-debug.apk ==> mecool:tmp"
    )