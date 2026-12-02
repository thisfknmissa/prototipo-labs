package application.Modelo;

import java.io.File;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;

/**
 * Script ejecutable independiente para crear automáticamente la base de datos Microsoft Access (.accdb)
 * y la estructura de tablas relacionales.
 */
public class GeneradorBD {

    public static void main(String[] args) {
        System.out.println("==========================================================");
        System.out.println("  GENERADOR AUTOMÁTICO DE BASE DE DATOS MICROSOFT ACCESS  ");
        System.out.println("==========================================================");

        String ruta = ConexionBD.getRutaBD();
        System.out.println("Ruta de destino: " + ruta);

        File archivoBD = new File(ruta);
        boolean existia = archivoBD.exists();
        if (existia) {
            System.out.println("El archivo ya existe. Se verificarán y crearán tablas faltantes.");
        } else {
            System.out.println("El archivo no existe. UCanAccess lo creará automáticamente...");
        }

        try {
            ConexionBD.inicializarTablas();

            try (Connection con = ConexionBD.getConnection()) {
                DatabaseMetaData meta = con.getMetaData();
                System.out.println("\nTablas disponibles en la base de datos:");
                try (ResultSet rs = meta.getTables(null, null, null, new String[]{"TABLE"})) {
                    int count = 0;
                    while (rs.next()) {
                        String name = rs.getString("TABLE_NAME");
                        if (!name.startsWith("MSys") && !name.startsWith("SYSTEM_")) {
                            System.out.println("  [+] " + name);
                            count++;
                        }
                    }
                    System.out.println("\nTotal de tablas operativas verificadas: " + count);
                }
            }

            System.out.println("\n✓ Base de datos generada e inicializada con éxito.");
            System.out.println("==========================================================");
        } catch (Exception e) {
            System.err.println("Error durante la generación de la base de datos:");
            e.printStackTrace();
        } finally {
            ConexionBD.cerrar();
        }
    }
}
