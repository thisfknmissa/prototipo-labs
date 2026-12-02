package application.Librerias;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

/**
 * Utilidad genérica para operaciones CRUD en memoria sobre listas de entidades.
 */
public class ListCrud<T> {
    private final List<T> elementos = new ArrayList<>();

    public List<T> obtenerTodos() {
        return elementos;
    }

    public List<T> obtenerCopia() {
        return Collections.unmodifiableList(new ArrayList<>(elementos));
    }

    public void agregar(T elemento) {
        if (elemento != null) {
            elementos.add(elemento);
        }
    }

    public void reemplazarTodos(List<T> nuevos) {
        elementos.clear();
        if (nuevos != null) {
            elementos.addAll(nuevos);
        }
    }

    public T buscarPrimero(Predicate<T> criterio) {
        for (T e : elementos) {
            if (criterio.test(e)) {
                return e;
            }
        }
        return null;
    }

    public boolean eliminarSi(Predicate<T> criterio) {
        return elementos.removeIf(criterio);
    }

    public int tamaño() {
        return elementos.size();
    }
}
