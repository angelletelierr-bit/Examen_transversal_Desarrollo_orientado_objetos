package cl.duoc.bicicletas.dao;

import cl.duoc.bicicletas.exception.BicicletaNoEncontradaException;
import cl.duoc.bicicletas.exception.CodigoDuplicadoException;
import cl.duoc.bicicletas.exception.PersistenciaException;
import cl.duoc.bicicletas.model.Bicicleta;
import cl.duoc.bicicletas.model.Convencional;
import cl.duoc.bicicletas.model.Electrica;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación concreta del DAO sobre SQLite.
 * Todas las sentencias son parametrizadas (PreparedStatement con "?").
 */
public class BicicletaDAOSQLite implements BicicletaDAO {

    private static final String SQL_LISTAR =
            "SELECT b.id, b.codigo, b.modelo, b.fecha_ingreso, t.nombre AS tipo, b.marchas, b.autonomia_km "
            + "FROM bicicleta b JOIN tipo_bicicleta t ON t.id = b.id_tipo "
            + "ORDER BY b.codigo";

    private static final String SQL_INSERTAR =
            "INSERT INTO bicicleta (codigo, modelo, fecha_ingreso, id_tipo, marchas, autonomia_km) "
            + "VALUES (?, ?, ?, (SELECT id FROM tipo_bicicleta WHERE nombre = ?), ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE bicicleta SET codigo = ?, modelo = ?, fecha_ingreso = ?, "
            + "id_tipo = (SELECT id FROM tipo_bicicleta WHERE nombre = ?), marchas = ?, autonomia_km = ? "
            + "WHERE id = ?";

    private static final String SQL_ELIMINAR = "DELETE FROM bicicleta WHERE id = ?";

    /** Código de error de SQLite cuando se viola una restricción (UNIQUE, CHECK, FK). */
    private static final int SQLITE_CONSTRAINT = 19;

    @Override
    public List<Bicicleta> listar() throws PersistenciaException {
        List<Bicicleta> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar bicicletas: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public Bicicleta insertar(Bicicleta bicicleta) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            asignarParametros(ps, bicicleta);
            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se insertó la bicicleta (filas afectadas: " + filas + ")");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    bicicleta.setId(claves.getLong(1));
                }
            }
            return bicicleta;
        } catch (SQLException e) {
            throw traducir(e, bicicleta.getCodigo(), "insertar");
        }
    }

    @Override
    public void actualizar(Bicicleta bicicleta) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            asignarParametros(ps, bicicleta);
            ps.setLong(7, bicicleta.getId());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new BicicletaNoEncontradaException(bicicleta.getId());
            }
        } catch (SQLException e) {
            throw traducir(e, bicicleta.getCodigo(), "actualizar");
        }
    }

    @Override
    public void eliminar(long id) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setLong(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new BicicletaNoEncontradaException(id);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------------

    /** Asigna los parámetros 1 a 6 comunes a INSERT y UPDATE. */
    private void asignarParametros(PreparedStatement ps, Bicicleta b) throws SQLException {
        ps.setString(1, b.getCodigo());
        ps.setString(2, b.getModelo());
        ps.setString(3, b.getFechaIngreso().toString()); // formato ISO yyyy-MM-dd
        ps.setString(4, b.getTipo());
        if (b instanceof Convencional c) {
            ps.setInt(5, c.getMarchas());
            ps.setNull(6, Types.INTEGER);
        } else if (b instanceof Electrica e) {
            ps.setNull(5, Types.INTEGER);
            ps.setInt(6, e.getAutonomiaKm());
        } else {
            throw new SQLException("Tipo de bicicleta no soportado: " + b.getClass().getSimpleName());
        }
    }

    /** Reconstruye la subclase correcta a partir de la columna tipo. */
    private Bicicleta mapear(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        String codigo = rs.getString("codigo");
        String modelo = rs.getString("modelo");
        LocalDate fecha = LocalDate.parse(rs.getString("fecha_ingreso"));
        String tipo = rs.getString("tipo");

        switch (tipo) {
            case Convencional.TIPO:
                return new Convencional(id, codigo, modelo, fecha, rs.getInt("marchas"));
            case Electrica.TIPO:
                return new Electrica(id, codigo, modelo, fecha, rs.getInt("autonomia_km"));
            default:
                throw new SQLException("Tipo desconocido en la base de datos: " + tipo);
        }
    }

    private PersistenciaException traducir(SQLException e, String codigo, String operacion) {
        String mensaje = e.getMessage() == null ? "" : e.getMessage();
        // & 0xFF: se queda con el código principal aunque el driver entregue el código extendido
        if ((e.getErrorCode() & 0xFF) == SQLITE_CONSTRAINT && mensaje.contains("UNIQUE")) {
            return new CodigoDuplicadoException(codigo);
        }
        return new PersistenciaException("Error al " + operacion + ": " + mensaje, e);
    }
}
