@echo off
rem Launches the Study Timer from source. Double-click this file or run "timer".
rem Uses the bundled Maven Wrapper, so Maven itself doesn't need to be installed.
cd /d "%~dp0"
call mvnw.cmd -q javafx:run
if errorlevel 1 (
    echo.
    echo The timer failed to start. See the messages above.
    pause
)
