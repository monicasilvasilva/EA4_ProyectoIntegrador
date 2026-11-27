package cafeteria.modelo;

// Todo lo que se guarda en la base de datos tiene un id.
// El repositorio genérico trabaja con cualquier clase que implemente esta interfaz.
public interface Identificable {

    int getId();
}
