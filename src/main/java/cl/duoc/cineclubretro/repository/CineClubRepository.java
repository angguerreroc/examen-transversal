package cl.duoc.cineclubretro.repository;

import cl.duoc.cineclubretro.dao.SocioDAO;
import cl.duoc.cineclubretro.dao.SocioDAOImpl;
import cl.duoc.cineclubretro.dao.TituloArriendoDAO;
import cl.duoc.cineclubretro.dao.TituloArriendoDAOImpl;
import cl.duoc.cineclubretro.model.EstadoArriendo;
import cl.duoc.cineclubretro.model.Socio;
import cl.duoc.cineclubretro.model.TituloArriendo;
import cl.duoc.cineclubretro.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CineClubRepository {

    public record CatalogoItem(String nombrePelicula, String tipoSugerido, String detalleSugerido) {}

    private final SocioDAO socioDAO;
    private final TituloArriendoDAO tituloArriendoDAO;

    public CineClubRepository() {
        this.socioDAO = new SocioDAOImpl();
        this.tituloArriendoDAO = new TituloArriendoDAOImpl();
    }

    public List<Socio> obtenerSocios() throws SQLException {
        return socioDAO.listarTodos();
    }

    public List<TituloArriendo> obtenerTodosLosTitulos() throws SQLException {
        return tituloArriendoDAO.listarTodos();
    }

    public int registrarTitulo(TituloArriendo titulo) throws SQLException {
        return tituloArriendoDAO.insertar(titulo);
    }

    public boolean actualizarTitulo(TituloArriendo titulo) throws SQLException {
        return tituloArriendoDAO.actualizar(titulo);
    }

    public boolean cambiarEstadoTitulo(int idTitulo, EstadoArriendo nuevoEstado) throws SQLException {
        return tituloArriendoDAO.actualizarEstado(idTitulo, nuevoEstado);
    }

    public boolean eliminarTitulo(int idTitulo) throws SQLException {
        return tituloArriendoDAO.eliminar(idTitulo);
    }

    public List<CatalogoItem> obtenerCatalogoPeliculas() throws SQLException {
        String sql = """
                SELECT nombre_pelicula, tipo_sugerido, detalle_sugerido
                FROM catalogo_pelicula
                ORDER BY nombre_pelicula
                """;
        List<CatalogoItem> items = new ArrayList<>();

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                items.add(new CatalogoItem(
                        rs.getString("nombre_pelicula"),
                        rs.getString("tipo_sugerido"),
                        rs.getString("detalle_sugerido")
                ));
            }
        }
        return items;
    }

    // =========================================================================
    // NUEVOS MÉTODOS DE REGISTRO (SOCIOS, PELÍCULAS Y USUARIOS)
    // =========================================================================

    public void registrarSocio(String rut, String nombreCompleto, String telefono) throws SQLException {
        String sql = "INSERT INTO socio (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            ps.setString(2, nombreCompleto);
            ps.setString(3, telefono);
            ps.executeUpdate();
        }
    }

    public void registrarPelicula(String titulo, String genero, int anio, int stock) throws SQLException {
        // Adaptado a las columnas reales de catalogo_pelicula vistas en obtenerCatalogoPeliculas()
        String sql = "INSERT INTO catalogo_pelicula (nombre_pelicula, tipo_sugerido, detalle_sugerido) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, titulo);
            ps.setString(2, "ESTANDAR");
            ps.setString(3, genero + " (" + anio + ") - Stock: " + stock);
            ps.executeUpdate();
        }
    }

    public void registrarUsuario(String username, String password, String rol) throws SQLException {
        // Crea la tabla usuario automáticamente si aún no existe en cineclub_retro.sql
        String sqlCrearTabla = """
                CREATE TABLE IF NOT EXISTS usuario (
                    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
                    username VARCHAR(50) NOT NULL UNIQUE,
                    password VARCHAR(100) NOT NULL,
                    rol VARCHAR(30) NOT NULL
                )
                """;
        String sqlInsert = "INSERT INTO usuario (username, password, rol) VALUES (?, ?, ?)";

        try (Connection conn = ConexionBD.getConexion()) {
            try (PreparedStatement psTabla = conn.prepareStatement(sqlCrearTabla)) {
                psTabla.execute();
            }
            try (PreparedStatement psInsert = conn.prepareStatement(sqlInsert)) {
                psInsert.setString(1, username);
                psInsert.setString(2, password);
                psInsert.setString(3, rol);
                psInsert.executeUpdate();
            }
        }
    }
}