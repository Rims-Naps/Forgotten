@echo off
setlocal

set "JAVA_HOME=C:\Program Files\Zulu\zulu-8"
set "PATH=%JAVA_HOME%\bin;%PATH%"
cd /d "%~dp0"

call mvn package
if errorlevel 1 (
    echo Maven package failed.
    pause
    exit /b %ERRORLEVEL%
)

copy /Y "target\azura-server-1.0.jar" ".\azura-server-1.0.jar"
if errorlevel 1 (
    echo Failed to copy the built jar.
    pause
    exit /b %ERRORLEVEL%
)

echo Built and copied azura-server-1.0.jar.
pause