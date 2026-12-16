package cl.duoc.cineclubretro.dao;

import cl.duoc.cineclubretro.model.EstadoArriendo;
import cl.duoc.cineclubretro.model.TipoTitulo;
import cl.duoc.cineclubretro.model.TituloArriendo;

import java.sql.SQLException;
import java.util.List;

public interface TituloArriendoDAO {
    int insertar(TituloArriendo titulo) throws SQLException;
    List<TituloArriendo> listarTodos() throws SQLException;
    boolean actualizarEstado(int idTitulo, EstadoArriendo nuevoEstado) throws SQLException;
    boolean actualizar(TituloArriendo titulo) throws SQLException;
    boolean eliminar(int idTitulo) throws SQLException;
    int contarActivosPorSocio(int idSocio) throws SQLException;
    int contarActivosPorTipo(TipoTitulo tipoTitulo) throws SQLException;
}