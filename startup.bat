@echo off
setlocal
:: File: startup.bat
title Server console log

:: Sets the working directory to the folder containing this batch file
cd /d "%~dp0"

set _JAVA_OPTIONS=

:: DISABLE_DISCORD: Set to true to skip the Discord bot AND tell the Java server not to connect to it.
set "DISABLE_DISCORD=true"

:: Paths and port (edit if your installs differ)
set "JAVA8=C:\Program Files\Zulu\zulu-8\bin\java.exe"
set "JAVA11=C:\Program Files\Zulu\zulu-11\bin\java.exe"
set "SERVER_PORT=43594"
set /a MAX_TRIES=90
set /a TRIES=0

:: Sanity checks so failures are visible instead of silent
if not exist "%JAVA8%" ( echo ERROR: Java 8 not found at "%JAVA8%" & pause & exit /b 1 )
if not exist "%JAVA11%" ( echo ERROR: Java 11 not found at "%JAVA11%" & pause & exit /b 1 )

:: Check the game port before starting any components.
for /f "tokens=5" %%P in ('netstat -ano ^| findstr /R /C:":%SERVER_PORT% .*LISTENING"') do (
  echo Port %SERVER_PORT% is already in use by PID %%P.
  echo Close the existing game server before running this launcher again.
  pause
  exit /b 1
)

:: Bot handling. The flag is passed to the server JVM so both sides agree.
if /i "%DISABLE_DISCORD%"=="true" (
  set "DISCORD_JVM_FLAG=-Ddiscord.enabled=false"
  echo Discord functionality is disabled.
) else (
  if not exist "%~dp0azura-discord-bot\.env" (
    echo ERROR: azura-discord-bot\.env is missing. Copy .env.example and configure it first.
    pause
    exit /b 1
  )
  for /f "usebackq tokens=1,* delims==" %%A in ("%~dp0azura-discord-bot\.env") do (
    if /i "%%A"=="WS_SECRET_KEY" set "WS_SECRET_KEY=%%B"
  )
  if not defined WS_SECRET_KEY (
    echo ERROR: WS_SECRET_KEY is missing from azura-discord-bot\.env.
    pause
    exit /b 1
  )
  set "DISCORD_JVM_FLAG=-Ddiscord.enabled=true"
  start "Azura Discord Bot" /d "%~dp0azura-discord-bot" cmd /k "npm run dev"
  echo Waiting for the Discord bot to start...
  timeout /t 15 /nobreak > NUL
)

:: Start the server from its own folder using Java 8.
pushd ".\azura-server"
  if not exist "azura-server-1.0.jar" (
    echo ERROR: azura-server\azura-server-1.0.jar is missing. Run build.bat first.
    popd
    pause
    exit /b 1
  )
  start /b "" "%JAVA8%" -Xmx2G -Xms2G %DISCORD_JVM_FLAG% -jar "azura-server-1.0.jar"
popd

:waitserver
  :: Wait until the server is listening before launching the client.
  netstat -an | findstr /R /C:":%SERVER_PORT% .*LISTENING" > NUL
  if %ERRORLEVEL% equ 0 goto serverup
  set /a TRIES+=1
  if %TRIES% geq %MAX_TRIES% (
    echo ERROR: Server did not open port %SERVER_PORT% in time. Check the log above.
    pause
    exit /b 1
  )
  echo Still waiting for the server to start PORT %SERVER_PORT%... [%TRIES%/%MAX_TRIES%]
  timeout 2 > NUL
  goto waitserver

:serverup
  for /f "tokens=5" %%P in ('netstat -ano ^| findstr /R /C:":%SERVER_PORT% .*LISTENING"') do set "SERVER_PID=%%P"
  echo Server is up! Launching the client...

:: Start the client from its own folder using Java 11 and wait for it to exit.
pushd ".\azura-runelite"
  if not exist "azura-runelite-1.0.jar" (
    echo ERROR: azura-runelite\azura-runelite-1.0.jar is missing. Run build.bat first.
    popd
    if defined SERVER_PID taskkill /PID %SERVER_PID% /T >NUL 2>&1
    pause
    exit /b 1
  )
  start /w "Aspect SC Client" "%JAVA11%" -Xmx1G -Xms1G -jar "azura-runelite-1.0.jar"
  set "CLIENT_EXIT=%ERRORLEVEL%"
popd

:: Stop only the server process started by this launcher.
if defined SERVER_PID (
  taskkill /PID %SERVER_PID% /T >NUL 2>&1
) else (
  echo WARNING: Could not determine the server PID; leaving it running.
)
:: Keep the console open so shutdown messages remain visible.
pause
exit /b %CLIENT_EXIT%
