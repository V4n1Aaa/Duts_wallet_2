package duts.persistencia;

import java.io.IOException;
import java.util.List;

/** Contrato genérico de persistencia: guardar y cargar listas de objetos. */
public interface IPersistencia<T> {
    List<T> cargar() throws IOException;
    void guardar(List<T> datos) throws IOException;
}
