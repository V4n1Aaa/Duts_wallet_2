package duts.modelo;

import java.time.LocalDateTime;

/** Asistencia de un estudiante a una novedad (evita acreditar dos veces). */
public class Asistencia {
    private int idNovedad;
    private String codigoEstudiante;
    private LocalDateTime fecha;

    public Asistencia(int idNovedad, String codigoEstudiante, LocalDateTime fecha) {
        this.idNovedad = idNovedad;
        this.codigoEstudiante = codigoEstudiante;
        this.fecha = fecha;
    }

    public int getIdNovedad() { return idNovedad; }
    public void setIdNovedad(int idNovedad) { this.idNovedad = idNovedad; }
    public String getCodigoEstudiante() { return codigoEstudiante; }
    public void setCodigoEstudiante(String codigoEstudiante) { this.codigoEstudiante = codigoEstudiante; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
}
