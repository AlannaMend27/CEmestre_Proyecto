#!/bin/sh
# Compila el proyecto y genera cemestre.jar (ejecutable con java -jar). Requiere un JDK 17 o superior.
set -e
rm -rf out
mkdir -p out/classes
javac --release 17 -encoding UTF-8 -d out/classes $(find src -name '*.java')
printf 'Main-Class: cemestre.app.Main\n' > out/manifest.txt
jar cfm cemestre.jar out/manifest.txt -C out/classes .
echo "Listo: cemestre.jar"
