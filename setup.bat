@echo off
chcp 65001 >nul
echo ==================================
echo   Eternal Visual - Setup
echo ==================================
echo.
echo [1/3] Downloading Gradle Wrapper...

:: Download gradle-wrapper.jar
set "WRAPPER_URL=https://raw.githubusercontent.com/FabricMC/fabric-example-mod/1.21.4/gradle/wrapper/gradle-wrapper.jar"
set "WRAPPER_JAR=gradle\wrapper\gradle-wrapper.jar"

if not exist "%WRAPPER_JAR%" (
    echo Downloading gradle-wrapper.jar...
    powershell -Command "& {Invoke-WebRequest -Uri '%WRAPPER_URL%' -OutFile '%WRAPPER_JAR%'}"
)

echo [2/3] Setting up IntelliJ IDEA project...
call gradlew.bat idea

echo [3/3] Downloading dependencies...
call gradlew.bat downloadAssets downloadServer

echo.
echo ==================================
echo   Setup complete!
echo.
echo   Next steps:
echo   1. Open IntelliJ IDEA and import the project
echo   2. Run "gradlew genSources" to get Minecraft sources
echo   3. Run "gradlew build" to build the mod
echo ==================================
pause
