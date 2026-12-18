package cl.duoc.maquinaria.dao;

import cl.duoc.maquinaria.model.Cliente;
import java.util.List;

public interface ClienteDAO {
    List<Cliente> obtenerTodos() throws PersistenciaException;
}
