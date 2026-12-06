@echo off
REM Compila y ejecuta DUTS Wallet sin necesidad de NetBeans (requiere JDK 17 o superior)
chcp 65001 >nul
if not exist out mkdir out
dir /s /b src\*.java > fuentes.txt
javac -encoding UTF-8 -d out @fuentes.txt
if errorlevel 1 (echo Error de compilacion & pause & exit /b 1)
del fuentes.txt
java -cp out duts.Main
