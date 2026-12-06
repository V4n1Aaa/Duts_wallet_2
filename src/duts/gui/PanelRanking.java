package duts.gui;

import duts.modelo.Estudiante;
import duts.servicio.Datos;
import duts.servicio.ServicioUsuarios;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Top 8 de estudiantes con más DUTS. */
public class PanelRanking extends JPanel implements Refrescable {
    private final ServicioUsuarios servicio;
    private final DefaultTableModel modelo = Ui.modelo("Puesto", "Código", "Nombre", "Carrera", "Semestre", "DUTS");

    public PanelRanking(Datos datos) {
        this.servicio = new ServicioUsuarios(datos);
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 20, 15, 20));
        add(Ui.subtitulo("Ranking - Top 8 estudiantes con más DUTS"), BorderLayout.NORTH);
        JTable t = Ui.tabla(modelo);
        t.getColumnModel().getColumn(0).setMaxWidth(70);
        add(new JScrollPane(t), BorderLayout.CENTER);
        refrescar();
    }

    @Override
    public void refrescar() {
        modelo.setRowCount(0);
        List<Estudiante> top = servicio.ranking(8);
        for (int i = 0; i < top.size(); i++) {
            Estudiante e = top.get(i);
            modelo.addRow(new Object[]{(i + 1) + "°", e.getCodigo(), e.getNombre(), e.getCarrera(), e.getSemestre(), Ui.fmt(e.getSaldo())});
        }
    }
}
