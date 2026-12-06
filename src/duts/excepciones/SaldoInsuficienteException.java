package duts.excepciones;

/** Se lanza cuando se intenta debitar más DUTS de los disponibles. */
public class SaldoInsuficienteException extends DutsException {
    private final long saldo;
    private final long monto;

    public SaldoInsuficienteException(long saldo, long monto) {
        super("Saldo insuficiente: tienes " + saldo + " DUTS y necesitas " + monto + " DUTS.");
        this.saldo = saldo;
        this.monto = monto;
    }
    public long getSaldo() { return saldo; }
    public long getMonto() { return monto; }
}
