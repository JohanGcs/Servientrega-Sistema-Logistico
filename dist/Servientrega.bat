@echo off
REM ============================================================
REM  Servientrega - Sistema Logistico
REM  Lanzador del JAR ejecutable.
REM  Requiere Java 17 o superior instalado y en el PATH.
REM  La carpeta "recursos" debe estar junto a este archivo.
REM ============================================================
cd /d "%~dp0"
java -jar "Servientrega.jar"
if errorlevel 1 (
    echo.
    echo No se pudo iniciar. Verifique que Java 17+ este instalado.
    pause
)
