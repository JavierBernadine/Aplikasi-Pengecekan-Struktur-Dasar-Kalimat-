@echo off
rem Menjalankan aplikasi GUI (otomatis build bila belum ada out\)
cd /d "%~dp0"
if not exist out call build.bat
java -cp out spok.Main %*
