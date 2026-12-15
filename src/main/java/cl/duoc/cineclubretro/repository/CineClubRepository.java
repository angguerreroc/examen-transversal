package cl.duoc.cineclubretro.repository;

import cl.duoc.cineclubretro.dao.CatalogoUsuarioDAO;
import cl.duoc.cineclubretro.dao.CatalogoUsuarioDAOImpl;
import cl.duoc.cineclubretro.dao.SocioDAO;
import cl.duoc.cineclubretro.dao.SocioDAOImpl;
import cl.duoc.cineclubretro.dao.TituloArriendoDAO;
import cl.duoc.cineclubretro.dao.TituloArriendoDAOImpl;
import cl.duoc.cineclubretro.model.EstadoArriendo;
import cl.duoc.cineclubretro.model.Socio;
import cl.duoc.cineclubretro.model.TituloArriendo;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public class CineClubRepository {

    public record CatalogoItem(String nombrePelicula, String tipoSugerido, String detalleSugerido) {}

    private final SocioDAO socioDAO;
    private final TituloArriendoDAO tituloArriendoDAO;
    private final CatalogoUsuarioDAO catalogoUsuarioDAO;

    public CineClubRepository() {
        this(new SocioDAOImpl(), new TituloArriendoDAOImpl(), new CatalogoUsuarioDAOImpl());
    }

    public CineClubRepository(
            SocioDAO socioDAO,
            TituloArriendoDAO tituloArriendoDAO,
            CatalogoUsuarioDAO catalogoUsuarioDAO
    ) {
        this.socioDAO = Objects.requireNonNull(socioDAO, "SocioDAO es obligatorio.");
        this.tituloArriendoDAO = Objects.requireNonNull(tituloArriendoDAO, "TituloArriendoDAO es obligatorio.");
        this.catalogoUsuarioDAO = Objects.requireNonNull(catalogoUsuarioDAO, "CatalogoUsuarioDAO es obligatorio.");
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
        return catalogoUsuarioDAO.listarCatalogoPeliculas();
    }

    public int registrarSocio(String rut, String nombreCompleto, String telefono) throws SQLException {
        Socio nuevoSocio = new Socio(rut, nombreCompleto, telefono);
        return socioDAO.insertar(nuevoSocio);
    }

    public boolean registrarPelicula(String titulo, String genero, int anio, int stock) throws SQLException {
        return catalogoUsuarioDAO.insertarPeliculaCatalogo(titulo, genero, anio, stock);
    }

    public boolean registrarUsuario(String username, String password, String rol) throws SQLException {
        return catalogoUsuarioDAO.insertarUsuario(username, password, rol);
    }
}