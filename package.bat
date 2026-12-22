@echo off
rem Builds a standalone Windows app at dist\Timer\Timer.exe (no Maven or terminal needed to run it).
rem Requires a JDK 17+ that includes jpackage.
setlocal
cd /d "%~dp0"

where jpackage >nul 2>&1
if errorlevel 1 (
    echo jpackage was not found. Install a JDK 17+ and make sure its bin folder is on PATH.
    pause
    exit /b 1
)

echo Building jar and running tests...
call mvnw.cmd -q -B clean package
if errorlevel 1 (
    echo Build failed.
    pause
    exit /b 1
)

rem Stage the app jar and its JavaFX dependencies in one folder
if exist target\jpackage-input rmdir /s /q target\jpackage-input
mkdir target\jpackage-input
copy /y target\timer-1.0.0.jar target\jpackage-input\ >nul
copy /y target\libs\*.jar target\jpackage-input\ >nul

rem jpackage refuses to overwrite an existing image
if exist dist\Timer rmdir /s /q dist\Timer

echo Packaging app image...
jpackage --type app-image ^
  --name Timer ^
  --app-version 1.0.0 ^
  --input target\jpackage-input ^
  --main-jar timer-1.0.0.jar ^
  --main-class com.studytimer.Launcher ^
  --dest dist
if errorlevel 1 (
    echo Packaging failed.
    pause
    exit /b 1
)

echo.
echo Done. Run dist\Timer\Timer.exe
endlocal
