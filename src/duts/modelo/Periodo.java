package duts.modelo;

/** Periodos para el promedio de saldo. */
public enum Periodo {
    SEMANAL("Semanal", 7),
    MENSUAL("Mensual", 30),
    SEMESTRAL("Semestral", 182),
    ANUAL("Anual", 365);

    private final String etiqueta;
    private final int dias;
    Periodo(String etiqueta, int dias) { this.etiqueta = etiqueta; this.dias = dias; }
    public int getDias() { return dias; }
    @Override public String toString() { return etiqueta; }
}
