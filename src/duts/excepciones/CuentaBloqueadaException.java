package duts.excepciones;

/** La cuenta fue bloqueada tras 3 intentos fallidos de inicio de sesión. */
public class CuentaBloqueadaException extends DutsException {
    public CuentaBloqueadaException(String mensaje) { super(mensaje); }
}
