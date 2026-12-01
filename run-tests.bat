@echo off
chcp 65001 >nul
echo === Compiling main sources ===
javac -encoding UTF-8 -d out src\cn\edu\whut\sept\zuul\*.java
if errorlevel 1 goto :error

echo === Compiling tests ===
javac -encoding UTF-8 -cp "out;lib\junit-platform-console-standalone-1.10.0.jar" -d test-out test\cn\edu\whut\sept\zuul\*.java
if errorlevel 1 goto :error

echo === Running tests ===
java -jar lib\junit-platform-console-standalone-1.10.0.jar --class-path "out;test-out" --scan-class-path --details=tree
goto :end

:error
echo Compilation failed.

:end
