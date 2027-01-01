@echo off
rem Compiles and starts the program with the JDK only (Java 17 or newer).
cd /d "%~dp0"
if not exist out\main mkdir out\main
set P=src\main\java\com\todolist
set EXTRA=
if exist %P%\repository set EXTRA=%P%\repository\*.java %P%\repository\memory\*.java %P%\security\*.java
javac --release 17 -encoding UTF-8 -d out\main %P%\model\*.java %P%\service\*.java %P%\cli\*.java %P%\app\*.java %EXTRA%
if errorlevel 1 exit /b 1
java -cp out\main com.todolist.app.Main
