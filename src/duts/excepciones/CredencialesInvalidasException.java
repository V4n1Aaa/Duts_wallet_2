package duts.excepciones;

/** Usuario inexistente o contraseña incorrecta. */
public class CredencialesInvalidasException extends DutsException {
    public CredencialesInvalidasException(String mensaje) { super(mensaje); }
}
