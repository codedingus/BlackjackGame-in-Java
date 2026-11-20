@echo off
echo ==========================================
echo   Building Native Windows App: Black Jack 
echo ==========================================

REM Ensure directories exist
if not exist target\classes mkdir target\classes
if not exist target\input mkdir target\input
if not exist dist mkdir dist

REM Compile Java
echo [1/4] Compiling Java classes...
javac -Xlint:all -d target\classes src\main\java\blackjack\*.java

REM Copy icon resource
if exist src\main\resources\icon.png copy /Y src\main\resources\icon.png target\classes\icon.png

REM Package JAR
echo [2/4] Packaging standalone JAR...
jar cfe target\input\Blackjack.jar blackjack.Main -C target\classes .
copy /Y target\input\Blackjack.jar target\Blackjack.jar

REM Run jpackage for Windows
echo [3/4] Running jpackage to create native Windows app...
jpackage ^
  --type app-image ^
  --dest dist ^
  --input target\input ^
  --name "Black Jack" ^
  --main-jar Blackjack.jar ^
  --main-class blackjack.Main ^
  --win-menu ^
  --win-shortcut ^
  --win-dir-chooser ^
  --app-version 1.0.0

echo ==========================================
echo   SUCCESS! Windows Native App:
echo   dist\Black Jack\Black Jack.exe
echo ==========================================

