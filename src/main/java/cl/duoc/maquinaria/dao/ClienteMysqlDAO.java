package cl.duoc.maquinaria.dao;

import cl.duoc.maquinaria.conexion.ConexionBD;
import cl.duoc.maquinaria.model.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteMysqlDAO implements ClienteDAO {
    @Override public List<Cliente> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT id_cliente, nombre, telefono, correo FROM cliente ORDER BY nombre";
        List<Cliente> clientes = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) clientes.add(new Cliente(rs.getInt("id_cliente"),
                    rs.getString("nombre"), rs.getString("telefono"), rs.getString("correo")));
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudieron cargar los clientes. Revisa el esquema de TecnoFix.", e);
        }
        return clientes;
    }
}
