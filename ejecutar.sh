#!/bin/sh
# Compila y ejecuta DUTS Wallet sin necesidad de NetBeans (requiere JDK 17 o superior)
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java') && java -cp out duts.Main
