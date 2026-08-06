@echo off
setlocal ENABLEEXTENSIONS

REM set scpTARGET=mecool:tmp
set scpTARGET=vsuh@192.168.2.16:/tmp
set scpPRM=-P 22 -i %USERPROFILE%\.ssh\id_ed25519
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
    echo %%I done.
)

IF /I "%TASK%"=="Release" (
    echo scp %scpPRM% app\build\outputs\apk\Release\app-release.apk %scpTARGET%
    scp %scpPRM% app\build\outputs\apk\Release\app-release.apk %scpTARGET%  && echo Copied app-release.apk ==^> %scpTARGET%
    )

IF /I "%TASK%"=="Debug" (
    scp %scpPRM% app\build\outputs\apk\debug\app-debug.apk %scpTARGET%  && echo Copied app-debug.apk ==^> %scpTARGET%
    )