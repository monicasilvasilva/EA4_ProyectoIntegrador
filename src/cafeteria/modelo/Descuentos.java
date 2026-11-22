package cafeteria.modelo;

// Reglas de descuento de la cafetería, escritas como expresiones lambda.
// Principio Abierto/Cerrado (SOLID): para crear un descuento nuevo solo se agrega
// otra lambda aquí; la calculadora y la ventana no se modifican.
public class Descuentos {

    // Regla principal: si el total es mayor a $10 se descuenta el 15 %, si no, el 0 %
    public static final ReglaDescuento POR_MONTO =
            total -> total > 10 ? total * 0.15 : 0;

    // Regla adicional: descuento del 10 % para estudiantes
    public static final ReglaDescuento ESTUDIANTE =
            total -> total * 0.10;

    // Sin descuento
    public static final ReglaDescuento NINGUNO =
            total -> 0;

    private Descuentos() {
        // No se crean objetos de esta clase, solo se usan sus constantes
    }
}
