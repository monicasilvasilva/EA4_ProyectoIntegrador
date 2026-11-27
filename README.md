# EA4 – Proyecto integrador: descuentos de la cafetería

Aplicación de escritorio en Java (Swing + JDBC, sin frameworks) que calcula el descuento de los
pedidos de una cafetería con una **interfaz funcional y expresiones lambda**, y administra los
pedidos con un **CRUD completo en SQLite**.

Autora: Mónica Silva Silva – Programación Orientada a Objetos II, IU Digital.

## Qué integra

| Unidad | Tema | Dónde está |
|---|---|---|
| 1 | Herencia y polimorfismo | `Producto` (abstracta) ← `Bebida`, `Comida` |
| 1 | SOLID | Abierto/cerrado: nuevas reglas = nueva lambda en `Descuentos`. Inversión de dependencias: `PedidoController` usa la interfaz `Repositorio<Pedido>` |
| 2 | Programación funcional | `@FunctionalInterface ReglaDescuento` + lambdas en `Descuentos`; streams en el resumen de ventas |
| 2 | Git | Repositorio con commits por cada parte |
| 3 | Swing | `VentanaCafeteria` (JFrame, JPanel, JTextField, JButton, JTextArea, JTable) |
| 3 | JDBC y excepciones | `ConexionBD` + `RepositorioPedidoSqlite` con try-with-resources y `PreparedStatement`; la ventana captura `SQLException` y `ClassNotFoundException` |

## CRUD de pedidos

| Operación | Botón | Método |
|---|---|---|
| Create | Calcular Descuento | `PedidoController.crearPedido()` → `Repositorio.guardar()` |
| Read | (tabla) | `listarPedidos()` → `Repositorio.listar()` |
| Update | Actualizar | `actualizarPedido()` → `buscarPorId()` + `guardar()` |
| Delete | Eliminar | `eliminarPedido()` → `Repositorio.eliminar()` |

## Estructura (MVC)

```
src/cafeteria/
├── Main.java
├── vista/VentanaCafeteria.java
├── controlador/PedidoController.java
├── modelo/  Producto, Bebida, Comida, ReglaDescuento, Descuentos,
│            CalculadoraDescuento, Pedido, Identificable
└── persistencia/  ConexionBD, Repositorio<T>, RepositorioPedidoSqlite
```

Diagrama de clases: `docs/diagrama_clases.png`.

## Ejecutar

- **NetBeans:** File → Open Project → escoger esta carpeta → Run (F6).
  El driver `lib/sqlite-jdbc-3.54.1.0.jar` ya está en las librerías del proyecto.
  La base de datos `cafeteria.db` se crea sola la primera vez (SQLite no necesita servidor,
  usuario ni contraseña).
- **Sin NetBeans:** doble clic en `ejecutar.bat`.
