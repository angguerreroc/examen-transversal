package cl.duoc.cineclubretro.dao;

import cl.duoc.cineclubretro.repository.CineClubRepository.CatalogoItem;

import java.sql.SQLException;
import java.util.List;

public interface CatalogoUsuarioDAO {
    List<CatalogoItem> listarCatalogoPeliculas() throws SQLException;
    boolean insertarPeliculaCatalogo(String titulo, String genero, int anio, int stock) throws SQLException;
    boolean insertarUsuario(String username, String password, String rol) throws SQLException;
}