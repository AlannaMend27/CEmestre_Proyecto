#!/bin/sh
# Compila el proyecto y corre las pruebas (desde la raiz del proyecto).
set -e
./build.sh
mkdir -p out/test
javac --release 17 -encoding UTF-8 -cp out/classes -d out/test $(find pruebas -name '*.java')
java -cp out/classes:out/test cemestre.PruebasCarga
