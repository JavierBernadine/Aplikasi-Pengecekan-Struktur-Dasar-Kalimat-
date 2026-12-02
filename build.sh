#!/bin/sh
# Kompilasi semua sumber ke folder out/  (butuh JDK 17 atau lebih baru)
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir out
javac -encoding UTF-8 -d out src/spok/*.java
echo "Build selesai -> out/"
