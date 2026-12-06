package duts.servicio;

import duts.excepciones.*;
import duts.modelo.*;
import duts.util.Validador;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Transferencias P2P, movimientos, promedios de saldo y exportación a CSV. */
public class ServicioFinanzas {
    private final Datos datos;

    public ServicioFinanzas(Datos datos) { this.datos = datos; }

    public void transferir(Estudiante origen, String codigoDestino, String montoTxt, String nota) throws DutsException {
        long monto = Validador.enteroPositivo("Monto", montoTxt);
        String cd = Validador.codigo(codigoDestino);
        if (origen.getCodigo().equalsIgnoreCase(cd))
            throw new ValidacionException("No puedes transferirte DUTS a ti mismo.");
        Usuario u = datos.buscarUsuario(cd);
        if (!(u instanceof Estudiante destino))
            throw new ValidacionException("No existe un estudiante con el código " + cd + ".");

        origen.debitar(monto);          // lanza SaldoInsuficienteException si no alcanza
        destino.acreditar(monto);

        LocalDateTime ahora = LocalDateTime.now();
        String extra = (nota == null || nota.trim().isEmpty()) ? "" : " - " + nota.trim();
        datos.getMovimientos().add(new Movimiento(origen.getCodigo(), ahora, TipoMovimiento.TRANSFERENCIA_ENVIADA,
                monto, origen.getSaldo(), "Enviado a " + destino.getNombre() + " (" + destino.getCodigo() + ")" + extra));
        datos.getMovimientos().add(new Movimiento(destino.getCodigo(), ahora, TipoMovimiento.TRANSFERENCIA_RECIBIDA,
                monto, destino.getSaldo(), "Recibido de " + origen.getNombre() + " (" + origen.getCodigo() + ")" + extra));
        datos.guardarUsuarios();
        datos.guardarMovimientos();
    }

    /** Acredita DUTS y deja el movimiento registrado. */
    public void acreditar(Estudiante e, long monto, TipoMovimiento tipo, String descripcion) throws DutsException {
        e.acreditar(monto);
        datos.getMovimientos().add(new Movimiento(e.getCodigo(), LocalDateTime.now(), tipo, monto, e.getSaldo(), descripcion));
        datos.guardarUsuarios();
        datos.guardarMovimientos();
    }

    /** Movimientos de un usuario en orden cronológico; filtro == null significa todos. */
    public List<Movimiento> movimientosDe(String codigo, TipoMovimiento filtro) {
        List<Movimiento> r = new ArrayList<>();
        for (Movimiento m : datos.getMovimientos())
            if (m.getCodigoUsuario().equalsIgnoreCase(codigo) && (filtro == null || m.getTipo() == filtro)) r.add(m);
        r.sort(Comparator.comparing(Movimiento::getFecha));
        return r;
    }

    /**
     * Promedio del saldo diario durante el periodo: para cada día se toma el saldo
     * al cierre (el de su último movimiento) y se promedia entre todos los días.
     */
    public double promedio(String codigo, Periodo periodo) {
        long suma = 0;
        for (long s : saldoDiario(codigo, periodo.getDias())) suma += s;
        return (double) suma / periodo.getDias();
    }

    /** Saldo al cierre de cada uno de los últimos 'dias' días (el último elemento es hoy). */
    public long[] saldoDiario(String codigo, int dias) {
        List<Movimiento> ms = movimientosDe(codigo, null);
        LocalDate hoy = LocalDate.now();
        long[] r = new long[dias];
        for (int i = 0; i < dias; i++) {
            LocalDateTime cierre = hoy.minusDays(dias - 1 - i).atTime(23, 59, 59);
            long saldo = 0;
            for (Movimiento m : ms) {
                if (m.getFecha().isAfter(cierre)) break;
                saldo = m.getSaldoResultante();
            }
            r[i] = saldo;
        }
        return r;
    }

    // ---------- CRUD de DUTS (administrador) ----------

    /** Tipos de movimiento que el administrador puede editar o borrar (las transferencias y asistencias no). */
    public static boolean esEditable(Movimiento m) {
        return m.getTipo() == TipoMovimiento.RECARGA || m.getTipo() == TipoMovimiento.AJUSTE;
    }

    /** Todos los movimientos (o solo los de un estudiante si 'codigo' no está vacío), del más reciente al más antiguo. */
    public List<Movimiento> listarMovimientos(String codigo) {
        List<Movimiento> r = new ArrayList<>();
        String c = codigo == null ? "" : codigo.trim();
        for (Movimiento m : datos.getMovimientos())
            if (c.isEmpty() || m.getCodigoUsuario().equalsIgnoreCase(c)) r.add(m);
        r.sort(Comparator.comparing(Movimiento::getFecha).reversed());
        return r;
    }

    /** CREATE: recarga DUTS a un estudiante y deja el movimiento registrado. */
    public Movimiento recargar(String codigoEstudiante, String montoTxt, String descripcion) throws DutsException {
        String cod = Validador.codigo(codigoEstudiante);
        long monto = Validador.enteroPositivo("Monto", montoTxt);
        if (!(datos.buscarUsuario(cod) instanceof Estudiante est))
            throw new ValidacionException("No existe un estudiante con el código " + cod + ".");
        String desc = (descripcion == null || descripcion.trim().isEmpty()) ? "Recarga de DUTS" : descripcion.trim();
        acreditar(est, monto, TipoMovimiento.RECARGA, desc);
        return datos.getMovimientos().get(datos.getMovimientos().size() - 1);
    }

    /** UPDATE: cambia monto y descripción de una recarga/ajuste y recalcula el saldo del estudiante. */
    public void actualizarMovimiento(Movimiento m, String montoTxt, String descripcion) throws DutsException {
        if (m == null || !datos.getMovimientos().contains(m))
            throw new ValidacionException("El movimiento seleccionado ya no existe.");
        if (!esEditable(m))
            throw new ValidacionException("Solo se pueden editar recargas y ajustes, no transferencias ni asistencias.");
        long monto = Validador.enteroPositivo("Monto", montoTxt);
        String desc = Validador.requerido("Descripción", descripcion);
        long montoAnterior = m.getMonto();
        String descAnterior = m.getDescripcion();
        m.setMonto(monto);
        m.setDescripcion(desc);
        try {
            recalcular(m.getCodigoUsuario());
        } catch (DutsException ex) {          // si deja el saldo en negativo, se deshace
            m.setMonto(montoAnterior);
            m.setDescripcion(descAnterior);
            throw ex;
        }
        datos.guardarUsuarios();
        datos.guardarMovimientos();
    }

    /** DELETE: elimina una recarga/ajuste y recalcula el saldo del estudiante. */
    public void eliminarMovimiento(Movimiento m) throws DutsException {
        if (m == null || !datos.getMovimientos().contains(m))
            throw new ValidacionException("El movimiento seleccionado ya no existe.");
        if (!esEditable(m))
            throw new ValidacionException("Solo se pueden eliminar recargas y ajustes, no transferencias ni asistencias.");
        int pos = datos.getMovimientos().indexOf(m);
        datos.getMovimientos().remove(m);
        try {
            recalcular(m.getCodigoUsuario());
        } catch (DutsException ex) {
            datos.getMovimientos().add(pos, m);
            throw ex;
        }
        datos.guardarUsuarios();
        datos.guardarMovimientos();
    }

    /**
     * Rehace el saldo de un estudiante recorriendo sus movimientos en orden cronológico
     * (las transferencias enviadas restan, el resto suma). Si en algún punto el saldo
     * quedaría negativo, lanza una excepción sin modificar nada.
     */
    private void recalcular(String codigo) throws DutsException {
        List<Movimiento> ms = movimientosDe(codigo, null);
        long[] saldos = new long[ms.size()];
        long corrido = 0;
        for (int i = 0; i < ms.size(); i++) {
            Movimiento x = ms.get(i);
            corrido += x.getTipo() == TipoMovimiento.TRANSFERENCIA_ENVIADA ? -x.getMonto() : x.getMonto();
            if (corrido < 0)
                throw new ValidacionException("El cambio dejaría el saldo en negativo el " + x.getFecha().toLocalDate()
                        + " (por una transferencia posterior). Operación cancelada.");
            saldos[i] = corrido;
        }
        for (int i = 0; i < ms.size(); i++) ms.get(i).setSaldoResultante(saldos[i]);
        if (datos.buscarUsuario(codigo) instanceof Estudiante e) e.setSaldo(corrido);
    }

    public void exportarCsv(String codigo, Path destino) throws DutsException {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        List<String> lineas = new ArrayList<>();
        lineas.add("\uFEFFFecha,Tipo,Monto,Saldo,Descripcion");
        for (Movimiento m : movimientosDe(codigo, null))
            lineas.add(String.join(",", m.getFecha().format(f), "\"" + m.getTipo() + "\"",
                    String.valueOf(m.getMonto()), String.valueOf(m.getSaldoResultante()),
                    "\"" + m.getDescripcion().replace("\"", "\"\"") + "\""));
        try {
            Files.write(destino, lineas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            Mantenimiento.registrarError("Error exportando CSV: " + e.getMessage());
            throw new DutsException("No se pudo exportar el archivo: " + e.getMessage(), e);
        }
    }
}
