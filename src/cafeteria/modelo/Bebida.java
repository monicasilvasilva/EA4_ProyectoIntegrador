package cafeteria.modelo;

// Bebida hereda de Producto y agrega el tamaño
public class Bebida extends Producto {

    private String tamano;   // Pequeño, Mediano o Grande

    public Bebida(String nombre, double precio, String tamano) {
        super(nombre, precio);   // Llama al constructor de Producto
        this.tamano = tamano;
    }

    public String getTamano() {
        return tamano;
    }

    @Override
    public String getTipo() {
        return "Bebida";
    }

    // Sobrescritura: agrega el tamaño a la información del producto
    @Override
    public String mostrarInfo() {
        return super.mostrarInfo() + " (" + tamano + ")";
    }
}
