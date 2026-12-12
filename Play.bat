@echo off
cd /d "%~dp0"
if not exist build mkdir build
javac --release 21 -encoding UTF-8 -cp "lib/*" -d build src\packet\*.java
if errorlevel 1 goto failed
java --enable-native-access=ALL-UNNAMED -Djava.awt.headless=true -cp "build;lib/*" packet.Main
if errorlevel 1 java -cp "build;lib/*" packet.StandardWindow
if not errorlevel 1 exit /b
:failed
pause
