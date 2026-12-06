package duts.gui;

import duts.excepciones.DutsException;
import duts.modelo.Estudiante;
import duts.modelo.Movimiento;
import duts.modelo.TipoMovimiento;
import duts.servicio.Datos;
import duts.servicio.ServicioFinanzas;
import java.awt.*;
import java.io.File;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Historial con filtro por tipo y exportación a CSV. */
public class PanelMovimientos extends JPanel implements Refrescable {
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final Estudiante est;
    private final ServicioFinanzas finanzas;
    private final JComboBox<Object> cmbFiltro = new JComboBox<>();
    private final DefaultTableModel modelo = Ui.modelo("Fecha", "Tipo", "Monto", "Saldo", "Descripción");

    public PanelMovimientos(Datos datos, Estudiante est) {
        this.est = est;
        this.finanzas = new ServicioFinanzas(datos);
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 20, 15, 20));

        cmbFiltro.addItem("Todos");
        for (TipoMovimiento t : TipoMovimiento.values()) cmbFiltro.addItem(t);
        cmbFiltro.addActionListener(e -> refrescar());

        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
        arriba.add(new JLabel("Filtrar por tipo:"));
        arriba.add(cmbFiltro);
        arriba.add(Ui.boton("Exportar a CSV", e -> exportar()));
        add(arriba, BorderLayout.NORTH);

        JTable tabla = Ui.tabla(modelo);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(130);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(160);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(380);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        refrescar();
    }

    @Override
    public void refrescar() {
        modelo.setRowCount(0);
        Object sel = cmbFiltro.getSelectedItem();
        TipoMovimiento filtro = sel instanceof TipoMovimiento t ? t : null;
        java.util.List<Movimiento> lista = finanzas.movimientosDe(est.getCodigo(), filtro);
        for (int i = lista.size() - 1; i >= 0; i--) {          // más recientes primero
            Movimiento m = lista.get(i);
            boolean sale = m.getTipo() == TipoMovimiento.TRANSFERENCIA_ENVIADA;
            modelo.addRow(new Object[]{m.getFecha().format(FECHA), m.getTipo(),
                (sale ? "-" : "+") + Ui.fmt(m.getMonto()), Ui.fmt(m.getSaldoResultante()), m.getDescripcion()});
        }
    }

    private void exportar() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("movimientos_" + est.getCodigo() + ".csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            finanzas.exportarCsv(est.getCodigo(), fc.getSelectedFile().toPath());
            Ui.info(this, "Archivo exportado:\n" + fc.getSelectedFile().getAbsolutePath());
        } catch (DutsException ex) {
            Ui.error(this, ex.getMessage());
        }
    }
}
