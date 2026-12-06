package duts.modelo;

/** Personal académico/administrativo: gestiona novedades y registra asistencias. */
public class Administrador extends Usuario {
    private String dependencia;

    public Administrador(String codigo, String nombre, String correo, String passwordHash, String dependencia) {
        super(codigo, nombre, correo, passwordHash);
        this.dependencia = dependencia;
    }

    @Override public String getRol() { return "ADMINISTRADOR"; }
    @Override public String getDescripcionPerfil() { return "Administrador - " + dependencia; }

    public String getDependencia() { return dependencia; }
    public void setDependencia(String dependencia) { this.dependencia = dependencia; }
}
