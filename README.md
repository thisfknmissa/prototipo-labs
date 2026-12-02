# Prototipo JavaFX — Apartado de espacios y laboratorios

App con un solo módulo: **apartado de espacios** (laboratorios, salones u otros). Datos en memoria con información ficticia marcada como "(demo)"; sirve para validar pantallas y reglas con los usuarios, no es el sistema final.

## Roles
El docente **no usa el sistema**: sus datos (núm. de empleado, nombre, correo) están registrados y los toma el personal de laboratorio.
- **Auxiliar de Laboratorio:** solicita apartados eligiendo al docente, y en el **Registro de uso** anota la entrada y la salida o marca "No se presentó" cuando el docente no llega al apartado.
- **Jefe de Laboratorio:** se encarga de todo el sistema. Hace lo del auxiliar y además aprueba/rechaza solicitudes, administra docentes, espacios y bloqueos, y consulta reportes.

## Requisitos
- JDK 21 o superior y JavaFX 21 (controls) en el module path.

## Ejecutar (Eclipse, sin Maven)
Ejecutar `mx.edu.labs.ui.Main`: abre un menú principal (Ingresar, ¿Cómo funciona?, Pantalla completa, Salir) y de ahí se entra al login por rol. La hoja de estilos `estilos.css` está en el mismo paquete que `Ui.java` (`mx/edu/labs/ui`).
Si falla por no encontrarla: clic derecho al proyecto > Refresh (F5) y Project > Clean.

## Flujo sugerido para la demostración
Auxiliar > Solicitar apartado (elegir docente) en Laboratorio de Física hoy 10:00-12:00 (detecta traslape y sugiere horarios) > enviar uno válido > Jefe > Solicitudes > Aprobar > Registro de uso > Reportes.

## Estructura
- `model/` entidades · `service/` reglas de negocio (sin JavaFX) · `ui/` pantallas (`Shell` = marco con menú lateral, `Ui` = utilidades de estilo)
- `src/test/java/mx/edu/labs/PruebaLogica.java`: verificaciones de la lógica (ejecute su `main`; no requiere JavaFX)
