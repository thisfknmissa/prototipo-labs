package application.Modelo;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestión de la conexión a la base de datos Microsoft Access (.accdb)
 * utilizando la biblioteca UCanAccess.
 */
public final class ConexionBD {
    private static final String NOMBRE_BD = "ApartadosLabs.accdb";
    private static String rutaPersonalizada = null;
    private static Connection conexion = null;
    /** Envoltorio de la conexión compartida: ignora close() para que los DAO (try-with-resources) no la cierren. */
    private static Connection conexionCompartida = null;

    static {
        try {
            Class.forName("net.ucanaccess.jdbc.UcanaccessDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("Advertencia: Driver de UCanAccess no encontrado en el classpath: " + e.getMessage());
        }
    }

    private ConexionBD() { }

    /** Permite establecer una ruta personalizada al archivo .accdb si se requiere. */
    public static void setRutaPersonalizada(String ruta) {
        if (conexion != null) {
            cerrar();
        }
        rutaPersonalizada = ruta;
        migracionRevisada = false;
    }

    /** Obtiene la ruta física del archivo .accdb buscando en el directorio de trabajo y en carpetas conocidas del proyecto. */
    public static String getRutaBD() {
        if (rutaPersonalizada != null && !rutaPersonalizada.isBlank()) {
            return new File(rutaPersonalizada).getAbsolutePath();
        }
        File actual = new File(NOMBRE_BD);
        if (actual.exists()) {
            return actual.getAbsolutePath();
        }
        String userHome = System.getProperty("user.home");
        File enOneDrive = new File(userHome, "OneDrive/Escritorio/prototipo-labs/" + NOMBRE_BD);
        if (enOneDrive.exists()) {
            return enOneDrive.getAbsolutePath();
        }
        File enEscritorio = new File(userHome, "Escritorio/prototipo-labs/" + NOMBRE_BD);
        if (enEscritorio.exists()) {
            return enEscritorio.getAbsolutePath();
        }
        File enDesktop = new File(userHome, "Desktop/prototipo-labs/" + NOMBRE_BD);
        if (enDesktop.exists()) {
            return enDesktop.getAbsolutePath();
        }
        return actual.getAbsolutePath();
    }

    /**
     * Retorna una conexión activa a la base de datos Access.
     * Si el archivo .accdb no existe, UCanAccess lo creará automáticamente con newDatabaseVersion=V2010.
     */
    public static synchronized Connection getConnection() throws SQLException {
        if (conexion != null && !conexion.isClosed()) {
            return conexionCompartida;
        }

        String ruta = getRutaBD();
        String url = "jdbc:ucanaccess://" + ruta + ";newDatabaseVersion=V2010;memory=true";
        conexion = DriverManager.getConnection(url);
        conexionCompartida = envolverSinCierre(conexion);
        return conexionCompartida;
    }

    /**
     * Los DAO abren la conexión con try-with-resources; sin este envoltorio cada consulta cerraba la conexión
     * compartida y la siguiente tenía que volver a cargar toda la base .accdb. La conexión real solo se cierra con cerrar().
     */
    private static Connection envolverSinCierre(Connection real) {
        return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(), new Class<?>[] {Connection.class},
                (proxy, metodo, args) -> {
                    if (metodo.getName().equals("close")) {
                        return null;
                    }
                    try {
                        return metodo.invoke(real, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                });
    }

    /**
     * Verifica la existencia de las tablas del sistema y las crea automáticamente si aún no existen.
     */
    public static synchronized void inicializarTablas() {
        migrarFechasATexto();
        try (Connection con = getConnection();
             Statement st = con.createStatement()) {

            DatabaseMetaData meta = con.getMetaData();

            if (!existeTabla(meta, "Docentes")) {
                st.executeUpdate("CREATE TABLE Docentes (" +
                        "numEmpleado VARCHAR(20) PRIMARY KEY, " +
                        "nombre VARCHAR(100) NOT NULL, " +
                        "correo VARCHAR(100))");
                System.out.println("[BD] Tabla 'Docentes' creada exitosamente.");
            }

            if (!existeTabla(meta, "Espacios")) {
                st.executeUpdate("CREATE TABLE Espacios (" +
                        "id VARCHAR(20) PRIMARY KEY, " +
                        "nombre VARCHAR(100) NOT NULL, " +
                        "tipo VARCHAR(30) NOT NULL, " +
                        "ubicacion VARCHAR(100) NOT NULL, " +
                        "capacidad INT NOT NULL, " +
                        "equipamiento VARCHAR(255), " +
                        "responsable VARCHAR(100), " +
                        "activo YESNO NOT NULL)");
                System.out.println("[BD] Tabla 'Espacios' creada exitosamente.");
            }

            if (!existeTabla(meta, "Solicitudes")) {
                st.executeUpdate("CREATE TABLE Solicitudes (" +
                        "id INT PRIMARY KEY, " +
                        "idEspacio VARCHAR(20) NOT NULL, " +
                        "numEmpleadoDocente VARCHAR(20) NOT NULL, " +
                        "materia VARCHAR(100) NOT NULL, " +
                        "grupo VARCHAR(20) NOT NULL, " +
                        "alumnos INT NOT NULL, " +
                        "[fecha] VARCHAR(10) NOT NULL, " +
                        "horaInicio VARCHAR(8) NOT NULL, " +
                        "horaFin VARCHAR(8) NOT NULL, " +
                        "requerimientos VARCHAR(255), " +
                        "creadaEn VARCHAR(30), " +
                        "estado VARCHAR(30) NOT NULL, " +
                        "motivoRechazo VARCHAR(255), " +
                        "CONSTRAINT fk_sol_esp FOREIGN KEY (idEspacio) REFERENCES Espacios(id), " +
                        "CONSTRAINT fk_sol_doc FOREIGN KEY (numEmpleadoDocente) REFERENCES Docentes(numEmpleado))");
                System.out.println("[BD] Tabla 'Solicitudes' creada exitosamente.");
            }

            if (!existeTabla(meta, "Bloqueos")) {
                st.executeUpdate("CREATE TABLE Bloqueos (" +
                        "id INT PRIMARY KEY, " +
                        "idEspacio VARCHAR(20) NOT NULL, " +
                        "[fecha] VARCHAR(10) NOT NULL, " +
                        "horaInicio VARCHAR(8) NOT NULL, " +
                        "horaFin VARCHAR(8) NOT NULL, " +
                        "motivo VARCHAR(255) NOT NULL, " +
                        "CONSTRAINT fk_bloq_esp FOREIGN KEY (idEspacio) REFERENCES Espacios(id))");
                System.out.println("[BD] Tabla 'Bloqueos' creada exitosamente.");
            }

            if (!existeTabla(meta, "RegistrosUso")) {
                st.executeUpdate("CREATE TABLE RegistrosUso (" +
                        "idSolicitud INT PRIMARY KEY, " +
                        "horaEntrada VARCHAR(8), " +
                        "horaSalida VARCHAR(8), " +
                        "observaciones VARCHAR(255), " +
                        "CONSTRAINT fk_reg_sol FOREIGN KEY (idSolicitud) REFERENCES Solicitudes(id))");
                System.out.println("[BD] Tabla 'RegistrosUso' creada exitosamente.");
            }

            reinsertarDatosMigrados(con);

        } catch (SQLException e) {
            System.err.println("Error al inicializar las tablas de la base de datos: " + e.getMessage());
            e.printStackTrace();
        }
    }


    /**
     * UCanAccess 5.0.1 + Jackcess 3.0.1 (JDK 21) falla en cualquier UPDATE/DELETE sobre una tabla con columnas de fecha
     * ("LocalDateTime cannot be cast to Number"), por lo que aprobar o rechazar solicitudes nunca se guardaba.
     * Por eso Solicitudes y Bloqueos guardan fecha y creadaEn como texto ISO. Si el .accdb ya existía con el esquema
     * anterior (DATE/TIMESTAMP), se leen sus datos, el archivo viejo se conserva como respaldo
     * (ApartadosLabs_respaldo_AAAAMMDD_HHmmss.accdb) y se crea uno nuevo con los mismos datos.
     */
    private static void migrarFechasATexto() {
        // Solo se revisa una vez por ruta y antes de abrir la conexión compartida (UCanAccess guarda en caché
        // la base en memoria por ruta; si ya estuviera abierta, no se podría reemplazar el archivo).
        if (migracionRevisada || conexion != null) {
            return;
        }
        migracionRevisada = true;
        File archivo = new File(getRutaBD());
        if (!archivo.exists()) {
            return;
        }
        try {
            List<List<Object[]>> datos = new ArrayList<>();
            try (Connection con = DriverManager.getConnection(
                    "jdbc:ucanaccess://" + archivo.getAbsolutePath() + ";immediatelyReleaseResources=true");
                 Statement st = con.createStatement()) {
                DatabaseMetaData meta = con.getMetaData();
                if (!existeTabla(meta, "Solicitudes") || !columnaEsFecha(meta, "Solicitudes", "fecha")) {
                    return;
                }
                System.out.println("[BD] Esquema anterior detectado; migrando fechas a texto ISO...");
                datos.add(leerFilas(st, "SELECT numEmpleado, nombre, correo FROM Docentes", 3));
                datos.add(leerFilas(st, "SELECT id, nombre, tipo, ubicacion, capacidad, equipamiento, responsable, activo FROM Espacios", 8));
                List<Object[]> sol = leerFilas(st, "SELECT id, idEspacio, numEmpleadoDocente, materia, grupo, alumnos, [fecha], "
                        + "horaInicio, horaFin, requerimientos, creadaEn, estado, motivoRechazo FROM Solicitudes", 13);
                for (Object[] f : sol) {
                    f[6] = textoFecha(f[6]);
                    f[10] = textoFechaHora(f[10]);
                }
                datos.add(sol);
                List<Object[]> blo = leerFilas(st, "SELECT id, idEspacio, [fecha], horaInicio, horaFin, motivo FROM Bloqueos", 6);
                for (Object[] f : blo) f[2] = textoFecha(f[2]);
                datos.add(blo);
                datos.add(existeTabla(meta, "RegistrosUso")
                        ? leerFilas(st, "SELECT idSolicitud, horaEntrada, horaSalida, observaciones FROM RegistrosUso", 4)
                        : new ArrayList<>());
            }
            File viejo = archivo;
            String sello = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            File respaldo = new File(viejo.getParentFile(), viejo.getName().replaceAll("(?i)\\.accdb$", "") + "_respaldo_" + sello + ".accdb");
            java.nio.file.Files.move(viejo.toPath(), respaldo.toPath());
            System.out.println("[BD] Base anterior respaldada en " + respaldo.getName());
            datosAMigrar = datos;
        } catch (Exception e) {
            System.err.println("No se pudo migrar la base de datos al esquema nuevo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static List<List<Object[]>> datosAMigrar = null;
    private static boolean migracionRevisada = false;

    private static List<Object[]> leerFilas(Statement st, String sql, int columnas) throws SQLException {
        List<Object[]> filas = new ArrayList<>();
        try (ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Object[] f = new Object[columnas];
                for (int i = 0; i < columnas; i++) f[i] = rs.getObject(i + 1);
                filas.add(f);
            }
        }
        return filas;
    }

    private static void reinsertarDatosMigrados(Connection con) throws SQLException {
        if (datosAMigrar == null) return;
        List<List<Object[]>> d = datosAMigrar;
        datosAMigrar = null;
        insertarFilas(con, "INSERT INTO Docentes (numEmpleado, nombre, correo) VALUES (?,?,?)", d.get(0));
        insertarFilas(con, "INSERT INTO Espacios (id, nombre, tipo, ubicacion, capacidad, equipamiento, responsable, activo) VALUES (?,?,?,?,?,?,?,?)", d.get(1));
        insertarFilas(con, "INSERT INTO Solicitudes (id, idEspacio, numEmpleadoDocente, materia, grupo, alumnos, [fecha], "
                + "horaInicio, horaFin, requerimientos, creadaEn, estado, motivoRechazo) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)", d.get(2));
        insertarFilas(con, "INSERT INTO Bloqueos (id, idEspacio, [fecha], horaInicio, horaFin, motivo) VALUES (?,?,?,?,?,?)", d.get(3));
        insertarFilas(con, "INSERT INTO RegistrosUso (idSolicitud, horaEntrada, horaSalida, observaciones) VALUES (?,?,?,?)", d.get(4));
        System.out.println("[BD] Migración completada: " + d.get(0).size() + " docentes, " + d.get(1).size() + " espacios, "
                + d.get(2).size() + " solicitudes, " + d.get(3).size() + " bloqueos, " + d.get(4).size() + " registros de uso.");
    }

    private static void insertarFilas(Connection con, String sql, List<Object[]> filas) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (Object[] fila : filas) {
                for (int i = 0; i < fila.length; i++) ps.setObject(i + 1, fila[i]);
                ps.executeUpdate();
            }
        }
    }

    private static String textoFecha(Object v) {
        if (v == null) return null;
        if (v instanceof java.sql.Date d) return d.toLocalDate().toString();
        if (v instanceof java.sql.Timestamp t) return t.toLocalDateTime().toLocalDate().toString();
        return v.toString().length() >= 10 ? v.toString().substring(0, 10) : v.toString();
    }

    private static String textoFechaHora(Object v) {
        if (v == null) return null;
        if (v instanceof java.sql.Timestamp t) return t.toLocalDateTime().toString();
        if (v instanceof java.sql.Date d) return d.toLocalDate().atStartOfDay().toString();
        return v.toString();
    }

    private static boolean columnaEsFecha(DatabaseMetaData meta, String tabla, String columna) throws SQLException {
        try (ResultSet rs = meta.getColumns(null, null, null, null)) {
            while (rs.next()) {
                String t = rs.getString("TABLE_NAME");
                String c = rs.getString("COLUMN_NAME");
                if (t != null && c != null && t.equalsIgnoreCase(tabla) && c.equalsIgnoreCase(columna)) {
                    int tipo = rs.getInt("DATA_TYPE");
                    return tipo == Types.DATE || tipo == Types.TIMESTAMP || tipo == Types.TIME;
                }
            }
        }
        return false;
    }

    private static boolean existeTabla(DatabaseMetaData meta, String nombreTabla) throws SQLException {
        try (ResultSet rs = meta.getTables(null, null, null, new String[]{"TABLE"})) {
            while (rs.next()) {
                String tableName = rs.getString("TABLE_NAME");
                if (tableName != null && tableName.equalsIgnoreCase(nombreTabla)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Cierra la conexión si está abierta. */
    public static synchronized void cerrar() {
        if (conexion != null) {
            try {
                if (!conexion.isClosed()) {
                    conexion.close();
                }
            } catch (SQLException ignored) {
            } finally {
                conexion = null;
            }
        }
    }

    /** Comprueba si la base de datos responde correctamente. */
    public static boolean probarConexion() {
        try (Connection con = getConnection()) {
            return con != null && !con.isClosed();
        } catch (SQLException e) {
            System.err.println("Prueba de conexión falló: " + e.getMessage());
            return false;
        }
    }
}
