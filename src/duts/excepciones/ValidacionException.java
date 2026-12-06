package duts.excepciones;

/** Se lanza cuando un dato ingresado es vacío, inválido o duplicado. */
public class ValidacionException extends DutsException {
    public ValidacionException(String mensaje) { super(mensaje); }
}
