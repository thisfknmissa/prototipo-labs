package mx.edu.labs.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Guarda reportes como nombreBase_ddMMyyyy_HHmmss.txt (mismo criterio que el proyecto base de punto de venta). */
public final class Exportador {
    private Exportador() { }
    public static Path guardar(String contenido, String nombreBase, Path carpeta) throws IOException {
        String base = (nombreBase == null || nombreBase.isBlank()) ? "Reporte" : nombreBase.trim().replaceAll("[^A-Za-z0-9_\\-]", "_");
        String sello = DateTimeFormatter.ofPattern("ddMMyyyy_HHmmss").format(LocalDateTime.now());
        Files.createDirectories(carpeta);
        return Files.writeString(carpeta.resolve(base + "_" + sello + ".txt"), contenido);
    }
}
