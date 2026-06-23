@echo off
setlocal
echo Iniciando ImportEase Admin Desktop en modo DEV...
if exist "%JAVA_HOME%\bin\java.exe" (
    echo JAVA_HOME detectado: %JAVA_HOME%
)
call mvn javafx:run
pause
