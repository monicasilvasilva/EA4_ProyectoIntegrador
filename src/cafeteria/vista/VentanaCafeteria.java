package cafeteria.vista;

import cafeteria.controlador.PedidoController;
import cafeteria.modelo.Pedido;
import cafeteria.modelo.Producto;

import javax.swing.*;                        // JFrame, JPanel, JTextField, JButton, JTextArea, JTable...
import javax.swing.table.DefaultTableModel;
import java.awt.*;                           // Layouts, colores y fuentes
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

// Ventana principal de la cafetería.
// Extiende JFrame e implementa ActionListener para atender los clics de los botones.
public class VentanaCafeteria extends JFrame implements ActionListener {

    // --- Componentes del formulario ---
    private JComboBox<Producto> cmbProductos;
    private JButton btnAgregar;
    private JTextField txtMonto;
    private JComboBox<String> cmbDescuento;

    // --- Botones del CRUD ---
    private JButton btnCalcular;     // Create: calcula el descuento y guarda el pedido
    private JButton btnActualizar;   // Update
    private JButton btnEliminar;     // Delete
    private JButton btnLimpiar;

    // --- Tabla de pedidos (Read) y área de resultados ---
    private DefaultTableModel modeloTabla;
    private JTable tablaPedidos;
    private JLabel lblResumen;
    private JTextArea areaResultados;

    private Integer idSeleccionado = null;   // Pedido escogido en la tabla
    private boolean conectado = false;       // true si la base de datos respondió al iniciar

    // Controlador (patrón MVC)
    private PedidoController controller;

    public VentanaCafeteria(PedidoController controller) {
        this.controller = controller;
        configurarVentana();
        inicializarComponentes();
        verificarConexion();   // Al iniciar, intenta conectarse a la base de datos
        refrescarTabla();
    }

    // 1. Configuración general de la ventana
    private void configurarVentana() {
        setTitle("Cafetería - Cálculo de descuentos y pedidos");
        setSize(820, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        // Botones de los diálogos de confirmación en español
        UIManager.put("OptionPane.yesButtonText", "Sí");
        UIManager.put("OptionPane.noButtonText", "No");
    }

    // 2. Creación y organización de los componentes
    private void inicializarComponentes() {
        // Norte: título
        JLabel lblTitulo = new JLabel("Cafetería IU Digital - Pedidos", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        // Formulario: etiquetas a la izquierda y campos a la derecha (GridLayout)
        JPanel panelEtiquetas = new JPanel(new GridLayout(3, 1, 5, 5));
        JPanel panelCampos = new JPanel(new GridLayout(3, 1, 5, 5));

        panelEtiquetas.add(new JLabel("Producto:"));
        cmbProductos = new JComboBox<>(controller.getMenu().toArray(new Producto[0]));
        btnAgregar = new JButton("Agregar");
        JPanel filaProducto = new JPanel(new BorderLayout(5, 0));
        filaProducto.add(cmbProductos, BorderLayout.CENTER);
        filaProducto.add(btnAgregar, BorderLayout.EAST);
        panelCampos.add(filaProducto);

        panelEtiquetas.add(new JLabel("Monto total ($):"));
        txtMonto = new JTextField();
        panelCampos.add(txtMonto);

        panelEtiquetas.add(new JLabel("Descuento:"));
        cmbDescuento = new JComboBox<>(controller.getNombresReglas());
        panelCampos.add(cmbDescuento);

        JPanel panelFormulario = new JPanel(new BorderLayout(10, 0));
        panelFormulario.add(panelEtiquetas, BorderLayout.WEST);
        panelFormulario.add(panelCampos, BorderLayout.CENTER);

        // Botones del CRUD (FlowLayout)
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnCalcular = new JButton("Calcular Descuento");
        btnActualizar = new JButton("Actualizar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar");
        panelBotones.add(btnCalcular);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        JPanel panelPedido = new JPanel(new BorderLayout(0, 5));
        panelPedido.setBorder(BorderFactory.createTitledBorder("Pedido"));
        panelPedido.add(panelFormulario, BorderLayout.CENTER);
        panelPedido.add(panelBotones, BorderLayout.SOUTH);

        // Tabla de pedidos guardados (no editable: se edita con el formulario)
        modeloTabla = new DefaultTableModel(
                new String[]{"ID", "Fecha", "Monto", "Regla", "Descuento", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tablaPedidos = new JTable(modeloTabla);
        tablaPedidos.setRowHeight(22);
        tablaPedidos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaPedidos.getColumnModel().getColumn(0).setPreferredWidth(35);
        tablaPedidos.getColumnModel().getColumn(3).setPreferredWidth(230);
        // Al seleccionar una fila se cargan sus datos en el formulario (expresión lambda)
        tablaPedidos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarSeleccion();
            }
        });
        lblResumen = new JLabel(" ");
        JPanel panelTabla = new JPanel(new BorderLayout(0, 5));
        panelTabla.setBorder(BorderFactory.createTitledBorder("Pedidos guardados en la base de datos"));
        panelTabla.add(new JScrollPane(tablaPedidos), BorderLayout.CENTER);
        panelTabla.add(lblResumen, BorderLayout.SOUTH);

        // Área de resultados y mensajes
        areaResultados = new JTextArea(7, 40);
        areaResultados.setEditable(false);
        areaResultados.setLineWrap(true);
        areaResultados.setWrapStyleWord(true);
        areaResultados.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane scrollResultados = new JScrollPane(areaResultados);
        scrollResultados.setBorder(BorderFactory.createTitledBorder("Resultados y mensajes"));

        // Centro: pedido arriba, tabla en medio y resultados abajo
        JPanel panelCentro = new JPanel(new BorderLayout(10, 10));
        panelCentro.add(panelPedido, BorderLayout.NORTH);
        panelCentro.add(panelTabla, BorderLayout.CENTER);
        panelCentro.add(scrollResultados, BorderLayout.SOUTH);
        add(panelCentro, BorderLayout.CENTER);

        // La misma ventana escucha los clics de todos los botones
        btnAgregar.addActionListener(this);
        btnCalcular.addActionListener(this);
        btnActualizar.addActionListener(this);
        btnEliminar.addActionListener(this);
        btnLimpiar.addActionListener(this);
    }

    // 3. Intento de conexión JDBC al iniciar: el resultado o el error se muestra en el JTextArea
    private void verificarConexion() {
        try {
            mostrar(controller.verificarConexion());
            conectado = true;

        } catch (ClassNotFoundException ex) {
            mostrar("ERROR: no se encontró el driver JDBC (" + ex.getMessage() + ")."
                    + "\nAgregue sqlite-jdbc-3.54.1.0.jar a las librerías del proyecto."
                    + "\nLa calculadora funciona, pero los pedidos no se guardarán.");

        } catch (SQLException ex) {
            mostrar("ERROR de conexión a la base de datos: " + ex.getMessage()
                    + "\nSQLState: " + ex.getSQLState() + " | Código: " + ex.getErrorCode()
                    + "\nLa calculadora funciona, pero los pedidos no se guardarán.");
        }
    }

    // 4. Manejador de eventos
    @Override
    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();
        if (origen == btnCalcular) {
            calcularYGuardar();
        } else if (origen == btnActualizar) {
            actualizarPedido();
        } else if (origen == btnEliminar) {
            eliminarPedido();
        } else if (origen == btnAgregar) {
            agregarProducto();
        } else if (origen == btnLimpiar) {
            limpiarFormulario();
            areaResultados.setText("");
        }
    }

    // CREATE - Botón "Calcular Descuento": 1) obtiene el monto, 2) aplica la lambda, 3) muestra y guarda
    private void calcularYGuardar() {
        try {
            double monto = controller.leerMonto(txtMonto.getText());
            String regla = (String) cmbDescuento.getSelectedItem();
            if (!conectado) {
                Pedido calculado = controller.calcular(0, monto, regla);
                mostrar(controller.describir(calculado).replace("Pedido #0", "Pedido (sin guardar)"));
                mostrar("(No hay conexión con la base de datos: el pedido no se guardó)");
                return;
            }
            Pedido pedido = controller.crearPedido(monto, regla);
            mostrar(controller.describir(pedido) + "\n(Pedido guardado en la base de datos)");
            limpiarFormulario();
            refrescarTabla();

        } catch (NumberFormatException ex) {
            avisar("El monto debe ser un número. Ejemplo: 12.50");
        } catch (IllegalArgumentException ex) {
            avisar(ex.getMessage());
        } catch (SQLException ex) {
            mostrar("Error de base de datos al guardar: " + ex.getMessage());
        }
    }

    // UPDATE - cambia el monto o la regla del pedido seleccionado y recalcula con la lambda
    private void actualizarPedido() {
        if (idSeleccionado == null) {
            avisar("Seleccione en la tabla el pedido que desea actualizar.");
            return;
        }
        try {
            double monto = controller.leerMonto(txtMonto.getText());
            String regla = (String) cmbDescuento.getSelectedItem();
            Pedido pedido = controller.actualizarPedido(idSeleccionado, monto, regla);
            mostrar("ACTUALIZADO -> " + controller.describir(pedido));
            limpiarFormulario();
            refrescarTabla();

        } catch (NumberFormatException ex) {
            avisar("El monto debe ser un número. Ejemplo: 12.50");
        } catch (IllegalArgumentException ex) {
            avisar(ex.getMessage());
        } catch (SQLException ex) {
            mostrar("Error de base de datos al actualizar: " + ex.getMessage());
        }
    }

    // DELETE - elimina el pedido seleccionado después de confirmar
    private void eliminarPedido() {
        if (idSeleccionado == null) {
            avisar("Seleccione en la tabla el pedido que desea eliminar.");
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el pedido #" + idSeleccionado + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.eliminarPedido(idSeleccionado);
            mostrar("ELIMINADO -> Pedido #" + idSeleccionado);
            limpiarFormulario();
            refrescarTabla();
        } catch (SQLException ex) {
            mostrar("Error de base de datos al eliminar: " + ex.getMessage());
        }
    }

    // READ - vuelve a llenar la tabla con los pedidos de la base de datos
    private void refrescarTabla() {
        modeloTabla.setRowCount(0);
        if (!conectado) {
            lblResumen.setText("Sin conexión a la base de datos");
            return;
        }
        try {
            List<Pedido> pedidos = controller.listarPedidos();
            // forEach con expresión lambda: una fila por pedido
            pedidos.forEach(p -> modeloTabla.addRow(new Object[]{
                    p.getId(), p.getFecha(), dinero(p.getMonto()), p.getRegla(),
                    dinero(p.getDescuento()), dinero(p.getTotalFinal())}));
            lblResumen.setText(controller.resumen(pedidos));
        } catch (SQLException ex) {
            mostrar("Error de base de datos al listar: " + ex.getMessage());
        }
    }

    // Carga en el formulario el pedido seleccionado en la tabla
    private void cargarSeleccion() {
        int fila = tablaPedidos.getSelectedRow();
        if (fila < 0) {
            return;
        }
        idSeleccionado = (Integer) modeloTabla.getValueAt(fila, 0);
        txtMonto.setText(((String) modeloTabla.getValueAt(fila, 2)).replace("$", "").replace(",", "."));
        cmbDescuento.setSelectedItem(modeloTabla.getValueAt(fila, 3));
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
        txtMonto.setText(String.format(Locale.US, "%.2f", montoActual + producto.getPrecio()));
        mostrar("Agregado -> " + producto.mostrarInfo());
    }

    private void limpiarFormulario() {
        idSeleccionado = null;
        txtMonto.setText("");
        cmbDescuento.setSelectedIndex(0);
        tablaPedidos.clearSelection();
    }

    private String dinero(double valor) {
        return "$" + String.format("%.2f", valor);
    }

    private void avisar(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Dato no válido", JOptionPane.WARNING_MESSAGE);
    }

    // Escribe un mensaje al final del JTextArea
    private void mostrar(String mensaje) {
        areaResultados.append(mensaje + "\n\n");
        areaResultados.setCaretPosition(areaResultados.getDocument().getLength());
    }
}
