package duts.gui;

import duts.excepciones.DutsException;
import duts.persistencia.ArchivoTexto;
import duts.servicio.Datos;
import duts.servicio.Mantenimiento;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Horario semanal editable, guardado por estudiante en data/horario_CODIGO.txt. */
public class PanelHorario extends JPanel {
    private static final String[] COLUMNAS = {"Hora", "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado"};
    private final ArchivoTexto<String[]> archivo;
    private final DefaultTableModel modelo = new DefaultTableModel(COLUMNAS, 0) {
        @Override public boolean isCellEditable(int f, int c) { return c > 0; }
    };

    public PanelHorario(String codigo) {
        archivo = new ArchivoTexto<>(Datos.DIR + "/horario_" + codigo + ".txt",
                fila -> String.join("|", Arrays.stream(fila).map(Datos::esc).toArray(String[]::new)),
                linea -> linea.split("\\|", -1));
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 20, 15, 20));
        add(Ui.subtitulo("Horario semanal (doble clic en una celda para editar)"), BorderLayout.NORTH);
        cargar();
        JTable t = Ui.tabla(modelo);
        t.setRowHeight(26);
        t.setSurrendersFocusOnKeystroke(true);
        t.getColumnModel().getColumn(0).setMaxWidth(110);
        add(new JScrollPane(t), BorderLayout.CENTER);
        JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT));
        b.add(Ui.boton("Guardar horario", e -> { if (t.isEditing()) t.getCellEditor().stopCellEditing(); guardar(); }));
        b.add(Ui.boton("Limpiar", e -> limpiar()));
        add(b, BorderLayout.SOUTH);
    }

    private void cargar() {
        try {
            List<String[]> filas = archivo.cargar();
            if (filas.size() == 16) {
                for (String[] f : filas) modelo.addRow(f.length == COLUMNAS.length ? f : Arrays.copyOf(f, COLUMNAS.length));
                return;
            }
        } catch (IOException e) {
            Mantenimiento.registrarError("Horario: " + e.getMessage());
        }
        for (int h = 6; h < 22; h++) {
            Object[] fila = new Object[COLUMNAS.length];
            Arrays.fill(fila, "");
            fila[0] = String.format("%02d:00-%02d:00", h, h + 1);
            modelo.addRow(fila);
        }
    }

    private void guardar() {
        List<String[]> filas = new ArrayList<>();
        for (int i = 0; i < modelo.getRowCount(); i++) {
            String[] f = new String[COLUMNAS.length];
            for (int c = 0; c < f.length; c++) f[c] = String.valueOf(modelo.getValueAt(i, c) == null ? "" : modelo.getValueAt(i, c));
            filas.add(f);
        }
        try {
            archivo.guardar(filas);
            Ui.info(this, "Horario guardado.");
        } catch (IOException e) {
            Mantenimiento.registrarError("Horario: " + e.getMessage());
            Ui.error(this, "No se pudo guardar el horario: " + e.getMessage());
        }
    }

    private void limpiar() {
        if (!Ui.confirmar(this, "¿Borrar todo el horario?")) return;
        for (int i = 0; i < modelo.getRowCount(); i++)
            for (int c = 1; c < COLUMNAS.length; c++) modelo.setValueAt("", i, c);
    }
}
