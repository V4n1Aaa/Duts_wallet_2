package duts.modelo;

import java.time.LocalDate;

/** Evento o novedad institucional que otorga DUTS al asistir. */
public class Novedad {
    private int id;
    private String titulo;
    private String descripcion;
    private LocalDate fecha;
    private String lugar;
    private long recompensa;

    public Novedad(int id, String titulo, String descripcion, LocalDate fecha, String lugar, long recompensa) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.lugar = lugar;
        this.recompensa = recompensa;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getLugar() { return lugar; }
    public void setLugar(String lugar) { this.lugar = lugar; }
    public long getRecompensa() { return recompensa; }
    public void setRecompensa(long recompensa) { this.recompensa = recompensa; }
}
