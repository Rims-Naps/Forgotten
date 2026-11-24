@echo off
setlocal
cd /d "%~dp0"
set "JAVA_HOME=C:\Program Files\Zulu\zulu-8"

echo Obfuscating Azura client...
pushd "%~dp0Azura-Client"
"%JAVA_HOME%\bin\java.exe" -jar "%~dp0Azura-Client\obfuscator\allatori.jar" "%~dp0Azura-Client\obfuscator\config.xml"
popd
if errorlevel 1 (
    echo Client obfuscation failed.
    pause
    exit /b 1
)

echo Obfuscating RuneLite client...
pushd "%~dp0azura-runelite"
"%JAVA_HOME%\bin\java.exe" -jar "%~dp0azura-runelite\obfuscator\allatori.jar" "%~dp0azura-runelite\obfuscator\config.xml"
popd
if errorlevel 1 (
    echo RuneLite obfuscation failed.
    pause
    exit /b 1
)

echo Both obfuscation tasks completed successfully.
pause
endlocal