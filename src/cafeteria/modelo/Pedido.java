package cafeteria.modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Pedido de la cafetería que se guarda en la base de datos (tabla "pedido")
public class Pedido implements Identificable {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final int id;
    private double monto;
    private String regla;          // Nombre de la regla de descuento aplicada
    private double descuento;
    private double totalFinal;
    private final String fecha;

    // Pedido nuevo: la fecha es la actual
    public Pedido(int id, double monto, String regla, double descuento, double totalFinal) {
        this(id, monto, regla, descuento, totalFinal, LocalDateTime.now().format(FORMATO));
    }

    // Pedido reconstruido desde la base de datos
    public Pedido(int id, double monto, String regla, double descuento, double totalFinal, String fecha) {
        this.id = id;
        this.monto = monto;
        this.regla = regla;
        this.descuento = descuento;
        this.totalFinal = totalFinal;
        this.fecha = fecha;
    }

    @Override
    public int getId() {
        return id;
    }

    public double getMonto() {
        return monto;
    }

    public String getRegla() {
        return regla;
    }

    public double getDescuento() {
        return descuento;
    }

    public double getTotalFinal() {
        return totalFinal;
    }

    public String getFecha() {
        return fecha;
    }

    // Se usa al actualizar un pedido: cambia el monto y la regla y guarda el nuevo cálculo
    public void actualizar(double monto, String regla, double descuento, double totalFinal) {
        this.monto = monto;
        this.regla = regla;
        this.descuento = descuento;
        this.totalFinal = totalFinal;
    }
}
