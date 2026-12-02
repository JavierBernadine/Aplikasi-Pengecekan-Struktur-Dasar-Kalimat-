@echo off
rem Menjalankan uji otomatis model
cd /d "%~dp0"
if not exist out call build.bat
java -cp out spok.TestModel
