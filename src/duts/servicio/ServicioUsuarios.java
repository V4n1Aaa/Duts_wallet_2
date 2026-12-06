package duts.servicio;

import duts.excepciones.*;
import duts.modelo.*;
import duts.util.Seguridad;
import duts.util.Validador;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Registro, autenticación, perfil y ranking de usuarios. */
public class ServicioUsuarios {
    private final Datos datos;

    public ServicioUsuarios(Datos datos) { this.datos = datos; }

    public Estudiante registrarEstudiante(String codigo, String nombre, String correo, String carrera,
                                          int semestre, String password, String confirmacion) throws DutsException {
        String cod = Validador.codigo(codigo);
        String nom = Validador.nombre(nombre);
        String cor = Validador.correo(correo);
        String car = Validador.requerido("Carrera", carrera);
        int sem = Validador.semestre(semestre);
        Validador.password(password);
        if (!password.equals(confirmacion))
            throw new ValidacionException("La contraseña y su confirmación no coinciden.");
        if (datos.buscarUsuario(cod) != null)
            throw new ValidacionException("Ya existe un usuario con el código " + cod + ".");
        for (Usuario u : datos.getUsuarios())
            if (u.getCorreo().equalsIgnoreCase(cor))
                throw new ValidacionException("Ya existe un usuario con ese correo.");
        Estudiante e = new Estudiante(cod, nom, cor, Seguridad.hash(password), car, sem, 0);
        datos.getUsuarios().add(e);
        datos.guardarUsuarios();
        return e;
    }

    /** Inicia sesión; tras 3 intentos fallidos la cuenta queda bloqueada. */
    public Usuario login(String codigo, String password) throws DutsException {
        String cod = Validador.requerido("Código", codigo);
        if (password == null || password.isEmpty())
            throw new ValidacionException("El campo 'Contraseña' es obligatorio.");
        Usuario u = datos.buscarUsuario(cod);
        if (u == null) throw new CredencialesInvalidasException("Código o contraseña incorrectos.");
        if (u.isBloqueado())
            throw new CuentaBloqueadaException("La cuenta está bloqueada por 3 intentos fallidos. Contacta al administrador.");
        if (!u.verificarPassword(password)) {
            u.registrarIntentoFallido();
            datos.guardarUsuarios();
            if (u.isBloqueado())
                throw new CuentaBloqueadaException("Cuenta bloqueada tras 3 intentos fallidos. Contacta al administrador.");
            throw new CredencialesInvalidasException("Código o contraseña incorrectos. Intentos restantes: "
                    + (Usuario.MAX_INTENTOS - u.getIntentosFallidos()));
        }
        u.setIntentosFallidos(0);
        datos.guardarUsuarios();
        return u;
    }

    public void cambiarPassword(Usuario u, String actual, String nueva, String confirmacion) throws DutsException {
        if (actual == null || !u.verificarPassword(actual))
            throw new CredencialesInvalidasException("La contraseña actual es incorrecta.");
        Validador.password(nueva);
        if (!nueva.equals(confirmacion))
            throw new ValidacionException("La nueva contraseña y su confirmación no coinciden.");
        if (nueva.equals(actual))
            throw new ValidacionException("La nueva contraseña debe ser distinta de la actual.");
        u.setPasswordHash(Seguridad.hash(nueva));
        datos.guardarUsuarios();
    }

    public void editarPerfil(Usuario u, String nombre, String correo, String extra, int semestre) throws DutsException {
        String nom = Validador.nombre(nombre);
        String cor = Validador.correo(correo);
        String ex = Validador.requerido(u instanceof Estudiante ? "Carrera" : "Dependencia", extra);
        for (Usuario o : datos.getUsuarios())
            if (o != u && o.getCorreo().equalsIgnoreCase(cor))
                throw new ValidacionException("Ese correo ya está registrado por otro usuario.");
        u.setNombre(nom);
        u.setCorreo(cor);
        if (u instanceof Estudiante est) { est.setCarrera(ex); est.setSemestre(Validador.semestre(semestre)); }
        else if (u instanceof Administrador adm) adm.setDependencia(ex);
        datos.guardarUsuarios();
    }

    public void desbloquear(Usuario u) throws DutsException {
        u.reiniciarIntentos();
        datos.guardarUsuarios();
    }

    public List<Estudiante> estudiantes() {
        List<Estudiante> r = new ArrayList<>();
        for (Usuario u : datos.getUsuarios()) if (u instanceof Estudiante e) r.add(e);
        return r;
    }

    /** Posición (1 = más DUTS) de un estudiante en el ranking general. */
    public int posicionEnRanking(Estudiante e) {
        List<Estudiante> r = ranking(Integer.MAX_VALUE);
        return r.indexOf(e) + 1;
    }

    /** Ranking: los N estudiantes con más DUTS (orden descendente). */
    public List<Estudiante> ranking(int n) {
        List<Estudiante> r = estudiantes();
        r.sort(Comparator.comparingLong(Estudiante::getSaldo).reversed());
        return r.subList(0, Math.min(n, r.size()));
    }
}
