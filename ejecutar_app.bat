@echo off
chcp 65001 > nul
echo ========================================================
echo  Iniciando Prototipo de Apartado de Laboratorios (JavaFX)
echo  Base de Datos: Microsoft Access (ApartadosLabs.accdb)
echo ========================================================
rem Ruta del SDK de JavaFX: se puede definir la variable de entorno FX_PATH antes de ejecutar este archivo.
if not defined FX_PATH set FX_PATH=C:\Users\jmisa\.gemini\antigravity\scratch\javafx-sdk-21\javafx-sdk-21.0.12\lib
if not exist "%FX_PATH%" (
  echo No se encontro JavaFX en "%FX_PATH%".
  echo Defina la variable FX_PATH con la carpeta lib del SDK de JavaFX 21 y vuelva a ejecutar.
  pause
  exit /b 1
)
if not exist "bin" (
  echo No existe la carpeta bin. Compile el proyecto en Eclipse primero ^(Project ^> Build All^).
  pause
  exit /b 1
)
java --module-path "%FX_PATH%;lib" --add-modules javafx.controls,javafx.fxml,java.sql -cp "bin;lib\*" application.Principal
pause
