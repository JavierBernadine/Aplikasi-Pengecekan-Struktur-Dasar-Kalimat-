@echo off
rem Kompilasi semua sumber ke folder out\ (butuh JDK 17 atau lebih baru)
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
javac -encoding UTF-8 -d out src\spok\*.java
if errorlevel 1 exit /b 1
echo Build selesai -^> out\
