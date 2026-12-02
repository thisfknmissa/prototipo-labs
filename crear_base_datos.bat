@echo off
chcp 65001 > nul
echo ========================================================
echo  Inicializando Base de Datos Microsoft Access (.accdb)
echo ========================================================
java -cp "bin;lib\*" application.Modelo.GeneradorBD
echo.
pause
