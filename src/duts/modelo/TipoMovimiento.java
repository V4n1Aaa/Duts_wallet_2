package duts.modelo;

public enum TipoMovimiento {
    TRANSFERENCIA_ENVIADA("Transferencia enviada"),
    TRANSFERENCIA_RECIBIDA("Transferencia recibida"),
    ASISTENCIA_EVENTO("Asistencia a evento"),
    RECARGA("Recarga de DUTS (administrador)"),
    AJUSTE("Ajuste / saldo inicial");

    private final String etiqueta;
    TipoMovimiento(String etiqueta) { this.etiqueta = etiqueta; }
    @Override public String toString() { return etiqueta; }
}
