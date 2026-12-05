@echo off
chcp 65001 >nul
set AGENT=lib\jacoco\lib\jacocoagent.jar
set CLI=lib\jacoco\lib\jacococli.jar

echo === Compiling main sources ===
javac -encoding UTF-8 -d out src\cn\edu\whut\sept\zuul\*.java
if errorlevel 1 goto :error

echo === Compiling tests ===
javac -encoding UTF-8 -cp "out;lib\junit-platform-console-standalone-1.10.0.jar" -d test-out test\cn\edu\whut\sept\zuul\*.java
if errorlevel 1 goto :error

echo === Running tests with coverage ===
if exist jacoco.exec del jacoco.exec
java -javaagent:%AGENT%=destfile=jacoco.exec -jar lib\junit-platform-console-standalone-1.10.0.jar --class-path "out;test-out" --scan-class-path --details=tree
set TESTEXIT=%errorlevel%

echo === Generating coverage report ===
java -jar %CLI% report jacoco.exec --classfiles out --sourcefiles src --html coverage-report
if errorlevel 1 goto :error

echo.
echo Coverage report generated at: coverage-report\index.html
exit /b %TESTEXIT%

:error
echo Compilation or report generation failed.
exit /b 1
