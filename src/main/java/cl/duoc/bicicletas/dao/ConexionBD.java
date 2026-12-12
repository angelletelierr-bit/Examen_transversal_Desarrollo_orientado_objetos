package cl.duoc.bicicletas.dao;

import cl.duoc.bicicletas.exception.PersistenciaException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Clase centralizada de conexión: aquí (y solo aquí) están el driver
 * JDBC y la URL de la base de datos.
 */
public final class ConexionBD {

    private static final String DRIVER = "org.sqlite.JDBC";
    private static final String URL = "jdbc:sqlite:bicicletas.db";
    private static final String SCRIPT = "/db/bicicletas.sql";

    static {
        try {
            // Declara/carga explícitamente el controlador JDBC
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("No se encontró el driver JDBC " + DRIVER);
        }
    }

    private ConexionBD() {
        // Clase utilitaria: no se instancia
    }

    /** Abre una conexión nueva. Quien la pide es responsable de cerrarla. */
    public static Connection obtenerConexion() throws SQLException {
        Connection conexion = DriverManager.getConnection(URL);
        try (Statement st = conexion.createStatement()) {
            // SQLite trae las claves foráneas desactivadas por defecto
            st.execute("PRAGMA foreign_keys = ON");
        }
        return conexion;
    }

    /** Cierra cualquier recurso JDBC (Connection, Statement, ResultSet) sin propagar errores. */
    public static void cerrar(AutoCloseable recurso) {
        if (recurso == null) {
            return;
        }
        try {
            recurso.close();
        } catch (Exception e) {
            System.err.println("No se pudo cerrar el recurso: " + e.getMessage());
        }
    }

    /** Crea las tablas y los datos iniciales ejecutando el script SQL del proyecto. */
    public static void inicializarEsquema() throws PersistenciaException {
        String script = leerScript();
        Connection conexion = null;
        Statement st = null;
        try {
            conexion = obtenerConexion();
            st = conexion.createStatement();
            for (String sentencia : script.split(";")) {
                if (!sentencia.isBlank()) {
                    st.execute(sentencia);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo inicializar la base de datos: " + e.getMessage(), e);
        } finally {
            cerrar(st);
            cerrar(conexion);
        }
    }

    private static String leerScript() throws PersistenciaException {
        try (InputStream in = ConexionBD.class.getResourceAsStream(SCRIPT)) {
            if (in == null) {
                throw new PersistenciaException("No se encontró el script " + SCRIPT);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer el script SQL", e);
        }
    }
}
