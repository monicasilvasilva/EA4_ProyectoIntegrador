@echo off
REM Compila y ejecuta la aplicacion sin NetBeans.
REM Se usan rutas relativas porque la carpeta tiene espacios en el nombre.
cd /d "%~dp0"
if exist bin rmdir /s /q bin

javac -encoding UTF-8 -d bin -sourcepath src src\cafeteria\Main.java
if errorlevel 1 (
    echo.
    echo Error al compilar. Revise los mensajes de arriba.
    pause
    exit /b 1
)

java -cp "bin;lib\*" cafeteria.Main
if errorlevel 1 pause
