package cafeteria.persistencia;

import cafeteria.modelo.Identificable;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

// Repositorio genérico: define las operaciones CRUD para cualquier entidad con id.
// Cada tabla tiene su propia clase que lo implementa (por ejemplo RepositorioPedidoSqlite).
public interface Repositorio<T extends Identificable> {

    void guardar(T entidad) throws SQLException;              // Create y Update

    Optional<T> buscarPorId(int id) throws SQLException;      // Read (uno)

    List<T> listar() throws SQLException;                     // Read (todos)

    void eliminar(int id) throws SQLException;                // Delete

    int siguienteId() throws SQLException;
}
