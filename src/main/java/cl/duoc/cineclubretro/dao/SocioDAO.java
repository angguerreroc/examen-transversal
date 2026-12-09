package cl.duoc.cineclubretro.dao;

import cl.duoc.cineclubretro.model.Socio;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface SocioDAO {
    int insertar(Socio socio) throws SQLException;
    Optional<Socio> buscarPorId(int idSocio) throws SQLException;
    List<Socio> listarTodos() throws SQLException;
    boolean actualizar(Socio socio) throws SQLException;
    boolean eliminar(int idSocio) throws SQLException;
}