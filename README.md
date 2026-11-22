# EA4 – Proyecto integrador: descuentos de la cafetería

Aplicación de escritorio en Java (Swing + JDBC, sin frameworks) que calcula el descuento de los
pedidos de una cafetería usando una **interfaz funcional y expresiones lambda**, y guarda los
pedidos en MySQL.

Autora: Mónica Silva Silva – Programación Orientada a Objetos II, IU Digital.

## Qué integra

| Unidad | Tema | Dónde está |
|---|---|---|
| 1 | Herencia y polimorfismo | `Producto` (abstracta) ← `Bebida`, `Comida` |
| 1 | SOLID (abierto/cerrado) | Nuevas reglas = nueva lambda en `Descuentos`, sin tocar `CalculadoraDescuento` |
| 2 | Programación funcional | `@FunctionalInterface ReglaDescuento` + lambdas en `Descuentos` |
| 2 | Git | Repositorio con commits por cada parte |
| 3 | Swing | `VentanaCafeteria` (JFrame, JPanel, JTextField, JButton, JTextArea) |
| 3 | JDBC y excepciones | `ConexionBD` con try-with-resources; la ventana captura `SQLException` y `ClassNotFoundException` |

## Estructura (MVC)

```
src/cafeteria/
├── Main.java
├── vista/VentanaCafeteria.java
├── controlador/PedidoController.java
├── modelo/  Producto, Bebida, Comida, ReglaDescuento, Descuentos, CalculadoraDescuento
└── datos/ConexionBD.java
```

Diagrama de clases: `docs/diagrama_clases.png`.

## Ejecutar

1. Encender MySQL en XAMPP y crear la base de datos (la tabla `pedidos` se crea sola):
   ```sql
   CREATE DATABASE IF NOT EXISTS cafeteria;
   ```
2. **NetBeans:** File → Open Project → escoger esta carpeta → Run (F6).
   El driver `lib/mysql-connector-j-8.4.0.jar` ya está agregado a las librerías del proyecto.
3. **Sin NetBeans:** doble clic en `ejecutar.bat`.
