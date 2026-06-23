@echo off
setlocal
echo Compilando ImportEase Admin Desktop...
call mvn clean compile package -DskipTests
pause
