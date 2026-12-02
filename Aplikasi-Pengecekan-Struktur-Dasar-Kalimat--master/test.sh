#!/bin/sh
# Menjalankan uji otomatis model (CFG + parser)
cd "$(dirname "$0")"
[ -d out ] || ./build.sh
java -cp out spok.TestModel
