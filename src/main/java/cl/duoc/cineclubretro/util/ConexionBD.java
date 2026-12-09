package cl.duoc.cineclubretro.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBD {
    private static final String HOST = "localhost";
    private static final String PUERTO = "3306";
    private static final String BD_NOMBRE = "cineclub_retro";
    private static final String USUARIO = "root";
    private static final String CONTRASENA = "";

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PUERTO + "/" + BD_NOMBRE
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";

    private ConexionBD() {
    }

    public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }

    public static void cerrarConexion(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexion: " + e.getMessage());
            }
        }
    }
}