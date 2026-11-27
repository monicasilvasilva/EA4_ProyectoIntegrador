package cafeteria;

import cafeteria.controlador.PedidoController;
import cafeteria.persistencia.RepositorioPedidoSqlite;
import cafeteria.vista.VentanaCafeteria;

import javax.swing.SwingUtilities;

// Punto de entrada: arma las capas (repositorio -> controlador -> ventana) y muestra la ventana
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            PedidoController controller = new PedidoController(new RepositorioPedidoSqlite());
            VentanaCafeteria ventana = new VentanaCafeteria(controller);
            ventana.setVisible(true);
        });
    }
}
