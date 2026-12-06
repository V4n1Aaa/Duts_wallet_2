package duts.modelo;

import java.time.LocalDateTime;

/** Registro de una operación sobre la cuenta de un estudiante. */
public class Movimiento {
    private String codigoUsuario;
    private LocalDateTime fecha;
    private TipoMovimiento tipo;
    private long monto;
    private long saldoResultante;
    private String descripcion;

    public Movimiento(String codigoUsuario, LocalDateTime fecha, TipoMovimiento tipo,
                      long monto, long saldoResultante, String descripcion) {
        this.codigoUsuario = codigoUsuario;
        this.fecha = fecha;
        this.tipo = tipo;
        this.monto = monto;
        this.saldoResultante = saldoResultante;
        this.descripcion = descripcion;
    }

    public String getCodigoUsuario() { return codigoUsuario; }
    public void setCodigoUsuario(String codigoUsuario) { this.codigoUsuario = codigoUsuario; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    public TipoMovimiento getTipo() { return tipo; }
    public void setTipo(TipoMovimiento tipo) { this.tipo = tipo; }
    public long getMonto() { return monto; }
    public void setMonto(long monto) { this.monto = monto; }
    public long getSaldoResultante() { return saldoResultante; }
    public void setSaldoResultante(long saldoResultante) { this.saldoResultante = saldoResultante; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
