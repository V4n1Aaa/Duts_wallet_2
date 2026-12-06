package duts.servicio;

import duts.excepciones.*;
import duts.modelo.*;
import duts.util.Validador;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** CRUD de novedades institucionales y registro de asistencia. */
public class ServicioNovedades {
    private final Datos datos;
    private final ServicioFinanzas finanzas;

    public ServicioNovedades(Datos datos, ServicioFinanzas finanzas) {
        this.datos = datos;
        this.finanzas = finanzas;
    }

    public List<Novedad> listar() { return new ArrayList<>(datos.getNovedades()); }

    /** Búsqueda por texto en título, descripción o lugar (sin distinguir mayúsculas). */
    public List<Novedad> buscar(String texto) {
        String t = texto == null ? "" : texto.trim().toLowerCase();
        List<Novedad> r = new ArrayList<>();
        for (Novedad n : datos.getNovedades())
            if (t.isEmpty() || n.getTitulo().toLowerCase().contains(t)
                    || n.getDescripcion().toLowerCase().contains(t)
                    || n.getLugar().toLowerCase().contains(t)) r.add(n);
        return r;
    }

    public Novedad porId(int id) {
        for (Novedad n : datos.getNovedades()) if (n.getId() == id) return n;
        return null;
    }

    public Novedad crear(String titulo, String descripcion, String fecha, String lugar, String recompensa) throws DutsException {
        Novedad n = new Novedad(datos.siguienteIdNovedad(),
                Validador.requerido("Título", titulo), Validador.requerido("Descripción", descripcion),
                Validador.fecha(fecha), Validador.requerido("Lugar", lugar),
                Validador.enteroPositivo("Recompensa", recompensa));
        datos.getNovedades().add(n);
        datos.guardarNovedades();
        return n;
    }

    public void actualizar(int id, String titulo, String descripcion, String fecha, String lugar, String recompensa) throws DutsException {
        Novedad n = porId(id);
        if (n == null) throw new ValidacionException("La novedad seleccionada ya no existe.");
        n.setTitulo(Validador.requerido("Título", titulo));
        n.setDescripcion(Validador.requerido("Descripción", descripcion));
        n.setFecha(Validador.fecha(fecha));
        n.setLugar(Validador.requerido("Lugar", lugar));
        n.setRecompensa(Validador.enteroPositivo("Recompensa", recompensa));
        datos.guardarNovedades();
    }

    public void eliminar(int id) throws DutsException {
        Novedad n = porId(id);
        if (n == null) throw new ValidacionException("La novedad seleccionada ya no existe.");
        datos.getNovedades().remove(n);
        datos.getAsistencias().removeIf(a -> a.getIdNovedad() == id);
        datos.guardarNovedades();
        datos.guardarAsistencias();
    }

    /** El administrador registra la asistencia y los DUTS se acreditan automáticamente. */
    public Estudiante registrarAsistencia(int idNovedad, String codigoEstudiante) throws DutsException {
        Novedad n = porId(idNovedad);
        if (n == null) throw new ValidacionException("Seleccione una novedad válida.");
        String cod = Validador.codigo(codigoEstudiante);
        if (!(datos.buscarUsuario(cod) instanceof Estudiante est))
            throw new ValidacionException("No existe un estudiante con el código " + cod + ".");
        for (Asistencia a : datos.getAsistencias())
            if (a.getIdNovedad() == idNovedad && a.getCodigoEstudiante().equalsIgnoreCase(cod))
                throw new ValidacionException("La asistencia de " + est.getNombre() + " ya fue registrada en este evento.");
        finanzas.acreditar(est, n.getRecompensa(), TipoMovimiento.ASISTENCIA_EVENTO, "Asistencia: " + n.getTitulo());
        datos.getAsistencias().add(new Asistencia(idNovedad, est.getCodigo(), LocalDateTime.now()));
        datos.guardarAsistencias();
        return est;
    }
}
