#!/bin/sh
# Menjalankan aplikasi GUI (otomatis build bila belum ada out/)
cd "$(dirname "$0")"
[ -d out ] || ./build.sh
java -cp out spok.Main "$@"
