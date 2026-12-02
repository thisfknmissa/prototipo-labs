package application.Modelo;

import application.Modelo.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

/** Datos FICTICIOS para demostrar el prototipo. */
public final class DatosDemo {
    private DatosDemo() { }

    public static void cargar(Catalogo cat, ApartadoService ap) {
        // Solo cargar datos demo si la base de datos está vacía
        if (!cat.getEspacios().isEmpty() || !cat.getDocentes().isEmpty()) {
            return;
        }
        // --- Catálogo compartido ---
        // Nave de Ing. Civil
        Espacio lf1 = cat.agregarEspacio("LF1", "Laboratorio de Física", TipoEspacio.LABORATORIO, Edificios.CIVIL, 20, "Osciloscopios", "Jefe de Física (demo)");
        cat.agregarEspacio("LQUI", "Laboratorio de Química", TipoEspacio.LABORATORIO, Edificios.CIVIL, 24, "Campanas de extracción, material de vidrio", "Jefa de Química (demo)");
        Espacio s101 = cat.agregarEspacio("S101", "Salón 101", TipoEspacio.SALON, Edificios.CIVIL, 35, "Proyector", "Control escolar (demo)");
        // Nave de Industrial
        cat.agregarEspacio("LROB", "Laboratorio de Robótica", TipoEspacio.LABORATORIO, Edificios.INDUSTRIAL, 20, "Brazos robóticos, kits Arduino", "Jefe de Robótica (demo)");
        cat.agregarEspacio("LMIC", "Laboratorio de Microprocesadores", TipoEspacio.LABORATORIO, Edificios.INDUSTRIAL, 18, "Kits de desarrollo, osciloscopios", "Jefe de Microprocesadores (demo)");
        cat.agregarEspacio("LRED", "Laboratorio de Redes", TipoEspacio.LABORATORIO, Edificios.INDUSTRIAL, 25, "Switches, routers, 25 PC", "Jefe de Redes (demo)");
        cat.agregarEspacio("AUD", "Auditorio", TipoEspacio.OTRO, Edificios.INDUSTRIAL, 150, "Sonido, proyector", "Dirección (demo)");
        Docente ana = cat.agregarDocente("D001", "Ana Ramírez (demo)", "ana@ejemplo.mx");
        Docente luis = cat.agregarDocente("D002", "Luis Hernández (demo)", "luis@ejemplo.mx");
        Docente maria = cat.agregarDocente("D003", "María Torres (demo)", "maria@ejemplo.mx");
        cat.agregarDocente("D004", "Jorge Salas (demo)", "jorge@ejemplo.mx");

        // --- Apartado de espacios ---
        LocalDate hoy = LocalDate.now();
        LocalDate d = hoy.getDayOfWeek() == DayOfWeek.SUNDAY ? hoy.plusDays(1) : hoy;
        ap.aprobar(ap.solicitar(lf1, ana, "Física II", "3A", 18, d, LocalTime.of(10, 0), LocalTime.of(12, 0), "Osciloscopios"));
        ap.aprobar(ap.solicitar(s101, luis, "Bases de Datos", "5B", 24, d, LocalTime.of(13, 0), LocalTime.of(15, 0), "Proyector"));
        ap.solicitar(s101, maria, "Estructuras de Datos", "3C", 22, d, LocalTime.of(10, 0), LocalTime.of(12, 0), "");
        ap.bloquear(lf1, d, LocalTime.of(8, 0), LocalTime.of(10, 0), "Mantenimiento de equipo");
    }
}
