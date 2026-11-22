package cafeteria.modelo;

// Comida hereda de Producto y agrega si se sirve caliente
public class Comida extends Producto {

    private boolean caliente;

    public Comida(String nombre, double precio, boolean caliente) {
        super(nombre, precio);   // Llama al constructor de Producto
        this.caliente = caliente;
    }

    public boolean isCaliente() {
        return caliente;
    }

    @Override
    public String getTipo() {
        return "Comida";
    }

    // Sobrescritura: indica si la comida es caliente o fría
    @Override
    public String mostrarInfo() {
        return super.mostrarInfo() + (caliente ? " (caliente)" : " (fría)");
    }
}
