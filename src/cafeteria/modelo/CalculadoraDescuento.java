package cafeteria.modelo;

// Aplica cualquier regla de descuento que reciba.
// No sabe cuál regla es: solo llama a calcularDescuento() (polimorfismo con lambdas).
public class CalculadoraDescuento {

    // Devuelve el valor que se descuenta
    public double calcularDescuento(double total, ReglaDescuento regla) {
        return regla.calcularDescuento(total);
    }

    // Devuelve el total a pagar después del descuento
    public double calcularTotalFinal(double total, ReglaDescuento regla) {
        return total - calcularDescuento(total, regla);
    }
}
