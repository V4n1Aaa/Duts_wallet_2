package duts.modelo;

import duts.util.Seguridad;

/** Clase abstracta base de los usuarios del sistema (abstracción + herencia). */
public abstract class Usuario {
    public static final int MAX_INTENTOS = 3;

    private String codigo;
    private String nombre;
    private String correo;
    private String passwordHash;
    private int intentosFallidos;
    private boolean bloqueado;

    protected Usuario(String codigo, String nombre, String correo, String passwordHash) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.correo = correo;
        this.passwordHash = passwordHash;
    }

    /** Polimorfismo: cada subclase define su rol y la descripción de su perfil. */
    public abstract String getRol();
    public abstract String getDescripcionPerfil();

    public boolean verificarPassword(String plano) {
        return passwordHash.equals(Seguridad.hash(plano));
    }

    /** Suma un intento fallido y bloquea la cuenta al llegar a 3. */
    public void registrarIntentoFallido() {
        intentosFallidos++;
        if (intentosFallidos >= MAX_INTENTOS) bloqueado = true;
    }

    public void reiniciarIntentos() { intentosFallidos = 0; bloqueado = false; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public int getIntentosFallidos() { return intentosFallidos; }
    public void setIntentosFallidos(int intentosFallidos) { this.intentosFallidos = intentosFallidos; }
    public boolean isBloqueado() { return bloqueado; }
    public void setBloqueado(boolean bloqueado) { this.bloqueado = bloqueado; }
}
