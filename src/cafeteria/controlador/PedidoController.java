package cafeteria.controlador;

import cafeteria.modelo.Bebida;
import cafeteria.modelo.CalculadoraDescuento;
import cafeteria.modelo.Comida;
import cafeteria.modelo.Descuentos;
import cafeteria.modelo.Pedido;
import cafeteria.modelo.Producto;
import cafeteria.modelo.ReglaDescuento;
import cafeteria.persistencia.ConexionBD;
import cafeteria.persistencia.Repositorio;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Controlador: une la vista (ventana) con el modelo (productos y descuentos)
// y con la persistencia (repositorio de pedidos). La ventana no calcula ni usa SQL.
public class PedidoController {

    private List<Producto> menu;
    private Map<String, ReglaDescuento> reglas;
    private CalculadoraDescuento calculadora;
    private Repositorio<Pedido> repositorio;

    // Recibe el repositorio por el constructor: el controlador depende de la interfaz
    // Repositorio y no de SQLite (principio de inversión de dependencias, SOLID)
    public PedidoController(Repositorio<Pedido> repositorio) {
        this.repositorio = repositorio;
        calculadora = new CalculadoraDescuento();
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
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero.");
        }
        return monto;
    }

    // --- Conexión al iniciar ---
    public String verificarConexion() throws ClassNotFoundException, SQLException {
        return ConexionBD.inicializar();
    }

    // Aplica la regla (lambda) escogida al monto y devuelve el pedido calculado
    public Pedido calcular(int id, double monto, String nombreRegla) {
        ReglaDescuento regla = reglas.get(nombreRegla);
        double descuento = calculadora.calcularDescuento(monto, regla);
        double totalFinal = calculadora.calcularTotalFinal(monto, regla);
        return new Pedido(id, monto, nombreRegla, descuento, totalFinal);
    }

    // --- CREATE: calcula el descuento con la lambda y guarda el pedido ---
    public Pedido crearPedido(double monto, String nombreRegla) throws SQLException {
        Pedido pedido = calcular(repositorio.siguienteId(), monto, nombreRegla);
        repositorio.guardar(pedido);
        return pedido;
    }

    // --- READ ---
    public List<Pedido> listarPedidos() throws SQLException {
        return repositorio.listar();
    }

    // --- UPDATE: cambia el monto o la regla y vuelve a aplicar la lambda ---
    public Pedido actualizarPedido(int id, double monto, String nombreRegla) throws SQLException {
        Pedido pedido = repositorio.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("El pedido " + id + " ya no existe."));
        ReglaDescuento regla = reglas.get(nombreRegla);
        pedido.actualizar(monto, nombreRegla,
                calculadora.calcularDescuento(monto, regla),
                calculadora.calcularTotalFinal(monto, regla));
        repositorio.guardar(pedido);
        return pedido;
    }

    // --- DELETE ---
    public void eliminarPedido(int id) throws SQLException {
        repositorio.eliminar(id);
    }

    // Texto con el resultado de un pedido para mostrar en el JTextArea
    public String describir(Pedido p) {
        return "Pedido #" + p.getId() + " (" + p.getFecha() + ")"
                + "\nMonto del pedido: $" + String.format("%.2f", p.getMonto())
                + "\nRegla aplicada: " + p.getRegla()
                + "\nDescuento: -$" + String.format("%.2f", p.getDescuento())
                + "\nTOTAL A PAGAR: $" + String.format("%.2f", p.getTotalFinal());
    }

    // Resumen de ventas usando streams y referencias a métodos (programación funcional)
    public String resumen(List<Pedido> pedidos) {
        double vendido = pedidos.stream().mapToDouble(Pedido::getTotalFinal).sum();
        double descontado = pedidos.stream().mapToDouble(Pedido::getDescuento).sum();
        long conDescuento = pedidos.stream().filter(p -> p.getDescuento() > 0).count();
        return "Pedidos: " + pedidos.size()
                + "   |   Con descuento: " + conDescuento
                + "   |   Total vendido: $" + String.format("%.2f", vendido)
                + "   |   Total descontado: $" + String.format("%.2f", descontado);
    }
}
