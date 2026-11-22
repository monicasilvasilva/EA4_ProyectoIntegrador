package cafeteria.datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// Capa de datos: todo lo relacionado con JDBC está en esta clase.
// Los métodos lanzan las excepciones para que la ventana muestre el mensaje.
public class ConexionBD {

    // --- 1. Datos de conexión (MySQL de XAMPP) ---
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL = "jdbc:mysql://localhost:3306/cafeteria";
    private static final String USUARIO = "root";
    private static final String CONTRASENA = "";

    // --- 2. Abre una conexión nueva ---
    private Connection obtenerConexion() throws ClassNotFoundException, SQLException {
        Class.forName(DRIVER);   // Si falta el .jar del driver lanza ClassNotFoundException
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }

    // --- 3. Se llama al iniciar la aplicación ---
    // Prueba la conexión con una consulta simple y crea la tabla de pedidos si no existe.
    public String verificarConexion() throws ClassNotFoundException, SQLException {
        // try-with-resources: Connection, Statement y ResultSet se cierran solos
        try (Connection conexion = obtenerConexion();
             Statement sentencia = conexion.createStatement()) {

            sentencia.executeUpdate("CREATE TABLE IF NOT EXISTS pedidos ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "monto DECIMAL(10,2) NOT NULL, "
                    + "regla VARCHAR(60) NOT NULL, "
                    + "descuento DECIMAL(10,2) NOT NULL, "
                    + "total_final DECIMAL(10,2) NOT NULL, "
                    + "fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            try (ResultSet resultado = sentencia.executeQuery("SELECT COUNT(*) FROM pedidos")) {
                resultado.next();
                return "Conexión exitosa a la base de datos 'cafeteria' (MySQL)."
                        + "\nPedidos guardados hasta ahora: " + resultado.getInt(1);
            }
        }
    }

    // --- 4. Guarda un pedido con PreparedStatement (evita inyección SQL) ---
    public void guardarPedido(double monto, String regla, double descuento, double totalFinal)
            throws ClassNotFoundException, SQLException {
        String sql = "INSERT INTO pedidos (monto, regla, descuento, total_final) VALUES (?, ?, ?, ?)";
        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setDouble(1, monto);
            sentencia.setString(2, regla);
            sentencia.setDouble(3, descuento);
            sentencia.setDouble(4, totalFinal);
            sentencia.executeUpdate();
        }
    }
}
