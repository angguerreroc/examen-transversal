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
}