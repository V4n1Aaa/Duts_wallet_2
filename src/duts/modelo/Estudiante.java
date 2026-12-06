package duts.modelo;

import duts.excepciones.SaldoInsuficienteException;

/** Estudiante de las UTS: tiene saldo en DUTS y una meta de 70.000 para graduarse. */
public class Estudiante extends Usuario implements CuentaDuts {
    public static final long META_DUTS = 70_000L;
    public static final int MAX_SEMESTRES = 10;

    private String carrera;
    private int semestre;
    private long saldo;

    public Estudiante(String codigo, String nombre, String correo, String passwordHash, String carrera, int semestre, long saldo) {
        super(codigo, nombre, correo, passwordHash);
        this.carrera = carrera;
        this.semestre = semestre;
        this.saldo = saldo;
    }

    @Override public String getRol() { return "ESTUDIANTE"; }
    @Override public String getDescripcionPerfil() { return "Estudiante de " + carrera + " - Semestre " + semestre; }

    @Override public long getSaldo() { return saldo; }
    public void setSaldo(long saldo) { this.saldo = saldo; }

    @Override public void acreditar(long monto) { saldo += monto; }

    @Override public void debitar(long monto) throws SaldoInsuficienteException {
        if (monto > saldo) throw new SaldoInsuficienteException(saldo, monto);
        saldo -= monto;
    }

    /** Porcentaje (0-100) de avance hacia la meta de graduación. */
    public int getProgreso() { return (int) Math.min(100, saldo * 100 / META_DUTS); }
    public long getFaltante() { return Math.max(0, META_DUTS - saldo); }

    public String getCarrera() { return carrera; }
    public void setCarrera(String carrera) { this.carrera = carrera; }
    public int getSemestre() { return semestre; }
    public void setSemestre(int semestre) { this.semestre = semestre; }
}
