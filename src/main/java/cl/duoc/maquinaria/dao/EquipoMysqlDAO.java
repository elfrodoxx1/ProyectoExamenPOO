package cl.duoc.maquinaria.dao;

import cl.duoc.maquinaria.conexion.ConexionBD;
import cl.duoc.maquinaria.model.Equipo;
import cl.duoc.maquinaria.model.Cliente;
import cl.duoc.maquinaria.model.EstadoReparacion;
import cl.duoc.maquinaria.model.Notebook;
import cl.duoc.maquinaria.model.PCEscritorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class EquipoMysqlDAO implements EquipoDAO {

    private static final int NOTEBOOK = 1;
    private static final int PC_ESCRITORIO = 2;
    private static final int MAX_EQUIPOS_POR_TIPO = 8;

    @Override
    public List<Equipo> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT r.id, r.codigo, r.id_tipo, r.marca, r.modelo, r.descripcion_falla, r.estado,
                       r.pulgadas_pantalla, r.estado_bateria, r.potencia_fuente, r.tipo_gabinete,
                       c.id_cliente, c.nombre AS cliente_nombre, c.telefono AS cliente_telefono,
                       c.correo AS cliente_correo
                FROM reparacion r JOIN cliente c ON c.id_cliente = r.id_cliente
                ORDER BY r.id
                """;
        List<Equipo> equipos = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet filas = sentencia.executeQuery()) {
            while (filas.next()) {
                equipos.add(leerEquipo(filas));
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw error("cargar las reparaciones", e);
        }
        return equipos;
    }

    @Override
    public void insertar(Equipo equipo) throws PersistenciaException {
        String sql = """
                INSERT INTO reparacion
                    (codigo, id_tipo, id_cliente, marca, modelo, descripcion_falla, estado,
                     pulgadas_pantalla, estado_bateria, potencia_fuente, tipo_gabinete)
                VALUES (NULL, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conexion = ConexionBD.getConnection()) {
            conexion.setAutoCommit(false);
            try {
                verificarLimitePorTipo(conexion, equipo, 0);
                int idCliente = guardarCliente(conexion, equipo.getCliente());
                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    asignarDatos(sentencia, equipo, idCliente);
                    sentencia.executeUpdate();
                    try (ResultSet claves = sentencia.getGeneratedKeys()) {
                        if (!claves.next()) {
                            throw new SQLException("La base de datos no devolvió el identificador de reparación.");
                        }
                        equipo.setId(claves.getInt(1));
                    }
                }
                equipo.setCodigo(codigoReparacion(equipo.getId()));
                actualizarCodigoReparacion(conexion, equipo);
                conexion.commit();
            } catch (PersistenciaException e) {
                rollback(conexion, e);
                throw e;
            } catch (SQLException | RuntimeException e) {
                rollback(conexion, e);
                throw error("registrar la reparación", e);
            }
        } catch (SQLException e) {
            throw error("registrar la reparación", e);
        }
    }

    @Override
    public void actualizar(Equipo equipo) throws PersistenciaException {
        String sql = """
                UPDATE reparacion
                SET id_tipo = ?, id_cliente = ?, marca = ?, modelo = ?, descripcion_falla = ?, estado = ?,
                    pulgadas_pantalla = ?, estado_bateria = ?, potencia_fuente = ?, tipo_gabinete = ?
                WHERE id = ?
                """;
        try (Connection conexion = ConexionBD.getConnection()) {
            conexion.setAutoCommit(false);
            try {
                verificarLimitePorTipo(conexion, equipo, equipo.getId());
                int idCliente = guardarCliente(conexion, equipo.getCliente());
                try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                    asignarDatos(sentencia, equipo, idCliente);
                    sentencia.setInt(11, equipo.getId());
                    if (sentencia.executeUpdate() == 0) {
                        throw new PersistenciaException("No se encontró la reparación que deseas actualizar.");
                    }
                }
                conexion.commit();
            } catch (PersistenciaException e) {
                rollback(conexion, e);
                throw e;
            } catch (SQLException | RuntimeException e) {
                rollback(conexion, e);
                throw error("actualizar la reparación", e);
            }
        } catch (SQLException e) {
            throw error("actualizar la reparación", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM reparacion WHERE id = ?";
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            if (sentencia.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró la reparación que deseas eliminar.");
            }
        } catch (SQLException e) {
            throw error("eliminar la reparación", e);
        }
    }

    private void verificarLimitePorTipo(Connection conexion, Equipo equipo, int idExcluir)
            throws SQLException, PersistenciaException {
        String sql = """
                SELECT COUNT(*) FROM reparacion
                WHERE id_tipo = ? AND estado <> ? AND id <> ?
                """;
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, tipoId(equipo));
            sentencia.setString(2, EstadoReparacion.FINALIZADO.toString());
            sentencia.setInt(3, idExcluir);
            try (ResultSet filas = sentencia.executeQuery()) {
                filas.next();
                if (filas.getInt(1) >= MAX_EQUIPOS_POR_TIPO
                        && equipo.getEstado() != EstadoReparacion.FINALIZADO) {
                    String tipo = equipo.getTipo().equals(Notebook.TIPO) ? "notebooks" : "PC de escritorio";
                    throw new PersistenciaException("La capacidad máxima es de 8 " + tipo + " no finalizados.");
                }
            }
        }
    }

    private Equipo leerEquipo(ResultSet fila) throws SQLException {
        EstadoReparacion estado = EstadoReparacion.desdeDescripcion(fila.getString("estado"));
        Equipo equipo = switch (fila.getInt("id_tipo")) {
            case NOTEBOOK -> new Notebook(fila.getString("marca"), fila.getString("modelo"),
                    fila.getString("descripcion_falla"), estado, fila.getDouble("pulgadas_pantalla"),
                    fila.getString("estado_bateria"));
            case PC_ESCRITORIO -> new PCEscritorio(fila.getString("marca"), fila.getString("modelo"),
                    fila.getString("descripcion_falla"), estado, fila.getInt("potencia_fuente"),
                    fila.getString("tipo_gabinete"));
            default -> throw new SQLException("Tipo de equipo fuera del catálogo esperado.");
        };
        equipo.setId(fila.getInt("id"));
        equipo.setCodigo(fila.getString("codigo"));
        equipo.setCliente(new Cliente(fila.getInt("id_cliente"), fila.getString("cliente_nombre"),
                fila.getString("cliente_telefono"), fila.getString("cliente_correo")));
        return equipo;
    }

    private void asignarDatos(PreparedStatement sentencia, Equipo equipo, int idCliente) throws SQLException {
        sentencia.setInt(1, tipoId(equipo));
        sentencia.setInt(2, idCliente);
        sentencia.setString(3, equipo.getMarca());
        sentencia.setString(4, equipo.getModelo());
        sentencia.setString(5, equipo.getDescripcionFalla());
        sentencia.setString(6, equipo.getEstado().toString());
        if (equipo instanceof Notebook notebook) {
            sentencia.setDouble(7, notebook.getPulgadasPantalla());
            sentencia.setString(8, notebook.getEstadoBateria());
            sentencia.setNull(9, Types.INTEGER);
            sentencia.setNull(10, Types.VARCHAR);
        } else if (equipo instanceof PCEscritorio pcEscritorio) {
            sentencia.setNull(7, Types.DECIMAL);
            sentencia.setNull(8, Types.VARCHAR);
            sentencia.setInt(9, pcEscritorio.getPotenciaFuente());
            sentencia.setString(10, pcEscritorio.getTipoGabinete());
        } else {
            throw new SQLException("Tipo de equipo fuera del catálogo esperado.");
        }
    }

    private int guardarCliente(Connection conexion, Cliente cliente) throws SQLException {
        if (cliente == null) throw new SQLException("La reparación debe tener un cliente asociado.");
        if (cliente.getId() > 0) return cliente.getId();
        String sql = "INSERT INTO cliente (nombre, telefono, correo) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getCorreo());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("MySQL no devolvió el identificador del cliente.");
                cliente.setId(keys.getInt(1));
                return cliente.getId();
            }
        }
    }

    private int tipoId(Equipo equipo) throws SQLException {
        if (equipo instanceof Notebook) {
            return NOTEBOOK;
        }
        if (equipo instanceof PCEscritorio) {
            return PC_ESCRITORIO;
        }
        throw new SQLException("Tipo de equipo fuera del catálogo esperado.");
    }

    private String codigoReparacion(int id) {
        return String.format("REP-%04d", id);
    }

    private void actualizarCodigoReparacion(Connection conexion, Equipo equipo) throws SQLException {
        try (PreparedStatement sentencia =
                     conexion.prepareStatement("UPDATE reparacion SET codigo = ? WHERE id = ?")) {
            sentencia.setString(1, equipo.getCodigo());
            sentencia.setInt(2, equipo.getId());
            sentencia.executeUpdate();
        }
    }

    private PersistenciaException error(String operacion, Exception causa) {
        String ayuda = "Revisa los datos de la base de datos TecnoFix.";
        if (causa instanceof SQLException sql && sql.getSQLState() != null
                && sql.getSQLState().startsWith("08")) {
            ayuda = "No hay conexión con MySQL. Verifica que el servicio esté iniciado.";
        }
        return new PersistenciaException("No se pudo " + operacion + ". " + ayuda, causa);
    }

    private void rollback(Connection conexion, Exception causa) {
        try {
            conexion.rollback();
        } catch (SQLException errorRollback) {
            causa.addSuppressed(errorRollback);
        }
    }
}
