package duts.gui;

import duts.excepciones.DutsException;
import duts.modelo.Movimiento;
import duts.modelo.TipoMovimiento;
import duts.modelo.Usuario;
import duts.servicio.Datos;
import duts.servicio.Mantenimiento;
import duts.servicio.ServicioFinanzas;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * CRUD de DUTS (administrador): recargar saldo (crear), consultar movimientos (leer),
 * corregir recargas/ajustes (actualizar) y eliminarlos. El saldo se recalcula solo.
 */
public class PanelDuts extends JPanel implements Refrescable {
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Datos datos;
    private final ServicioFinanzas servicio;
    private final JTextField txtFiltro = new JTextField(12);
    private final DefaultTableModel modelo = Ui.modelo("Fecha", "Estudiante", "Tipo", "Monto", "Saldo resultante", "Descripción");
    private final JTable tabla = Ui.tabla(modelo);
    private final JTextField txtCodigo = new JTextField(20);
    private final JTextField txtMonto = new JTextField(20);
    private final JTextField txtDescripcion = new JTextField(20);
    private final List<Movimiento> filas = new ArrayList<>();
    private Movimiento seleccionado;

    public PanelDuts(Datos datos) {
        this.datos = datos;
        this.servicio = new ServicioFinanzas(datos);
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
        arriba.add(new JLabel("Código del estudiante:"));
        arriba.add(txtFiltro);
        arriba.add(Ui.boton("Buscar", e -> refrescar()));
        arriba.add(Ui.boton("Ver todos", e -> { txtFiltro.setText(""); refrescar(); }));
        txtFiltro.addActionListener(e -> refrescar());
        add(arriba, BorderLayout.NORTH);

        tabla.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) seleccionar(); });
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel form = Ui.formulario();
        Ui.fila(form, 0, "Código del estudiante:", txtCodigo);
        Ui.fila(form, 1, "Monto (DUTS):", txtMonto);
        Ui.fila(form, 2, "Descripción:", txtDescripcion);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(Ui.boton("Recargar (crear)", e -> crear()));
        botones.add(Ui.boton("Actualizar", e -> actualizar()));
        botones.add(Ui.boton("Eliminar", e -> eliminar()));
        botones.add(Ui.boton("Limpiar", e -> limpiar()));
        JPanel abajo = new JPanel(new BorderLayout());
        abajo.add(form, BorderLayout.CENTER);
        abajo.add(botones, BorderLayout.SOUTH);
        add(abajo, BorderLayout.SOUTH);
        refrescar();
    }

    @Override
    public void refrescar() {
        modelo.setRowCount(0);
        filas.clear();
        seleccionado = null;
        for (Movimiento m : servicio.listarMovimientos(txtFiltro.getText())) {
            filas.add(m);
            Usuario u = datos.buscarUsuario(m.getCodigoUsuario());
            String quien = m.getCodigoUsuario() + (u == null ? "" : " - " + u.getNombre());
            modelo.addRow(new Object[]{m.getFecha().format(FECHA), quien, m.getTipo(),
                    Ui.fmt(m.getMonto()), Ui.fmt(m.getSaldoResultante()), m.getDescripcion()});
        }
    }

    private void seleccionar() {
        int f = tabla.getSelectedRow();
        if (f < 0 || f >= filas.size()) return;
        seleccionado = filas.get(f);
        txtCodigo.setText(seleccionado.getCodigoUsuario());
        txtCodigo.setEditable(false);
        txtMonto.setText(String.valueOf(seleccionado.getMonto()));
        txtDescripcion.setText(seleccionado.getDescripcion());
    }

    private void limpiar() {
        seleccionado = null;
        tabla.clearSelection();
        txtCodigo.setEditable(true);
        txtCodigo.setText(""); txtMonto.setText(""); txtDescripcion.setText("");
    }

    private void crear() {
        ejecutar(() -> {
            Movimiento m = servicio.recargar(txtCodigo.getText(), txtMonto.getText(), txtDescripcion.getText());
            Ui.info(this, "Recarga registrada. Nuevo saldo de " + m.getCodigoUsuario() + ": "
                    + Ui.fmt(m.getSaldoResultante()) + " DUTS.");
        });
    }

    private void actualizar() {
        if (seleccionado == null) { Ui.error(this, "Selecciona un movimiento de la tabla."); return; }
        ejecutar(() -> {
            servicio.actualizarMovimiento(seleccionado, txtMonto.getText(), txtDescripcion.getText());
            Ui.info(this, "Movimiento actualizado y saldo recalculado.");
        });
    }

    private void eliminar() {
        if (seleccionado == null) { Ui.error(this, "Selecciona un movimiento de la tabla."); return; }
        if (seleccionado.getTipo() != TipoMovimiento.RECARGA && seleccionado.getTipo() != TipoMovimiento.AJUSTE) {
            Ui.error(this, "Solo se pueden eliminar recargas y ajustes.");
            return;
        }
        if (!Ui.confirmar(this, "¿Eliminar el movimiento seleccionado? El saldo del estudiante se recalculará.")) return;
        ejecutar(() -> { servicio.eliminarMovimiento(seleccionado); Ui.info(this, "Movimiento eliminado."); });
    }

    private interface Accion { void ejecutar() throws DutsException; }

    private void ejecutar(Accion a) {
        try {
            a.ejecutar();
            limpiar();
            refrescar();
        } catch (DutsException ex) {
            Ui.error(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Mantenimiento.registrarError("CRUD DUTS: " + ex);
            Ui.error(this, "Ocurrió un error inesperado. Revisa el log de errores.");
        }
    }
}
