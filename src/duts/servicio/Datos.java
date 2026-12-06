package duts.servicio;

import duts.excepciones.DutsException;
import duts.modelo.*;
import duts.persistencia.ArchivoTexto;
import duts.persistencia.IPersistencia;
import duts.util.Seguridad;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Contexto de datos de la aplicación. Mantiene en memoria las colecciones
 * (ArrayList) y las sincroniza con archivos de texto en la carpeta "data".
 */
public class Datos {
    public static final String DIR = "data";

    private List<Usuario> usuarios = new ArrayList<>();
    private List<Movimiento> movimientos = new ArrayList<>();
    private List<Novedad> novedades = new ArrayList<>();
    private List<Asistencia> asistencias = new ArrayList<>();

    private final ArchivoTexto<Usuario> pUsuarios =
            new ArchivoTexto<>(DIR + "/usuarios.txt", Datos::usuarioALinea, Datos::lineaAUsuario);
    private final ArchivoTexto<Movimiento> pMovimientos =
            new ArchivoTexto<>(DIR + "/movimientos.txt", Datos::movimientoALinea, Datos::lineaAMovimiento);
    private final ArchivoTexto<Novedad> pNovedades =
            new ArchivoTexto<>(DIR + "/novedades.txt", Datos::novedadALinea, Datos::lineaANovedad);
    private final ArchivoTexto<Asistencia> pAsistencias =
            new ArchivoTexto<>(DIR + "/asistencias.txt", Datos::asistenciaALinea, Datos::lineaAAsistencia);

    // ---------- carga / guardado ----------
    public void cargarTodo() throws IOException {
        usuarios = pUsuarios.cargar();
        movimientos = pMovimientos.cargar();
        novedades = pNovedades.cargar();
        asistencias = pAsistencias.cargar();
        for (String l : getLineasInvalidas())
            Mantenimiento.registrarError("Línea dañada omitida al cargar: " + l);
    }

    public List<String> getLineasInvalidas() {
        List<String> r = new ArrayList<>();
        r.addAll(pUsuarios.getLineasInvalidas());
        r.addAll(pMovimientos.getLineasInvalidas());
        r.addAll(pNovedades.getLineasInvalidas());
        r.addAll(pAsistencias.getLineasInvalidas());
        return r;
    }

    public void guardarUsuarios() throws DutsException { guardar(pUsuarios, usuarios, "usuarios"); }
    public void guardarMovimientos() throws DutsException { guardar(pMovimientos, movimientos, "movimientos"); }
    public void guardarNovedades() throws DutsException { guardar(pNovedades, novedades, "novedades"); }
    public void guardarAsistencias() throws DutsException { guardar(pAsistencias, asistencias, "asistencias"); }

    public void guardarTodo() throws DutsException {
        guardarUsuarios(); guardarMovimientos(); guardarNovedades(); guardarAsistencias();
    }

    private <T> void guardar(IPersistencia<T> p, List<T> lista, String nombre) throws DutsException {
        try {
            p.guardar(lista);
        } catch (IOException e) {
            Mantenimiento.registrarError("No se pudo guardar " + nombre + ": " + e.getMessage());
            throw new DutsException("No se pudo guardar " + nombre + ": " + e.getMessage(), e);
        }
    }

    // ---------- acceso ----------
    public List<Usuario> getUsuarios() { return usuarios; }
    public List<Movimiento> getMovimientos() { return movimientos; }
    public List<Novedad> getNovedades() { return novedades; }
    public List<Asistencia> getAsistencias() { return asistencias; }

    public Usuario buscarUsuario(String codigo) {
        if (codigo == null) return null;
        for (Usuario u : usuarios) if (u.getCodigo().equalsIgnoreCase(codigo.trim())) return u;
        return null;
    }

    public int siguienteIdNovedad() {
        int max = 0;
        for (Novedad n : novedades) max = Math.max(max, n.getId());
        return max + 1;
    }

    // ---------- datos de demostración ----------
    /** Si no hay usuarios, crea un administrador, 8 estudiantes y 4 novedades de ejemplo. */
    public void sembrarSiVacio() throws DutsException {
        if (!usuarios.isEmpty()) return;
        usuarios.add(new Administrador("admin", "Administrador UTS", "admin@uts.edu.co",
                Seguridad.hash("admin123"), "Bienestar Institucional"));
        Object[][] demo = {
            {"1001", "Laura Gómez", "Ingeniería de Sistemas", 6, 42000L},
            {"1002", "Carlos Pérez", "Electrónica", 8, 58500L},
            {"1003", "María Rojas", "Administración", 3, 15000L},
            {"1004", "Andrés Silva", "Ingeniería de Sistemas", 9, 66000L},
            {"1005", "Sofía Díaz", "Mecatrónica", 5, 30250L},
            {"1006", "Julián Ortiz", "Contaduría", 2, 8200L},
            {"1007", "Valentina Cruz", "Electrónica", 7, 51000L},
            {"1008", "Daniel Torres", "Ingeniería de Sistemas", 4, 23400L}
        };
        // Movimientos recientes (hace N días, monto) para que el dashboard tenga historial que graficar
        long[][] recientes = {{25, 1500}, {14, 2000}, {6, 1200}, {2, 800}};
        String[] eventos = {"Semana de la Ciencia", "Feria Empresarial Uteísta",
                            "Jornada de Ingeniería UTS", "Torneo Deportivo Interprogramas"};
        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime inicio = ahora.minusDays(370);
        int k = 0;
        for (Object[] d : demo) {
            String cod = (String) d[0];
            long saldo = (Long) d[4];
            long extras = 0;
            for (long[] r : recientes) extras += r[1];
            long base = saldo - extras;
            usuarios.add(new Estudiante(cod, (String) d[1], cod + "@correo.uts.edu.co",
                    Seguridad.hash("uts2026"), (String) d[2], (Integer) d[3], saldo));
            movimientos.add(new Movimiento(cod, inicio, TipoMovimiento.AJUSTE, base, base,
                    "Saldo inicial de demostración"));
            long corrido = base;
            for (int i = 0; i < recientes.length; i++) {
                corrido += recientes[i][1];
                movimientos.add(new Movimiento(cod, ahora.minusDays(recientes[i][0] + (k % 3)),
                        TipoMovimiento.ASISTENCIA_EVENTO, recientes[i][1], corrido,
                        "Asistencia: " + eventos[i]));
            }
            k++;
        }
        LocalDate hoy = LocalDate.now();
        novedades.add(new Novedad(1, "Semana de la Ciencia",
                "Conferencias, talleres y muestra de proyectos científicos de las UTS.",
                hoy.plusDays(10), "Auditorio principal", 1500));
        novedades.add(new Novedad(2, "Feria Empresarial Uteísta",
                "Muestra de emprendimientos estudiantiles y ruedas de negocio.",
                hoy.plusDays(20), "Plazoleta central", 2000));
        novedades.add(new Novedad(3, "Jornada de Ingeniería UTS",
                "Charlas técnicas con empresas del sector tecnológico.",
                hoy.plusDays(30), "Bloque de Ingenierías", 1200));
        novedades.add(new Novedad(4, "Torneo Deportivo Interprogramas",
                "Competencias deportivas entre facultades.",
                hoy.plusDays(45), "Coliseo UTS", 800));
        guardarTodo();
    }

    // ---------- serialización (una línea por objeto, separador '|') ----------
    public static String esc(String s) {
        return s == null ? "" : s.replace("|", "/").replace("\r", " ").replace("\n", " ");
    }

    private static String usuarioALinea(Usuario u) {
        String extra;
        long saldo = 0;
        int semestre = 0;
        if (u instanceof Estudiante est) { extra = est.getCarrera(); saldo = est.getSaldo(); semestre = est.getSemestre(); }
        else extra = ((Administrador) u).getDependencia();
        return String.join("|", u.getRol(), esc(u.getCodigo()), esc(u.getNombre()), esc(u.getCorreo()),
                u.getPasswordHash(), String.valueOf(u.getIntentosFallidos()),
                String.valueOf(u.isBloqueado()), esc(extra), String.valueOf(saldo), String.valueOf(semestre));
    }

    private static Usuario lineaAUsuario(String linea) {
        String[] p = linea.split("\\|", -1);
        if (p.length < 9) throw new IllegalArgumentException("usuario incompleto");
        Usuario u;
        // la columna 10 (semestre) no existe en archivos de versiones anteriores: se asume 1
        int semestre = p.length >= 10 && !p[9].isEmpty() ? Integer.parseInt(p[9]) : 1;
        if (p[0].equals("ESTUDIANTE")) u = new Estudiante(p[1], p[2], p[3], p[4], p[7], semestre, Long.parseLong(p[8]));
        else if (p[0].equals("ADMINISTRADOR")) u = new Administrador(p[1], p[2], p[3], p[4], p[7]);
        else throw new IllegalArgumentException("rol desconocido");
        u.setIntentosFallidos(Integer.parseInt(p[5]));
        u.setBloqueado(Boolean.parseBoolean(p[6]));
        return u;
    }

    private static String movimientoALinea(Movimiento m) {
        return String.join("|", esc(m.getCodigoUsuario()), m.getFecha().toString(), m.getTipo().name(),
                String.valueOf(m.getMonto()), String.valueOf(m.getSaldoResultante()), esc(m.getDescripcion()));
    }

    private static Movimiento lineaAMovimiento(String linea) {
        String[] p = linea.split("\\|", -1);
        if (p.length < 6) throw new IllegalArgumentException("movimiento incompleto");
        return new Movimiento(p[0], LocalDateTime.parse(p[1]), TipoMovimiento.valueOf(p[2]),
                Long.parseLong(p[3]), Long.parseLong(p[4]), p[5]);
    }

    private static String novedadALinea(Novedad n) {
        return String.join("|", String.valueOf(n.getId()), esc(n.getTitulo()), esc(n.getDescripcion()),
                n.getFecha().toString(), esc(n.getLugar()), String.valueOf(n.getRecompensa()));
    }

    private static Novedad lineaANovedad(String linea) {
        String[] p = linea.split("\\|", -1);
        if (p.length < 6) throw new IllegalArgumentException("novedad incompleta");
        return new Novedad(Integer.parseInt(p[0]), p[1], p[2], LocalDate.parse(p[3]), p[4], Long.parseLong(p[5]));
    }

    private static String asistenciaALinea(Asistencia a) {
        return String.join("|", String.valueOf(a.getIdNovedad()), esc(a.getCodigoEstudiante()), a.getFecha().toString());
    }

    private static Asistencia lineaAAsistencia(String linea) {
        String[] p = linea.split("\\|", -1);
        if (p.length < 3) throw new IllegalArgumentException("asistencia incompleta");
        return new Asistencia(Integer.parseInt(p[0]), p[1], LocalDateTime.parse(p[2]));
    }
}
