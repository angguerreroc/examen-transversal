package cl.duoc.cineclubretro.repository;

import cl.duoc.cineclubretro.dao.SocioDAO;
import cl.duoc.cineclubretro.dao.SocioDAOImpl;
import cl.duoc.cineclubretro.dao.TituloArriendoDAO;
import cl.duoc.cineclubretro.dao.TituloArriendoDAOImpl;
import cl.duoc.cineclubretro.model.EstadoArriendo;
import cl.duoc.cineclubretro.model.Socio;
import cl.duoc.cineclubretro.model.TituloArriendo;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CineClubRepository {
    private final SocioDAO socioDAO;
    private final TituloArriendoDAO tituloDAO;
    private final List<TituloArriendo> cacheTitulos;

    public CineClubRepository() {
        this(new SocioDAOImpl(), new TituloArriendoDAOImpl());
    }

    public CineClubRepository(SocioDAO socioDAO, TituloArriendoDAO tituloDAO) {
        this.socioDAO = socioDAO;
        this.tituloDAO = tituloDAO;
        this.cacheTitulos = new ArrayList<>();
    }

    public int registrarSocio(Socio socio) throws SQLException {
        return socioDAO.insertar(socio);
    }

    public List<Socio> obtenerTodosLosSocios() throws SQLException {
        return socioDAO.listarTodos();
    }

    public Optional<Socio> buscarSocioPorId(int idSocio) throws SQLException {
        return socioDAO.buscarPorId(idSocio);
    }

    public int registrarTitulo(TituloArriendo titulo) throws SQLException {
        int id = tituloDAO.insertar(titulo);
        recargarTitulos();
        return id;
    }

    public List<TituloArriendo> obtenerTodosLosTitulos() throws SQLException {
        recargarTitulos();
        return List.copyOf(cacheTitulos);
    }

    public boolean cambiarEstadoTitulo(int idTitulo, EstadoArriendo nuevoEstado) throws SQLException {
        boolean actualizado = tituloDAO.actualizarEstado(idTitulo, nuevoEstado);
        if (actualizado) {
            recargarTitulos();
        }
        return actualizado;
    }

    public boolean actualizarTitulo(TituloArriendo titulo) throws SQLException {
        boolean ok = tituloDAO.actualizar(titulo);
        if (ok) {
            recargarTitulos();
        }
        return ok;
    }

    public boolean eliminarTitulo(int idTitulo) throws SQLException {
        boolean ok = tituloDAO.eliminar(idTitulo);
        if (ok) {
            recargarTitulos();
        }
        return ok;
    }

    private void recargarTitulos() throws SQLException {
        cacheTitulos.clear();
        cacheTitulos.addAll(tituloDAO.listarTodos());
    }
}