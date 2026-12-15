package cl.duoc.cineclubretro.dao;

import cl.duoc.cineclubretro.repository.CineClubRepository.CatalogoItem;
import cl.duoc.cineclubretro.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CatalogoUsuarioDAOImpl implements CatalogoUsuarioDAO {

    @Override
    public List<CatalogoItem> listarCatalogoPeliculas() throws SQLException {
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

    @Override
    public boolean insertarPeliculaCatalogo(String titulo, String genero, int anio, int stock) throws SQLException {
        String sql = """
                INSERT INTO catalogo_pelicula (nombre_pelicula, anio_estreno, tipo_sugerido, detalle_sugerido, stock_disponible)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, titulo);
            ps.setInt(2, anio);
            ps.setString(3, "ESTANDAR");
            ps.setString(4, genero + " (" + anio + ")");
            ps.setInt(5, stock);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean insertarUsuario(String username, String password, String rol) throws SQLException {
        String sql = "INSERT INTO usuario (username, password, rol) VALUES (?, ?, ?)";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, rol);
            return ps.executeUpdate() > 0;
        }
    }
}