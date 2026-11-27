package cafeteria.persistencia;

import cafeteria.modelo.Pedido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// CRUD de la tabla "pedido" en SQLite.
// Todas las operaciones usan try-with-resources y PreparedStatement (evita inyección SQL).
public class RepositorioPedidoSqlite implements Repositorio<Pedido> {

    // CREATE / UPDATE: si el id ya existe lo reemplaza, si no, lo inserta
    @Override
    public void guardar(Pedido p) throws SQLException {
        String sql = "INSERT OR REPLACE INTO pedido (id, monto, regla, descuento, total_final, fecha) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.abrir();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            ps.setDouble(2, p.getMonto());
            ps.setString(3, p.getRegla());
            ps.setDouble(4, p.getDescuento());
            ps.setDouble(5, p.getTotalFinal());
            ps.setString(6, p.getFecha());
            ps.executeUpdate();
        }
    }

    // READ: busca un pedido por su id
    @Override
    public Optional<Pedido> buscarPorId(int id) throws SQLException {
        try (Connection cn = ConexionBD.abrir();
             PreparedStatement ps = cn.prepareStatement("SELECT * FROM pedido WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    // READ: lista todos los pedidos
    @Override
    public List<Pedido> listar() throws SQLException {
        List<Pedido> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.abrir();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM pedido ORDER BY id")) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    // DELETE: elimina un pedido por su id
    @Override
    public void eliminar(int id) throws SQLException {
        try (Connection cn = ConexionBD.abrir();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM pedido WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Calcula el siguiente id disponible
    @Override
    public int siguienteId() throws SQLException {
        try (Connection cn = ConexionBD.abrir();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(id), 0) + 1 FROM pedido")) {
            return rs.next() ? rs.getInt(1) : 1;
        }
    }

    // Convierte una fila de la tabla en un objeto Pedido
    private Pedido mapear(ResultSet rs) throws SQLException {
        return new Pedido(rs.getInt("id"), rs.getDouble("monto"), rs.getString("regla"),
                rs.getDouble("descuento"), rs.getDouble("total_final"), rs.getString("fecha"));
    }
}
