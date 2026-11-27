package cafeteria.persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// Conexión a la base de datos SQLite.
// SQLite guarda todo en el archivo cafeteria.db (se crea solo) y no pide usuario ni contraseña.
public final class ConexionBD {

    // --- 1. Datos de conexión ---
    private static final String DRIVER = "org.sqlite.JDBC";
    private static final String URL = "jdbc:sqlite:cafeteria.db";

    private ConexionBD() {
        // Solo tiene métodos estáticos
    }

    // --- 2. Abre una conexión nueva ---
    public static Connection abrir() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    // --- 3. Se llama al iniciar la aplicación ---
    // Carga el driver, crea la tabla si no existe y hace una consulta simple.
    public static String inicializar() throws ClassNotFoundException, SQLException {
        Class.forName(DRIVER);   // Si falta el .jar del driver lanza ClassNotFoundException

        // try-with-resources: Connection, Statement y ResultSet se cierran solos
        try (Connection conexion = abrir();
             Statement sentencia = conexion.createStatement()) {

            sentencia.execute("CREATE TABLE IF NOT EXISTS pedido ("
                    + "id INTEGER PRIMARY KEY, "
                    + "monto REAL NOT NULL, "
                    + "regla TEXT NOT NULL, "
                    + "descuento REAL NOT NULL, "
                    + "total_final REAL NOT NULL, "
                    + "fecha TEXT NOT NULL)");

            try (ResultSet resultado = sentencia.executeQuery("SELECT COUNT(*) FROM pedido")) {
                resultado.next();
                return "Conexión exitosa a la base de datos SQLite (cafeteria.db)."
                        + "\nPedidos guardados: " + resultado.getInt(1);
            }
        }
    }
}
