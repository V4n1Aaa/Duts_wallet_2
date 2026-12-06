package duts.servicio;

import duts.excepciones.DutsException;
import duts.modelo.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.*;

/** Log de errores, verificación de integridad y corrección automática de los datos. */
public class Mantenimiento {
    private static final Path LOG = Paths.get(Datos.DIR, "errores.log");
    private final Datos datos;

    public Mantenimiento(Datos datos) { this.datos = datos; }

    public static void registrarError(String mensaje) {
        try {
            Files.createDirectories(LOG.toAbsolutePath().getParent());
            Files.write(LOG, Collections.singletonList(LocalDateTime.now() + "  " + mensaje),
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignorado) {
            System.err.println("No se pudo escribir el log: " + mensaje);
        }
    }

    public static String leerLog() {
        try {
            if (!Files.exists(LOG)) return "(El log de errores está vacío)";
            return String.join("\n", Files.readAllLines(LOG, StandardCharsets.UTF_8));
        } catch (IOException e) {
            return "No se pudo leer el log: " + e.getMessage();
        }
    }

    /** Devuelve la lista de problemas encontrados (vacía = todo en orden). */
    public List<String> verificarIntegridad() {
        List<String> p = new ArrayList<>();
        Set<String> codigos = new HashSet<>();
        for (Usuario u : datos.getUsuarios()) {
            if (!codigos.add(u.getCodigo().toLowerCase())) p.add("Código de usuario duplicado: " + u.getCodigo());
            if (u instanceof Estudiante e) {
                if (e.getSaldo() < 0) p.add("Saldo negativo en " + e.getCodigo() + ": " + e.getSaldo());
                Long ultimo = ultimoSaldoRegistrado(e.getCodigo());
                if (ultimo != null && ultimo != e.getSaldo())
                    p.add("El saldo de " + e.getCodigo() + " (" + e.getSaldo() + ") no coincide con su historial (" + ultimo + ")");
            }
        }
        for (Movimiento m : datos.getMovimientos())
            if (!(datos.buscarUsuario(m.getCodigoUsuario()) instanceof Estudiante))
                p.add("Movimiento huérfano (usuario inexistente): " + m.getCodigoUsuario());
        Set<String> vistas = new HashSet<>();
        for (Asistencia a : datos.getAsistencias()) {
            boolean novOk = datos.getNovedades().stream().anyMatch(n -> n.getId() == a.getIdNovedad());
            if (!novOk || !(datos.buscarUsuario(a.getCodigoEstudiante()) instanceof Estudiante))
                p.add("Asistencia huérfana: novedad " + a.getIdNovedad() + " / " + a.getCodigoEstudiante());
            if (!vistas.add(a.getIdNovedad() + "|" + a.getCodigoEstudiante().toLowerCase()))
                p.add("Asistencia duplicada: novedad " + a.getIdNovedad() + " / " + a.getCodigoEstudiante());
        }
        for (String l : datos.getLineasInvalidas()) p.add("Línea dañada en archivos de datos: " + l);
        return p;
    }

    /** Corrige automáticamente lo que se puede y devuelve la lista de acciones realizadas. */
    public List<String> corregirAutomaticamente() throws DutsException {
        List<String> acciones = new ArrayList<>();
        Set<String> codigos = new HashSet<>();
        Iterator<Usuario> it = datos.getUsuarios().iterator();
        while (it.hasNext()) {
            Usuario u = it.next();
            if (!codigos.add(u.getCodigo().toLowerCase())) {
                it.remove();
                acciones.add("Eliminado usuario duplicado: " + u.getCodigo());
            }
        }
        for (Usuario u : datos.getUsuarios()) {
            if (!(u instanceof Estudiante e)) continue;
            if (e.getSaldo() < 0) { e.setSaldo(0); acciones.add("Saldo negativo corregido a 0 en " + e.getCodigo()); }
            Long ultimo = ultimoSaldoRegistrado(e.getCodigo());
            if (ultimo != null && ultimo != e.getSaldo()) {
                acciones.add("Saldo de " + e.getCodigo() + " ajustado de " + e.getSaldo() + " a " + ultimo + " (según historial)");
                e.setSaldo(ultimo);
            }
        }
        if (datos.getMovimientos().removeIf(m -> !(datos.buscarUsuario(m.getCodigoUsuario()) instanceof Estudiante)))
            acciones.add("Movimientos huérfanos eliminados");
        Set<String> vistas = new HashSet<>();
        if (datos.getAsistencias().removeIf(a ->
                datos.getNovedades().stream().noneMatch(n -> n.getId() == a.getIdNovedad())
                || !(datos.buscarUsuario(a.getCodigoEstudiante()) instanceof Estudiante)
                || !vistas.add(a.getIdNovedad() + "|" + a.getCodigoEstudiante().toLowerCase())))
            acciones.add("Asistencias huérfanas o duplicadas eliminadas");
        if (!datos.getLineasInvalidas().isEmpty())
            acciones.add("Líneas dañadas descartadas al guardar: " + datos.getLineasInvalidas().size());
        datos.guardarTodo();
        for (String a : acciones) registrarError("[CORRECCIÓN] " + a);
        return acciones;
    }

    private Long ultimoSaldoRegistrado(String codigo) {
        Movimiento ult = null;
        for (Movimiento m : datos.getMovimientos())
            if (m.getCodigoUsuario().equalsIgnoreCase(codigo) && (ult == null || !m.getFecha().isBefore(ult.getFecha()))) ult = m;
        return ult == null ? null : ult.getSaldoResultante();
    }
}
