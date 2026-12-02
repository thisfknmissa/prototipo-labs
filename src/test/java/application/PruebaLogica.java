package application;

import application.Modelo.ConexionBD;
import application.Modelo.*;
import application.Modelo.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.*;
import java.util.List;

/** Verificaciones de la lógica del apartado de espacios (no requiere JavaFX). Ejecutar su método main. */
public class PruebaLogica {
    static int fallos = 0;
    static void ok(boolean c, String m) { System.out.println((c ? "OK    " : "FALLA ") + m); if (!c) fallos++; }
    static <T extends Throwable> void lanza(Class<T> tipo, Runnable r, String m) {
        try { r.run(); ok(false, m); } catch (Throwable t) { ok(tipo.isInstance(t), m); }
    }

    public static void main(String[] args) throws Exception {
        // Base temporal: la prueba no toca ApartadosLabs.accdb y se puede repetir las veces que sea necesario.
        Path temporal = Files.createTempDirectory("prueba-labs");
        ConexionBD.setRutaPersonalizada(temporal.resolve("Prueba.accdb").toString());
        Catalogo cat = new Catalogo();
        ApartadoService ap = new ApartadoService(cat);
        DatosDemo.cargar(cat, ap);

        System.out.println("== Catálogo de espacios ==");
        int antes = cat.getEspacios().size();
        Espacio nuevo = cat.agregarEspacio("S201", "Salón B-201", TipoEspacio.SALON, Edificios.CIVIL, 40, "", "");
        ok(cat.getEspacios().size() == antes + 1 && ap.getEspacios().contains(nuevo), "se pueden agregar salones y el apartado los ve");
        lanza(IllegalArgumentException.class, () -> cat.agregarEspacio("s201", "Otro", TipoEspacio.SALON, Edificios.CIVIL, 10, "", ""), "clave de espacio repetida se rechaza");

        System.out.println("== Apartado de espacios ==");
        Espacio lf = cat.getEspacios().get(0);
        ok(cat.getEspacios().stream().noneMatch(e -> e.getNombre().contains("Cómputo")), "no hay laboratorios de cómputo");
        Docente ana = cat.getDocentes().get(0);
        LocalDate dia = ap.getSolicitudes().get(0).getFecha();
        ok(!ap.validar(lf, dia, LocalTime.of(11, 0), LocalTime.of(13, 0), 15, null).isEmpty(), "traslape con apartado aprobado");
        ok(ap.validar(lf, dia, LocalTime.of(12, 0), LocalTime.of(14, 0), 15, null).isEmpty(), "horario contiguo válido");
        ok(!ap.validar(lf, dia, LocalTime.of(9, 0), LocalTime.of(10, 0), 10, null).isEmpty(), "bloqueo detectado");
        ok(!ap.validar(nuevo, dia, LocalTime.of(9, 0), LocalTime.of(10, 0), 41, null).isEmpty(), "capacidad de un salón nuevo");
        ok(ap.validar(nuevo, dia, LocalTime.of(9, 0), LocalTime.of(10, 0), 30, null).isEmpty(), "salón nuevo disponible");
        Solicitud n = ap.solicitar(lf, ana, "Redes", "4A", 20, dia, LocalTime.of(16, 0), LocalTime.of(18, 0), "");
        ap.aprobar(n);
        ap.registrarEntrada(n, LocalTime.of(16, 5)); ap.registrarSalida(n, LocalTime.of(17, 55), "ok");
        ok(n.getEstado() == EstadoSolicitud.REALIZADA, "entrada y salida dejan la solicitud Realizada");
        ok(ap.reporteUso(dia, dia).contains("Laboratorio de Física"), "reporte de uso");

        System.out.println("== Laboratorios seleccionables ==");
        for (String nombre : List.of("Laboratorio de Física", "Laboratorio de Robótica", "Laboratorio de Microprocesadores", "Laboratorio de Química", "Laboratorio de Redes"))
            ok(ap.getEspacios().stream().anyMatch(e -> e.getNombre().equals(nombre)), "disponible para elegir: " + nombre);
        Espacio redes = ap.getEspacios().stream().filter(e -> e.getNombre().equals("Laboratorio de Redes")).findFirst().orElseThrow();
        Espacio robotica = ap.getEspacios().stream().filter(e -> e.getNombre().equals("Laboratorio de Robótica")).findFirst().orElseThrow();
        ap.bloquear(robotica, dia, LocalTime.of(14, 0), LocalTime.of(16, 0), "Evento");
        ok(!ap.validar(robotica, dia, LocalTime.of(15, 0), LocalTime.of(16, 0), 10, null).isEmpty(), "se puede bloquear un horario en Robótica");
        ok(ap.validar(redes, dia, LocalTime.of(15, 0), LocalTime.of(16, 0), 10, null).isEmpty(), "el bloqueo de Robótica no afecta a Redes");
        Solicitud sr = ap.solicitar(redes, ana, "Redes I", "4B", 20, dia, LocalTime.of(15, 0), LocalTime.of(17, 0), "");
        ok(sr.getEspacio() == redes, "se puede solicitar apartado en Redes");

        System.out.println("== Edificios ==");
        for (String ed : Edificios.TODOS)
            ok(ap.getEspacios().stream().anyMatch(e -> ed.equals(e.getUbicacion()) && e.getTipo() == TipoEspacio.LABORATORIO), "hay laboratorios en " + ed);
        ok(ap.getEspacios().stream().allMatch(e -> Edificios.TODOS.contains(e.getUbicacion())), "todo espacio pertenece a una de las dos naves");
        lanza(IllegalArgumentException.class, () -> cat.agregarEspacio("X1", "Sin edificio", TipoEspacio.SALON, "", 10, "", ""), "un espacio sin edificio se rechaza");
        lanza(IllegalArgumentException.class, () -> cat.agregarEspacio("X2", "Otro edificio", TipoEspacio.SALON, "Edificio A", 10, "", ""), "un edificio distinto a las naves se rechaza");
        ok(ap.reporteUso(dia, dia).contains("Nave de Industrial"), "el reporte agrupa por nave");

        System.out.println("== No se presentó (registro de uso) ==");
        Solicitud p = ap.solicitar(lf, ana, "Óptica", "2B", 15, dia, LocalTime.of(19, 0), LocalTime.of(20, 0), "");
        lanza(IllegalStateException.class, () -> ap.marcarNoSePresento(p), "no se puede marcar una solicitud pendiente");
        ap.aprobar(p);
        ap.marcarNoSePresento(p);
        ok(p.getEstado() == EstadoSolicitud.NO_SE_PRESENTO, "apartado aprobado queda como No se presentó");
        ok(ap.aprobadasDelDia(dia).contains(p), "sigue visible en el registro de uso");
        ok(ap.validar(lf, dia, LocalTime.of(19, 0), LocalTime.of(20, 0), 15, null).isEmpty(), "el horario queda libre");
        lanza(IllegalStateException.class, () -> ap.registrarEntrada(p, LocalTime.of(19, 5)), "no se registra entrada tras No se presentó");
        lanza(IllegalStateException.class, () -> ap.marcarNoSePresento(n), "no se marca No se presentó si ya se realizó");

        System.out.println(fallos == 0 ? "\nTODAS LAS PRUEBAS PASARON" : "\nFALLOS: " + fallos);
        ConexionBD.cerrar();
        System.exit(fallos);
    }
}
