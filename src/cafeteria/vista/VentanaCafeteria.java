package cafeteria.vista;

import cafeteria.controlador.PedidoController;
import cafeteria.modelo.Producto;

import javax.swing.*;               // JFrame, JPanel, JTextField, JButton, JTextArea...
import java.awt.*;                  // Layouts, colores y fuentes
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Ventana principal de la cafetería.
// Extiende JFrame e implementa ActionListener para atender los clics de los botones.
public class VentanaCafeteria extends JFrame implements ActionListener {

    // --- Componentes ---
    private JComboBox<Producto> cmbProductos;
    private JButton btnAgregar;
    private JTextField txtMonto;
    private JComboBox<String> cmbDescuento;
    private JButton btnCalcular;
    private JButton btnLimpiar;
    private JTextArea areaResultados;

    // Controlador (patrón MVC)
    private PedidoController controller;

    public VentanaCafeteria() {
        controller = new PedidoController();
        configurarVentana();
        inicializarComponentes();
    }

    // 1. Configuración general de la ventana
    private void configurarVentana() {
        setTitle("Cafetería - Cálculo de descuentos");
        setSize(560, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    // 2. Creación y organización de los componentes
    private void inicializarComponentes() {
        // Norte: título
        JLabel lblTitulo = new JLabel("Cafetería IU Digital - Pedidos", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        // Panel del pedido: etiquetas a la izquierda y campos a la derecha (GridLayout)
        JPanel panelPedido = new JPanel(new BorderLayout(10, 0));
        panelPedido.setBorder(BorderFactory.createTitledBorder("Pedido"));
        JPanel panelEtiquetas = new JPanel(new GridLayout(3, 1, 5, 5));
        JPanel panelCampos = new JPanel(new GridLayout(3, 1, 5, 5));

        // Fila 1: producto + botón para sumarlo al monto
        panelEtiquetas.add(new JLabel("Producto:"));
        cmbProductos = new JComboBox<>(controller.getMenu().toArray(new Producto[0]));
        btnAgregar = new JButton("Agregar");
        JPanel filaProducto = new JPanel(new BorderLayout(5, 0));
        filaProducto.add(cmbProductos, BorderLayout.CENTER);
        filaProducto.add(btnAgregar, BorderLayout.EAST);
        panelCampos.add(filaProducto);

        // Fila 2: monto total (se puede escribir o se llena con "Agregar")
        panelEtiquetas.add(new JLabel("Monto total ($):"));
        txtMonto = new JTextField();
        panelCampos.add(txtMonto);

        // Fila 3: tipo de descuento
        panelEtiquetas.add(new JLabel("Descuento:"));
        cmbDescuento = new JComboBox<>(controller.getNombresReglas());
        panelCampos.add(cmbDescuento);

        panelPedido.add(panelEtiquetas, BorderLayout.WEST);
        panelPedido.add(panelCampos, BorderLayout.CENTER);

        // Resultados: JTextArea con barra de desplazamiento
        areaResultados = new JTextArea();
        areaResultados.setEditable(false);
        areaResultados.setLineWrap(true);
        areaResultados.setWrapStyleWord(true);
        areaResultados.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(areaResultados);
        scroll.setBorder(BorderFactory.createTitledBorder("Resultados y mensajes"));

        // Centro: pedido arriba y resultados abajo
        JPanel panelCentro = new JPanel(new BorderLayout(10, 10));
        panelCentro.add(panelPedido, BorderLayout.NORTH);
        panelCentro.add(scroll, BorderLayout.CENTER);
        add(panelCentro, BorderLayout.CENTER);

        // Sur: botones (FlowLayout)
        JPanel panelBotones = new JPanel(new FlowLayout());
        btnCalcular = new JButton("Calcular Descuento");
        btnLimpiar = new JButton("Limpiar");
        panelBotones.add(btnCalcular);
        panelBotones.add(btnLimpiar);
        add(panelBotones, BorderLayout.SOUTH);

        // La misma ventana escucha los clics de los tres botones
        btnAgregar.addActionListener(this);
        btnCalcular.addActionListener(this);
        btnLimpiar.addActionListener(this);
    }

    // 3. Manejador de eventos
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnCalcular) {
            calcularDescuento();
        } else if (e.getSource() == btnAgregar) {
            agregarProducto();
        } else if (e.getSource() == btnLimpiar) {
            txtMonto.setText("");
            areaResultados.setText("");
        }
    }

    // Botón "Calcular Descuento": 1) obtiene el monto, 2) aplica la lambda, 3) muestra el resultado
    private void calcularDescuento() {
        try {
            double monto = controller.leerMonto(txtMonto.getText());
            String regla = (String) cmbDescuento.getSelectedItem();
            mostrar(controller.calcular(monto, regla));

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El monto debe ser un número. Ejemplo: 12.50",
                    "Dato no válido", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Dato no válido", JOptionPane.WARNING_MESSAGE);
        }
    }

    // Botón "Agregar": suma el precio del producto escogido al monto total
    private void agregarProducto() {
        Producto producto = (Producto) cmbProductos.getSelectedItem();
        double montoActual = 0;
        try {
            if (!txtMonto.getText().isBlank()) {
                montoActual = controller.leerMonto(txtMonto.getText());
            }
        } catch (IllegalArgumentException ex) {   // NumberFormatException también entra aquí
            montoActual = 0;
        }
        double nuevoMonto = montoActual + producto.getPrecio();
        txtMonto.setText(String.format(java.util.Locale.US, "%.2f", nuevoMonto));
        mostrar("Agregado -> " + producto.mostrarInfo());
    }

    // Escribe un mensaje al final del JTextArea
    private void mostrar(String mensaje) {
        areaResultados.append(mensaje + "\n\n");
        areaResultados.setCaretPosition(areaResultados.getDocument().getLength());
    }
}
