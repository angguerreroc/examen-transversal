package cl.duoc.cineclubretro.dao;

import cl.duoc.cineclubretro.model.Socio;
import cl.duoc.cineclubretro.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SocioDAOImpl implements SocioDAO {

    @Override
    public int insertar(Socio socio) throws SQLException {
        String sql = "INSERT INTO socio (rut, nombre_completo, telefono) VALUES (?, ?, ?)";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, socio.getRut());
            ps.setString(2, socio.getNombreCompleto());
            ps.setString(3, socio.getTelefono());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                return 0;
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int idGenerado = rs.getInt(1);
                    socio.setIdSocio(idGenerado);
                    return idGenerado;
                }
            }
        }
        return 0;
    }

    @Override
    public Optional<Socio> buscarPorId(int idSocio) throws SQLException {
        String sql = "SELECT id_socio, rut, nombre_completo, telefono FROM socio WHERE id_socio = ?";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idSocio);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearSocio(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Socio> listarTodos() throws SQLException {
        String sql = "SELECT id_socio, rut, nombre_completo, telefono FROM socio ORDER BY nombre_completo";
        List<Socio> socios = new ArrayList<>();

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                socios.add(mapearSocio(rs));
            }
        }
        return socios;
    }

    @Override
    public boolean actualizar(Socio socio) throws SQLException {
        String sql = "UPDATE socio SET rut = ?, nombre_completo = ?, telefono = ? WHERE id_socio = ?";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, socio.getRut());
            ps.setString(2, socio.getNombreCompleto());
            ps.setString(3, socio.getTelefono());
            ps.setInt(4, socio.getIdSocio());
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        }
    }

    @Override
    public boolean eliminar(int idSocio) throws SQLException {
        String sql = "DELETE FROM socio WHERE id_socio = ?";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idSocio);
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        }
    }

    private Socio mapearSocio(ResultSet rs) throws SQLException {
        return new Socio(
                rs.getInt("id_socio"),
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );
    }
}