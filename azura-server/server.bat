@echo off
setlocal

set "JAVA_HOME=C:\Program Files\Zulu\zulu-8"
set "PATH=%JAVA_HOME%\bin;%PATH%"
cd /d "%~dp0"

call mvn compile exec:java -Dexec.mainClass=com.ruse.GameServer -Dexec.args="%*"
set "EXIT_CODE=%ERRORLEVEL%"

pause
exit /b %EXIT_CODE%