@echo off
setlocal EnableExtensions EnableDelayedExpansion
chcp 65001 > nul
cd /d "%~dp0"

echo ========================================================
echo  Iniciando Prototipo de Apartado de Laboratorios (JavaFX)
echo  Base de Datos: Microsoft Access (ApartadosLabs.accdb)
echo ========================================================

rem --------------------------------------------------------
rem 1. Buscar Java 21 o superior en el equipo
rem --------------------------------------------------------
set "JAVA_EXE="
if defined JAVA_HOME call :TryJava "%JAVA_HOME%\bin\java.exe"
if not defined JAVA_EXE (
    for /f "delims=" %%J in ('where java 2^>nul') do call :TryJava "%%J"
)
if not defined JAVA_EXE call :SearchJavaDir "C:\Program Files\Java"
if not defined JAVA_EXE call :SearchJavaDir "C:\Program Files\Eclipse Adoptium"
if not defined JAVA_EXE call :SearchJavaDir "C:\Program Files\Microsoft"
if not defined JAVA_EXE call :SearchJavaDir "C:\Program Files\Zulu"
if not defined JAVA_EXE call :SearchJavaDir "C:\Program Files\BellSoft"
if not defined JAVA_EXE call :SearchJavaDir "C:\Program Files\Amazon Corretto"
if not defined JAVA_EXE (
    for /d %%D in ("%USERPROFILE%\.p2\pool\plugins\org.eclipse.justj.openjdk.hotspot.jre.full.win32.x86_64_2*") do (
        call :TryJava "%%D\jre\bin\java.exe"
    )
)

if not defined JAVA_EXE (
    echo.
    echo [ERROR] No se encontro Java 21 o superior en esta PC.
    echo Instale JDK 21+ ^(por ejemplo desde https://adoptium.net/^) o Eclipse con Java 21.
    pause
    exit /b 1
)

rem --------------------------------------------------------
rem 2. Buscar JavaFX 21 (o descargarlo una sola vez si falta)
rem --------------------------------------------------------
set "FX_CACHE=%LOCALAPPDATA%\prototipo-labs\javafx"
set "FX_FOUND="
if defined FX_PATH call :TryFx "%FX_PATH%"
if not defined FX_FOUND if defined PATH_TO_FX call :TryFx "%PATH_TO_FX%"
if not defined FX_FOUND call :TryFx "%~dp0javafx\lib"
if not defined FX_FOUND (
    for /d %%D in ("%~dp0javafx-sdk*") do call :TryFx "%%D\lib"
)
if not defined FX_FOUND (
    for /d %%D in ("%FX_CACHE%\javafx-sdk*") do call :TryFx "%%D\lib"
)
if not defined FX_FOUND call :SearchFxDir "C:\"
if not defined FX_FOUND call :SearchFxDir "C:\Program Files\Java"
if not defined FX_FOUND call :SearchFxDir "%USERPROFILE%"
if not defined FX_FOUND call :SearchFxDir "%USERPROFILE%\Downloads"
if not defined FX_FOUND call :SearchFxDir "%USERPROFILE%\Documents"

if not defined FX_FOUND (
    echo.
    echo No se encontro JavaFX 21 en esta PC.
    echo Descargando OpenJFX 21.0.5 en "%FX_CACHE%" ^(solo la primera vez^)...
    if not exist "%FX_CACHE%" mkdir "%FX_CACHE%"
    set "FX_ZIP=%FX_CACHE%\openjfx-21.0.5.zip"
    curl.exe -fL --progress-bar -o "!FX_ZIP!" "https://download2.gluonhq.com/openjfx/21.0.5/openjfx-21.0.5_windows-x64_bin-sdk.zip"
    if errorlevel 1 (
        echo.
        echo [ERROR] No se pudo descargar JavaFX 21 automaticamente.
        echo Descargue el SDK de JavaFX 21 para Windows y defina la variable FX_PATH hacia su carpeta lib.
        pause
        exit /b 1
    )
    echo Extrayendo JavaFX 21...
    tar.exe -xf "!FX_ZIP!" -C "%FX_CACHE%"
    del /q "!FX_ZIP!" > nul 2>&1
    for /d %%D in ("%FX_CACHE%\javafx-sdk*") do call :TryFx "%%D\lib"
)

if not defined FX_FOUND (
    echo.
    echo [ERROR] No se encontro la carpeta lib de JavaFX 21.
    pause
    exit /b 1
)
set "FX_PATH=%FX_FOUND%"

rem --------------------------------------------------------
rem 3. Compilar automaticamente si falta bin\ o esta incompleto
rem --------------------------------------------------------
if not exist "bin\application\Principal.class" (
    echo.
    echo Compilando el proyecto...
    if exist "bin" rmdir /s /q "bin"
    mkdir "bin"
    call :CompileProject
    if errorlevel 1 (
        echo.
        echo [ERROR] No se pudo compilar el proyecto automaticamente.
        echo Abra y compile el proyecto en Eclipse ^(Project ^> Build All^) o instale JDK 21+.
        pause
        exit /b 1
    )
)

rem Asegurar que los recursos FXML/CSS/imagen en bin esten actualizados
if not exist "bin\application\Vista" mkdir "bin\application\Vista"
copy /y "src\main\java\application\Vista\*" "bin\application\Vista\" > nul 2>&1

if /i "%~1"=="--compilar" (
    echo Compilacion lista.
    exit /b 0
)

rem --------------------------------------------------------
rem 4. Ejecutar aplicacion
rem --------------------------------------------------------
echo Java   : %JAVA_EXE%
echo JavaFX : %FX_PATH%
echo.
"%JAVA_EXE%" --module-path "%FX_PATH%;lib" --add-modules javafx.controls,javafx.fxml,java.sql -cp "bin;lib\*" application.Principal
if errorlevel 1 (
    echo.
    echo La aplicacion termino con errores.
    pause
    exit /b 1
)
exit /b 0

rem ================== Subrutinas ==================

:TryJava
if defined JAVA_EXE exit /b 0
set "CAND_JAVA=%~1"
if not exist "!CAND_JAVA!" exit /b 0
set "JVER="
for /f "usebackq tokens=3" %%V in (`""!CAND_JAVA!" -version 2>&1 | findstr /i "version""`) do set "JVER=%%~V"
if not defined JVER exit /b 0
for /f "tokens=1 delims=.-_" %%M in ("!JVER!") do set "JMAJ=%%M"
echo(!JMAJ!| findstr /r "^[0-9][0-9]*$" > nul || exit /b 0
if !JMAJ! GEQ 21 set "JAVA_EXE=!CAND_JAVA!"
exit /b 0

:SearchJavaDir
if defined JAVA_EXE exit /b 0
if not exist "%~1" exit /b 0
for /d %%D in ("%~1\jdk-2*" "%~1\jdk2*" "%~1\zulu-2*" "%~1\LibericaJDK-2*") do (
    call :TryJava "%%D\bin\java.exe"
)
exit /b 0

:TryFx
if defined FX_FOUND exit /b 0
if "%~1"=="" exit /b 0
if exist "%~1\javafx.controls.jar" set "FX_FOUND=%~1"
exit /b 0

:SearchFxDir
if defined FX_FOUND exit /b 0
if not exist "%~1" exit /b 0
for /d %%D in ("%~1\javafx*") do (
    call :TryFx "%%D\lib"
    if not defined FX_FOUND (
        for /d %%S in ("%%D\javafx-sdk*") do call :TryFx "%%S\lib"
    )
)
exit /b 0

:CompileProject
set "JAVAC_EXE="
for %%I in ("%JAVA_EXE%") do (
    if exist "%%~dpIjavac.exe" set "JAVAC_EXE=%%~dpIjavac.exe"
)
set "SRC_LIST=%TEMP%\prototipo_labs_sources.txt"
if exist "!SRC_LIST!" del /q "!SRC_LIST!"
for /f "delims=" %%F in ('dir /s /b "src\main\java\*.java"') do (
    set "SRC_FILE=%%F"
    set "SRC_FILE=!SRC_FILE:\=/!"
    echo "!SRC_FILE!">>"!SRC_LIST!"
)
if defined JAVAC_EXE (
    "!JAVAC_EXE!" -encoding UTF-8 --release 21 --module-path "%FX_PATH%;lib" -cp "lib\*" -d "bin" @"!SRC_LIST!"
    set "RC=!errorlevel!"
    del /q "!SRC_LIST!" > nul 2>&1
    exit /b !RC!
)
set "ECJ_JAR="
for %%J in ("%USERPROFILE%\.p2\pool\plugins\org.eclipse.jdt.core.compiler.batch_*.jar") do set "ECJ_JAR=%%J"
if defined ECJ_JAR (
    "%JAVA_EXE%" -jar "!ECJ_JAR!" -21 -encoding UTF-8 --module-path "%FX_PATH%;lib" -cp "lib\*" -d "bin" @"!SRC_LIST!"
    set "RC=!errorlevel!"
    del /q "!SRC_LIST!" > nul 2>&1
    exit /b !RC!
)
del /q "!SRC_LIST!" > nul 2>&1
exit /b 1
