package duts.gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import javax.swing.*;
import javax.swing.text.JTextComponent;

/** Modo claro / oscuro de la aplicación. */
public final class Tema {
    private static boolean oscuro = false;
    /** Pantone 4975 C (#3F2021). */
    public static final Color ACENTO = new Color(0x3F, 0x20, 0x21);
    /** Variante clara del acento, legible sobre fondo oscuro. */
    private static final Color ACENTO_CLARO = new Color(214, 165, 160);
    private static final Color CLARO_FONDO = new Color(247, 245, 245);
    private static final Color CLARO_CAMPO = Color.WHITE;
    private static final Color CLARO_TEXTO = new Color(30, 30, 30);
    private static final Color OSC_FONDO = new Color(38, 40, 43);
    private static final Color OSC_CAMPO = new Color(55, 58, 62);
    private static final Color OSC_TEXTO = new Color(230, 230, 230);

    private Tema() { }

    public static boolean isOscuro() { return oscuro; }
    /** Color de acento legible en el modo actual (se usa en los gráficos). */
    public static Color acento() { return oscuro ? ACENTO_CLARO : ACENTO; }
    public static void alternar() { oscuro = !oscuro; }

    public static void aplicar(Component c) {
        Color fondo = oscuro ? OSC_FONDO : CLARO_FONDO;
        Color campo = oscuro ? OSC_CAMPO : CLARO_CAMPO;
        Color texto = oscuro ? OSC_TEXTO : CLARO_TEXTO;

        if (c instanceof JTextComponent tc) {
            tc.setBackground(campo); tc.setForeground(texto); tc.setCaretColor(texto);
        } else if (c instanceof JTable t) {
            t.setBackground(campo); t.setForeground(texto);
            t.setGridColor(oscuro ? new Color(80, 83, 88) : new Color(214, 210, 210));
            t.setSelectionBackground(ACENTO); t.setSelectionForeground(Color.WHITE);
            t.getTableHeader().setBackground(oscuro ? new Color(70, 73, 78) : new Color(230, 225, 225));
            t.getTableHeader().setForeground(texto);
        } else if (c instanceof JButton b) {
            if (b.getClientProperty("claro") != null) { b.setBackground(Color.WHITE); b.setForeground(ACENTO); }
            else { b.setBackground(ACENTO); b.setForeground(Color.WHITE); }
            b.setOpaque(true);
        } else if (c instanceof JComboBox<?> cb) {
            cb.setBackground(campo); cb.setForeground(texto);
        } else if (c instanceof JTabbedPane tp) {
            // En modo oscuro la pestaña seleccionada usa el color de acento con texto blanco
            UIManager.put("TabbedPane.selected", oscuro ? ACENTO : null);
            tp.updateUI();
            tp.setOpaque(true);
            tp.setBackground(oscuro ? OSC_CAMPO : fondo);
            tp.setForeground(oscuro ? Color.WHITE : texto);
        } else if (c instanceof JProgressBar pb) {
            pb.setForeground(oscuro ? ACENTO_CLARO : ACENTO); pb.setBackground(campo);
        } else if (c instanceof JScrollPane sp) {
            sp.setBackground(fondo); sp.getViewport().setBackground(campo);
        } else if (c instanceof JLabel l) {
            if (l.getClientProperty("banda") != null) l.setForeground(Color.WHITE);
            else l.setForeground(l.getClientProperty("acento") != null
                    ? (oscuro ? ACENTO_CLARO : ACENTO) : texto);
        } else if (c instanceof JComponent jc) {
            if (jc.getClientProperty("banda") != null) { jc.setBackground(ACENTO); jc.setForeground(Color.WHITE); }
            else if (jc.getClientProperty("tarjeta") != null) { jc.setBackground(campo); jc.setForeground(texto); }
            else { jc.setBackground(fondo); jc.setForeground(texto); }
        }
        if (c instanceof Container k) for (Component h : k.getComponents()) aplicar(h);
    }
}
