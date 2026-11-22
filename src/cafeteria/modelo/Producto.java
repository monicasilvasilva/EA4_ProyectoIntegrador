package cafeteria.modelo;

// Clase base (abstracta) de todos los productos de la cafetería.
// Bebida y Comida heredan de ella.
public abstract class Producto {

    // --- Atributos encapsulados ---
    private String nombre;
    private double precio;

    public Producto(String nombre, double precio) {
        this.nombre = nombre;
        this.precio = precio;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecio() {
        return precio;
    }

    // Método abstracto: cada clase hija dice qué tipo de producto es
    public abstract String getTipo();

    // Método que las clases hijas sobrescriben para agregar sus propios datos (polimorfismo)
    public String mostrarInfo() {
        return getTipo() + ": " + nombre + " - $" + String.format("%.2f", precio);
    }

    // Lo que se muestra en la lista desplegable de la ventana
    @Override
    public String toString() {
        return mostrarInfo();
    }
}
