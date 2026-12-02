@echo off
chcp 65001 > nul
echo ========================================================
echo  Iniciando Prototipo de Apartado de Laboratorios (JavaFX)
echo  Base de Datos: Microsoft Access (ApartadosLabs.accdb)
echo ========================================================
set FX_PATH=C:\Users\jmisa\.gemini\antigravity\scratch\javafx-sdk-21\javafx-sdk-21.0.12\lib
java --module-path "%FX_PATH%;lib" --add-modules javafx.controls,java.sql -cp "bin;lib\*" mx.edu.labs.ui.Main
pause
