# Prototipo JavaFX — Apartado de espacios y laboratorios

App con un solo módulo: **apartado de espacios** (laboratorios, salones u otros). Los datos se guardan en una base de datos **Microsoft Access (`ApartadosLabs.accdb`)** mediante UCanAccess; la primera vez se cargan datos ficticios marcados como "(demo)". Sirve para validar pantallas y reglas con los usuarios, no es el sistema final.

## Roles
El docente **no usa el sistema**: sus datos (núm. de empleado, nombre, correo) están registrados y los toma el personal de laboratorio.
- **Auxiliar de Laboratorio:** solicita apartados eligiendo al docente, y en el **Registro de uso** anota la entrada y la salida o marca "No se presentó" cuando el docente no llega al apartado.
- **Jefe de Laboratorio:** se encarga de todo el sistema. Hace lo del auxiliar y además aprueba/rechaza solicitudes, administra docentes, espacios y bloqueos, y consulta reportes.

## Requisitos
- JDK 21 o superior y JavaFX 21 (controls) en el module path.
- Los `.jar` de `lib/` (UCanAccess, Jackcess, HSQLDB, commons) en el classpath. El archivo `ApartadosLabs.accdb` debe estar en la carpeta desde la que se ejecuta el programa; si no existe, se crea solo.

## Base de datos
- `Solicitudes` y `Bloqueos` guardan `fecha` (y `creadaEn`) como **texto ISO** (`2026-12-01`). Con UCanAccess 5.0.1 + JDK 21, cualquier UPDATE sobre una tabla con columnas DATE/TIMESTAMP falla (`LocalDateTime cannot be cast to Number`), así que aprobar o rechazar no se guardaba.
- Si se abre una base con el esquema anterior, se migra sola: conserva todos los datos y deja el archivo viejo como `ApartadosLabs_respaldo_AAAAMMDD_HHmmss.accdb`.
- `crear_base_datos.bat` (o `application.Modelo.GeneradorBD`) crea/verifica las tablas sin abrir la interfaz.

## Ejecutar (Eclipse, sin Maven)
Ejecutar `application.Principal` (o abrir `ejecutar_app.bat`): abre la aplicación principal con el menú y el acceso por rol. La hoja de estilos `estilos.css` y la vista `Vista.fxml` están en `src/main/java/application/Vista`.
Si falla por no encontrarla: clic derecho al proyecto > Refresh (F5) y Project > Clean.

## Flujo sugerido para la demostración
Auxiliar > Solicitar apartado (elegir docente) en Laboratorio de Física hoy 10:00-12:00 (detecta traslape y sugiere horarios) > enviar uno válido > Jefe > Solicitudes > Aprobar > Registro de uso > Reportes.

## Estructura
- `application/` (`Principal.java`) · `application/Modelo/` (entidades, DAOs, reglas de negocio y conexión Access) · `application/Controlador/` (`CPrincipal`, `CVista`) · `application/Vista/` (`Vista.fxml`, `estilos.css`) · `application/Librerias/` (`Franja`, `ListCrud`)
- `src/test/java/application/PruebaLogica.java`: verificaciones de la lógica (ejecute su `main`; no requiere JavaFX; usa una base temporal y no modifica `ApartadosLabs.accdb`)
