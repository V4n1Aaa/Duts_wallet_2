package duts.gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Calculadora de notas (escala 0.0 - 5.0, nota mínima aprobatoria 3.0). */
public class PanelCalculadora extends JPanel {
    private static final double APRUEBA = 3.0;
    private final DefaultTableModel modelo = new DefaultTableModel(new Object[]{"Actividad", "Nota (0-5)", "Porcentaje (%)"}, 0);
    private final JLabel lblResultado = new JLabel(" ");

    public PanelCalculadora() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 20, 15, 20));
        add(Ui.subtitulo("Calculadora de notas"), BorderLayout.NORTH);
        for (int i = 1; i <= 5; i++) modelo.addRow(new Object[]{"Corte " + i, "", ""});
        add(new JScrollPane(Ui.tabla(modelo)), BorderLayout.CENTER);
        // la tabla de la calculadora sí es editable
        JTable t = (JTable) ((JScrollPane) getComponent(1)).getViewport().getView();
        t.setSurrendersFocusOnKeystroke(true);

        JPanel abajo = new JPanel(new BorderLayout(5, 5));
        JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT));
        b.add(Ui.boton("Agregar fila", e -> modelo.addRow(new Object[]{"Actividad", "", ""})));
        b.add(Ui.boton("Calcular", e -> calcular()));
        b.add(Ui.boton("Limpiar", e -> { for (int i = 0; i < modelo.getRowCount(); i++) { modelo.setValueAt("", i, 1); modelo.setValueAt("", i, 2); } lblResultado.setText(" "); }));
        abajo.add(b, BorderLayout.NORTH);
        lblResultado.setFont(lblResultado.getFont().deriveFont(Font.BOLD, 14f));
        abajo.add(lblResultado, BorderLayout.CENTER);
        add(abajo, BorderLayout.SOUTH);
    }

    private void calcular() {
        double acumulado = 0, porcentaje = 0;
        try {
            for (int i = 0; i < modelo.getRowCount(); i++) {
                String sn = String.valueOf(modelo.getValueAt(i, 1)).trim().replace(',', '.');
                String sp = String.valueOf(modelo.getValueAt(i, 2)).trim().replace(',', '.');
                if (sn.isEmpty() && sp.isEmpty()) continue;
                double nota = Double.parseDouble(sn), pct = Double.parseDouble(sp);
                if (nota < 0 || nota > 5) throw new IllegalArgumentException("Las notas deben estar entre 0 y 5 (fila " + (i + 1) + ").");
                if (pct <= 0 || pct > 100) throw new IllegalArgumentException("El porcentaje debe estar entre 1 y 100 (fila " + (i + 1) + ").");
                acumulado += nota * pct / 100;
                porcentaje += pct;
            }
            if (porcentaje == 0) throw new IllegalArgumentException("Ingresa al menos una nota con su porcentaje.");
            if (porcentaje > 100) throw new IllegalArgumentException("Los porcentajes suman " + porcentaje + "%, no pueden superar 100%.");
        } catch (NumberFormatException ex) {
            Ui.error(this, "Revisa que las notas y porcentajes sean números válidos (ej: 3.5 y 30).");
            return;
        } catch (IllegalArgumentException ex) {
            Ui.error(this, ex.getMessage());
            return;
        }
        String texto = String.format("Acumulado: %.2f sobre %.0f%% evaluado.", acumulado, porcentaje);
        if (porcentaje < 100) {
            double faltante = 100 - porcentaje;
            double necesaria = (APRUEBA - acumulado) / (faltante / 100);
            if (necesaria <= 0) texto += "  Ya apruebas con lo acumulado.";
            else if (necesaria > 5) texto += String.format("  Con el %.0f%% restante necesitarías %.2f: no alcanza para aprobar.", faltante, necesaria);
            else texto += String.format("  Necesitas %.2f en el %.0f%% restante para aprobar (3.0).", necesaria, faltante);
        } else {
            texto += String.format("  Nota final: %.2f - %s.", acumulado, acumulado >= APRUEBA ? "APRUEBA" : "NO APRUEBA");
        }
        lblResultado.setText(texto);
    }
}
