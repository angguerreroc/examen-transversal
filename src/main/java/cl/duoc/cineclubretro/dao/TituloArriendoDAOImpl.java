package cl.duoc.cineclubretro.dao;

import cl.duoc.cineclubretro.model.EdicionColeccionista;
import cl.duoc.cineclubretro.model.EstadoArriendo;
import cl.duoc.cineclubretro.model.FormatoEstandar;
import cl.duoc.cineclubretro.model.FormatoPelicula;
import cl.duoc.cineclubretro.model.Socio;
import cl.duoc.cineclubretro.model.TipoEdicion;
import cl.duoc.cineclubretro.model.TipoTitulo;
import cl.duoc.cineclubretro.model.TituloArriendo;
import cl.duoc.cineclubretro.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TituloArriendoDAOImpl implements TituloArriendoDAO {

    @Override
    public int insertar(TituloArriendo titulo) throws SQLException {
        String sqlBase = """
                INSERT INTO titulo_arriendo (codigo, nombre_pelicula, dias_arriendo, estado, tipo_titulo, id_socio)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConexion()) {
            conn.setAutoCommit(false);
            try {
                int idGenerado;
                try (PreparedStatement ps = conn.prepareStatement(sqlBase, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, titulo.getCodigo());
                    ps.setString(2, titulo.getNombrePelicula());
                    ps.setInt(3, titulo.getDiasArriendo());
                    ps.setString(4, titulo.getEstado().getEtiquetaSql());
                    ps.setString(5, titulo.getTipoTitulo().getValorSql());
                    ps.setInt(6, titulo.getSocio().getIdSocio());

                    int filasAfectadas = ps.executeUpdate();
                    if (filasAfectadas == 0) {
                        throw new SQLException("No se inserto ninguna fila en titulo_arriendo.");
                    }

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("No se obtuvo el ID generado para titulo_arriendo.");
                        }
                        idGenerado = rs.getInt(1);
                        titulo.setIdTitulo(idGenerado);
                    }
                }

                insertarDetalleSubtipo(conn, idGenerado, titulo);
                conn.commit();
                return idGenerado;
            } catch (SQLException ex) {
                conn.rollback();
                if ("23000".equals(ex.getSQLState()) || ex.getErrorCode() == 1062) {
                    throw new SQLException("El codigo '" + titulo.getCodigo() + "' ya existe en la base de datos.", ex);
                }
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public List<TituloArriendo> listarTodos() throws SQLException {
        String sql = """
                SELECT t.id_titulo, t.codigo, t.nombre_pelicula, t.dias_arriendo, t.estado, t.tipo_titulo,
                       s.id_socio, s.rut, s.nombre_completo, s.telefono,
                       fe.formato, fe.estreno_reciente,
                       ec.tipo_edicion, ec.material_extra
                FROM titulo_arriendo t
                INNER JOIN socio s ON t.id_socio = s.id_socio
                LEFT JOIN formato_estandar fe ON t.id_titulo = fe.id_titulo
                LEFT JOIN edicion_coleccionista ec ON t.id_titulo = ec.id_titulo
                ORDER BY t.id_titulo DESC
                """;

        List<TituloArriendo> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearTitulo(rs));
            }
        }
        return lista;
    }

    @Override
    public boolean actualizarEstado(int idTitulo, EstadoArriendo nuevoEstado) throws SQLException {
        String sql = "UPDATE titulo_arriendo SET estado = ? WHERE id_titulo = ?";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado.getEtiquetaSql());
            ps.setInt(2, idTitulo);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean actualizar(TituloArriendo titulo) throws SQLException {
        String sqlBase = """
                UPDATE titulo_arriendo
                SET nombre_pelicula = ?, dias_arriendo = ?, estado = ?, id_socio = ?
                WHERE id_titulo = ?
                """;

        try (Connection conn = ConexionBD.getConexion()) {
            conn.setAutoCommit(false);
            try {
                int filasBase;
                try (PreparedStatement ps = conn.prepareStatement(sqlBase)) {
                    ps.setString(1, titulo.getNombrePelicula());
                    ps.setInt(2, titulo.getDiasArriendo());
                    ps.setString(3, titulo.getEstado().getEtiquetaSql());
                    ps.setInt(4, titulo.getSocio().getIdSocio());
                    ps.setInt(5, titulo.getIdTitulo());
                    filasBase = ps.executeUpdate();
                }

                if (filasBase == 0) {
                    throw new SQLException("No se encontro el titulo a actualizar con ID: " + titulo.getIdTitulo());
                }

                actualizarDetalleSubtipo(conn, titulo);
                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public boolean eliminar(int idTitulo) throws SQLException {
        String sql = "DELETE FROM titulo_arriendo WHERE id_titulo = ?";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idTitulo);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public int contarActivosPorSocio(int idSocio) throws SQLException {
        String sql = "SELECT COUNT(*) FROM titulo_arriendo WHERE id_socio = ? AND estado <> 'Devuelto'";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSocio);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    @Override
    public int contarActivosPorTipo(TipoTitulo tipoTitulo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM titulo_arriendo WHERE tipo_titulo = ? AND estado <> 'Devuelto'";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tipoTitulo.getValorSql());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private void insertarDetalleSubtipo(Connection conn, int idTitulo, TituloArriendo titulo) throws SQLException {
        if (titulo instanceof FormatoEstandar estandar) {
            String sqlEstandar = """
                    INSERT INTO formato_estandar (id_titulo, formato, estreno_reciente)
                    VALUES (?, ?, ?)
                    """;
            try (PreparedStatement ps = conn.prepareStatement(sqlEstandar)) {
                ps.setInt(1, idTitulo);
                ps.setString(2, estandar.getFormato().getValorSql());
                ps.setBoolean(3, estandar.isEstrenoReciente());
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("No se inserto el detalle de formato_estandar.");
                }
            }
        } else if (titulo instanceof EdicionColeccionista coleccionista) {
            String sqlColeccionista = """
                    INSERT INTO edicion_coleccionista (id_titulo, tipo_edicion, material_extra)
                    VALUES (?, ?, ?)
                    """;
            try (PreparedStatement ps = conn.prepareStatement(sqlColeccionista)) {
                ps.setInt(1, idTitulo);
                ps.setString(2, coleccionista.getTipoEdicion().getValorSql());
                ps.setBoolean(3, coleccionista.isMaterialExtra());
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("No se inserto el detalle de edicion_coleccionista.");
                }
            }
        }
    }

    private void actualizarDetalleSubtipo(Connection conn, TituloArriendo titulo) throws SQLException {
        if (titulo instanceof FormatoEstandar estandar) {
            String sql = "UPDATE formato_estandar SET formato = ?, estreno_reciente = ? WHERE id_titulo = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, estandar.getFormato().getValorSql());
                ps.setBoolean(2, estandar.isEstrenoReciente());
                ps.setInt(3, titulo.getIdTitulo());
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("No se actualizo el detalle de formato_estandar.");
                }
            }
        } else if (titulo instanceof EdicionColeccionista coleccionista) {
            String sql = "UPDATE edicion_coleccionista SET tipo_edicion = ?, material_extra = ? WHERE id_titulo = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, coleccionista.getTipoEdicion().getValorSql());
                ps.setBoolean(2, coleccionista.isMaterialExtra());
                ps.setInt(3, titulo.getIdTitulo());
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("No se actualizo el detalle de edicion_coleccionista.");
                }
            }
        }
    }

    private TituloArriendo mapearTitulo(ResultSet rs) throws SQLException {
        Socio socio = new Socio(
                rs.getInt("id_socio"),
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );

        int idTitulo = rs.getInt("id_titulo");
        String codigo = rs.getString("codigo");
        String nombrePelicula = rs.getString("nombre_pelicula");
        int diasArriendo = rs.getInt("dias_arriendo");
        EstadoArriendo estado = EstadoArriendo.fromSql(rs.getString("estado"));
        TipoTitulo tipoTitulo = TipoTitulo.fromSql(rs.getString("tipo_titulo"));

        if (tipoTitulo == TipoTitulo.COLECCIONISTA) {
            TipoEdicion tipoEdicion = TipoEdicion.fromSql(rs.getString("tipo_edicion"));
            boolean materialExtra = rs.getBoolean("material_extra");
            return new EdicionColeccionista(
                    idTitulo, codigo, nombrePelicula, diasArriendo, estado, socio, tipoEdicion, materialExtra
            );
        } else {
            FormatoPelicula formato = FormatoPelicula.fromSql(rs.getString("formato"));
            boolean estrenoReciente = rs.getBoolean("estreno_reciente");
            return new FormatoEstandar(
                    idTitulo, codigo, nombrePelicula, diasArriendo, estado, socio, formato, estrenoReciente
            );
        }
    }
}