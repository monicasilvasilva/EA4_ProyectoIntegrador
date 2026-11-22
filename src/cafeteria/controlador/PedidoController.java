package cafeteria.controlador;

import cafeteria.datos.ConexionBD;
import cafeteria.modelo.Bebida;
import cafeteria.modelo.CalculadoraDescuento;
import cafeteria.modelo.Comida;
import cafeteria.modelo.Descuentos;
import cafeteria.modelo.Producto;
import cafeteria.modelo.ReglaDescuento;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Controlador: une la vista (ventana) con el modelo (productos y descuentos).
// La ventana no calcula nada; solo le pide al controlador.
public class PedidoController {

    private List<Producto> menu;
    private Map<String, ReglaDescuento> reglas;
    private CalculadoraDescuento calculadora;
    private ConexionBD conexionBD;

    public PedidoController() {
        calculadora = new CalculadoraDescuento();
        conexionBD = new ConexionBD();
        cargarMenu();
        cargarReglas();
    }

    // Productos de la cafetería: la lista guarda objetos Bebida y Comida como Producto (polimorfismo)
    private void cargarMenu() {
        menu = new ArrayList<>();
        menu.add(new Bebida("Café americano", 2.50, "Mediano"));
        menu.add(new Bebida("Capuchino", 3.80, "Grande"));
        menu.add(new Bebida("Jugo natural", 3.00, "Mediano"));
        menu.add(new Comida("Pandebono", 1.50, true));
        menu.add(new Comida("Sándwich de pollo", 6.00, true));
        menu.add(new Comida("Torta de chocolate", 4.20, false));
    }

    // Reglas de descuento disponibles (cada una es una lambda definida en Descuentos)
    private void cargarReglas() {
        reglas = new LinkedHashMap<>();
        reglas.put("15 % si el total es mayor a $10", Descuentos.POR_MONTO);
        reglas.put("10 % estudiante", Descuentos.ESTUDIANTE);
        reglas.put("Sin descuento", Descuentos.NINGUNO);
    }

    public List<Producto> getMenu() {
        return menu;
    }

    public String[] getNombresReglas() {
        return reglas.keySet().toArray(new String[0]);
    }

    // Convierte el texto del JTextField en número y revisa que sea válido
    public double leerMonto(String texto) {
        if (texto.isBlank()) {
            throw new IllegalArgumentException("Ingrese el monto total del pedido.");
        }
        double monto = Double.parseDouble(texto.trim().replace(",", "."));  // Puede lanzar NumberFormatException
        if (monto < 0) {
            throw new IllegalArgumentException("El monto no puede ser negativo.");
        }
        return monto;
    }

    // Aplica la regla (lambda) escogida y arma el mensaje con el resultado
    public String calcular(double monto, String nombreRegla) {
        ReglaDescuento regla = reglas.get(nombreRegla);
        double descuento = calculadora.calcularDescuento(monto, regla);
        double totalFinal = calculadora.calcularTotalFinal(monto, regla);

        return "Monto del pedido: $" + String.format("%.2f", monto)
                + "\nRegla aplicada: " + nombreRegla
                + "\nDescuento: -$" + String.format("%.2f", descuento)
                + "\nTOTAL A PAGAR: $" + String.format("%.2f", totalFinal);
    }

    // Prueba la conexión a la base de datos (se llama al iniciar la aplicación)
    public String verificarConexion() throws ClassNotFoundException, SQLException {
        return conexionBD.verificarConexion();
    }

    // Guarda el pedido calculado en la base de datos
    public void guardarPedido(double monto, String nombreRegla) throws ClassNotFoundException, SQLException {
        ReglaDescuento regla = reglas.get(nombreRegla);
        double descuento = calculadora.calcularDescuento(monto, regla);
        double totalFinal = calculadora.calcularTotalFinal(monto, regla);
        conexionBD.guardarPedido(monto, nombreRegla, descuento, totalFinal);
    }
}
