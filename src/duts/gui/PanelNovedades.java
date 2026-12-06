package duts.gui;

import duts.excepciones.DutsException;
import duts.modelo.Novedad;
import duts.servicio.Datos;
import duts.servicio.Mantenimiento;
import duts.servicio.ServicioFinanzas;
import duts.servicio.ServicioNovedades;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Consulta y búsqueda de novedades; el administrador además puede crear, editar y eliminar. */
public class PanelNovedades extends JPanel implements Refrescable {
    private final ServicioNovedades servicio;
    private final boolean admin;
    private final JTextField txtBuscar = new JTextField(20);
    private final DefaultTableModel modelo = Ui.modelo("ID", "Título", "Fecha", "Lugar", "Recompensa (DUTS)");
    private final JTable tabla = Ui.tabla(modelo);
    private final JTextField txtTitulo = new JTextField(25);
    private final JTextField txtFecha = new JTextField(25);
    private final JTextField txtLugar = new JTextField(25);
    private final JTextField txtRecompensa = new JTextField(25);
    private final JTextArea txtDescripcion = new JTextArea(3, 25);
    private int idSeleccionado = -1;

    public PanelNovedades(Datos datos, boolean admin) {
        this.servicio = new ServicioNovedades(datos, new ServicioFinanzas(datos));
        this.admin = admin;
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
        arriba.add(new JLabel("Buscar:"));
        arriba.add(txtBuscar);
        arriba.add(Ui.boton("Buscar", e -> refrescar()));
        arriba.add(Ui.boton("Ver todas", e -> { txtBuscar.setText(""); refrescar(); }));
        add(arriba, BorderLayout.NORTH);

        txtBuscar.addActionListener(e -> refrescar());
        tabla.getColumnModel().getColumn(0).setMaxWidth(50);
        tabla.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) seleccionar(); });

        JPanel form = Ui.formulario();
        Ui.fila(form, 0, "Título:", txtTitulo);
        Ui.fila(form, 1, "Fecha (yyyy-MM-dd):", txtFecha);
        Ui.fila(form, 2, "Lugar:", txtLugar);
        Ui.fila(form, 3, "Recompensa (DUTS):", txtRecompensa);
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);
        Ui.fila(form, 4, "Descripción:", new JScrollPane(txtDescripcion));

        JPanel abajo = new JPanel(new BorderLayout());
        abajo.add(form, BorderLayout.CENTER);
        if (admin) {
            JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT));
            b.add(Ui.boton("Crear", e -> crear()));
            b.add(Ui.boton("Actualizar", e -> actualizar()));
            b.add(Ui.boton("Eliminar", e -> eliminar()));
            b.add(Ui.boton("Limpiar", e -> limpiarForm()));
            abajo.add(b, BorderLayout.SOUTH);
        } else {
            for (JTextField t : new JTextField[]{txtTitulo, txtFecha, txtLugar, txtRecompensa}) t.setEditable(false);
            txtDescripcion.setEditable(false);
        }
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(abajo, BorderLayout.SOUTH);
        refrescar();
    }

    @Override
    public void refrescar() {
        modelo.setRowCount(0);
        for (Novedad n : servicio.buscar(txtBuscar.getText()))
            modelo.addRow(new Object[]{n.getId(), n.getTitulo(), n.getFecha(), n.getLugar(), Ui.fmt(n.getRecompensa())});
        idSeleccionado = -1;
    }

    private void seleccionar() {
        int f = tabla.getSelectedRow();
        if (f < 0) return;
        Novedad n = servicio.porId((Integer) modelo.getValueAt(f, 0));
        if (n == null) return;
        idSeleccionado = n.getId();
        txtTitulo.setText(n.getTitulo());
        txtFecha.setText(n.getFecha().toString());
        txtLugar.setText(n.getLugar());
        txtRecompensa.setText(String.valueOf(n.getRecompensa()));
        txtDescripcion.setText(n.getDescripcion());
    }

    private void limpiarForm() {
        idSeleccionado = -1;
        tabla.clearSelection();
        txtTitulo.setText(""); txtFecha.setText(""); txtLugar.setText("");
        txtRecompensa.setText(""); txtDescripcion.setText("");
    }

    private void crear() {
        ejecutar(() -> {
            servicio.crear(txtTitulo.getText(), txtDescripcion.getText(), txtFecha.getText(),
                    txtLugar.getText(), txtRecompensa.getText());
            Ui.info(this, "Novedad creada.");
        });
    }

    private void actualizar() {
        if (idSeleccionado < 0) { Ui.error(this, "Selecciona una novedad de la tabla."); return; }
        ejecutar(() -> {
            servicio.actualizar(idSeleccionado, txtTitulo.getText(), txtDescripcion.getText(),
                    txtFecha.getText(), txtLugar.getText(), txtRecompensa.getText());
            Ui.info(this, "Novedad actualizada.");
        });
    }

    private void eliminar() {
        if (idSeleccionado < 0) { Ui.error(this, "Selecciona una novedad de la tabla."); return; }
        if (!Ui.confirmar(this, "¿Eliminar la novedad seleccionada y sus asistencias?")) return;
        ejecutar(() -> { servicio.eliminar(idSeleccionado); Ui.info(this, "Novedad eliminada."); });
    }

    private interface Accion { void ejecutar() throws DutsException; }

    private void ejecutar(Accion a) {
        try {
            a.ejecutar();
            limpiarForm();
            refrescar();
        } catch (DutsException ex) {
            Ui.error(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Mantenimiento.registrarError("Novedades: " + ex);
            Ui.error(this, "Ocurrió un error inesperado. Revisa el log de errores.");
        }
    }
}
