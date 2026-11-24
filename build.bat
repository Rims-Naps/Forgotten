@echo off
setlocal enabledelayedexpansion
:: Verify JDK paths exist
if not exist "C:\Program Files\Zulu\zulu-8\bin\java.exe" (
    echo ERROR: JDK 8 not found at expected path
    pause & exit /b 1
)
if not exist "C:\Program Files\Zulu\zulu-11\bin\java.exe" (
    echo ERROR: JDK 11 not found at expected path
    pause & exit /b 1
)
:: -------------------------------------------------------
:: Step 1: Build azura-client with JDK 8
:: -------------------------------------------------------
echo.
echo [1/3] Building azura-client with JDK 8...
set "JAVA_HOME=C:\Program Files\Zulu\zulu-8"
call mvn clean install -pl azura-client -DskipTests
if %ERRORLEVEL% neq 0 (
    echo ERROR: azura-client build failed
    pause & exit /b 1
)
:: -------------------------------------------------------
:: Step 2: Build azura-runelite with JDK 11
::         -am ensures azura-client is resolved from local .m2
::         (already installed in step 1, so it won't rebuild)
:: -------------------------------------------------------
echo.
echo [2/3] Building azura-runelite with JDK 11...
set "JAVA_HOME=C:\Program Files\Zulu\zulu-11"
call mvn clean install -pl azura-runelite -am -DskipTests
if %ERRORLEVEL% neq 0 (
    echo ERROR: azura-runelite build failed
    pause & exit /b 1
)
:: -------------------------------------------------------
:: Step 3: Build azura-server with JDK 8
::         Server has no dependency on client or runelite
::         so no -am needed
:: -------------------------------------------------------
echo.
echo [3/3] Building azura-server with JDK 8...
set "JAVA_HOME=C:\Program Files\Zulu\zulu-8"
call mvn clean install -pl azura-server -DskipTests
if %ERRORLEVEL% neq 0 (
    echo ERROR: azura-server build failed
    pause & exit /b 1
)
echo.
echo =============================================
echo All modules built successfully!
echo =============================================

:: -------------------------------------------------------
:: Step 4: Copy JARs from each target directory to the
::         root of their respective sub-project folders
:: -------------------------------------------------------
echo.
echo [4/4] Copying built JAR files to sub-project roots...
echo.

set "MODULES=azura-client azura-runelite azura-server"
set JAR_COUNT=0

for %%M in (%MODULES%) do (
    set "TARGET_DIR=%%M\target"
    set "DEST_DIR=%%M"

    if not exist "!TARGET_DIR!" (
        echo WARNING: target directory not found for %%M, skipping...
    ) else (
        set "FOUND=0"
        for %%F in ("!TARGET_DIR!\*.jar") do (
            :: Skip original- prefixed jars (Maven shade plugin intermediates)
            set "FNAME=%%~nxF"
            if "!FNAME:~0,9!" neq "original-" (
                echo   Copying %%~nxF  -^>  !DEST_DIR!\
                copy /Y "%%F" "!DEST_DIR!\%%~nxF" >nul
                set /a JAR_COUNT+=1
                set "JAR_!JAR_COUNT!=  [%%M]  %%~nxF"
                set "FOUND=1"
            )
        )
        if "!FOUND!"=="0" (
            echo WARNING: No JAR files found in !TARGET_DIR!
        )
    )
)

:: -------------------------------------------------------
:: Final summary
:: -------------------------------------------------------
echo.
echo =============================================
echo  Build + Copy Summary
echo =============================================
echo.
echo The following JAR files were built and moved:
echo.
for /l %%i in (1,1,%JAR_COUNT%) do echo !JAR_%%i!
echo.
echo =============================================
pause
