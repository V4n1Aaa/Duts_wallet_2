package duts.gui;

import duts.excepciones.DutsException;
import duts.modelo.Estudiante;
import duts.modelo.Novedad;
import duts.servicio.Datos;
import duts.servicio.ServicioFinanzas;
import duts.servicio.ServicioNovedades;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** El administrador registra la asistencia y los DUTS se acreditan automáticamente. */
public class PanelAsistencia extends JPanel implements Refrescable {
    private final ServicioNovedades servicio;
    private final JComboBox<Novedad> cmbNovedad = new JComboBox<>();
    private final JTextField txtCodigo = new JTextField(15);

    public PanelAsistencia(Datos datos) {
        this.servicio = new ServicioNovedades(datos, new ServicioFinanzas(datos));
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(20, 40, 20, 40));
        add(Ui.subtitulo("Registrar asistencia y acreditar DUTS"), BorderLayout.NORTH);

        cmbNovedad.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                Novedad n = (Novedad) v;
                return super.getListCellRendererComponent(l,
                        n == null ? "" : n.getTitulo() + "  (+" + Ui.fmt(n.getRecompensa()) + " DUTS)", i, s, f);
            }
        });
        JPanel form = Ui.formulario();
        Ui.fila(form, 0, "Novedad:", cmbNovedad);
        Ui.fila(form, 1, "Código del estudiante:", txtCodigo);
        JPanel centro = new JPanel(new FlowLayout(FlowLayout.LEFT));
        centro.add(form);
        add(centro, BorderLayout.CENTER);
        JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT));
        b.add(Ui.boton("Registrar asistencia", e -> registrar()));
        add(b, BorderLayout.SOUTH);
        refrescar();
    }

    @Override
    public void refrescar() {
        cmbNovedad.removeAllItems();
        for (Novedad n : servicio.listar()) cmbNovedad.addItem(n);
    }

    private void registrar() {
        Novedad n = (Novedad) cmbNovedad.getSelectedItem();
        try {
            if (n == null) { Ui.error(this, "No hay novedades registradas."); return; }
            Estudiante e = servicio.registrarAsistencia(n.getId(), txtCodigo.getText());
            Ui.info(this, "Asistencia registrada. Se acreditaron " + Ui.fmt(n.getRecompensa())
                    + " DUTS a " + e.getNombre() + ".\nNuevo saldo: " + Ui.fmt(e.getSaldo()) + " DUTS.");
            txtCodigo.setText("");
        } catch (DutsException ex) {
            Ui.error(this, ex.getMessage());
        }
    }
}
