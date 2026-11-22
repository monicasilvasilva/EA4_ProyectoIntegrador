package cafeteria.modelo;

// Interfaz funcional: tiene UN solo método abstracto, por eso se puede
// implementar con una expresión lambda.
// Cada regla de descuento recibe el total del pedido y devuelve cuánto se descuenta.
@FunctionalInterface
public interface ReglaDescuento {

    double calcularDescuento(double total);
}
