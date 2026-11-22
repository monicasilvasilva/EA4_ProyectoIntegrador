package cafeteria;

import cafeteria.vista.VentanaCafeteria;

import javax.swing.SwingUtilities;

// Punto de entrada: crea la ventana de la cafetería y la muestra
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaCafeteria ventana = new VentanaCafeteria();
            ventana.setVisible(true);
        });
    }
}
