package duts.excepciones;

/** Excepción base del sistema DUTS Wallet. */
public class DutsException extends Exception {
    public DutsException(String mensaje) { super(mensaje); }
    public DutsException(String mensaje, Throwable causa) { super(mensaje, causa); }
}
