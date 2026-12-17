@echo off
chcp 1252 >nul
cd /d "%~dp0"
java -Dfile.encoding=Cp1252 -jar ControleEstoque.jar
pause
