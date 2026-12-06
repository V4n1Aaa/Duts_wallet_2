package duts.gui;

import java.awt.*;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Utilidades para construir las ventanas de forma consistente. */
public final class Ui {
    private static final NumberFormat FORMATO = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CO"));
    private Ui() { }

    public static String fmt(long n) { return FORMATO.format(n); }

    public static JLabel titulo(String texto) {
        JLabel l = new JLabel(texto, SwingConstants.CENTER);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 22f));
        l.putClientProperty("acento", Boolean.TRUE);
        return l;
    }

    public static JLabel subtitulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 15f));
        l.putClientProperty("acento", Boolean.TRUE);
        return l;
    }

    /** Franja de color institucional con título y subtítulo (cabecera de las ventanas). */
    public static JPanel cabecera(String titulo, String subtitulo) {
        JPanel p = new JPanel(new GridLayout(subtitulo == null ? 1 : 2, 1, 0, 2));
        p.setBorder(new EmptyBorder(14, 20, 14, 20));
        p.putClientProperty("banda", Boolean.TRUE);
        JLabel t = new JLabel(titulo, SwingConstants.CENTER);
        t.setFont(t.getFont().deriveFont(Font.BOLD, 24f));
        t.putClientProperty("banda", Boolean.TRUE);
        p.add(t);
        if (subtitulo != null) {
            JLabel s = new JLabel(subtitulo, SwingConstants.CENTER);
            s.putClientProperty("banda", Boolean.TRUE);
            p.add(s);
        }
        return p;
    }

    /** Tarjeta de indicador (KPI): título pequeño y valor grande. */
    public static JPanel tarjeta(String titulo, JLabel valor) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 2));
        p.putClientProperty("tarjeta", Boolean.TRUE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 5, 1, 1, new Color(140, 85, 85)),
                new EmptyBorder(8, 10, 8, 10)));
        JLabel t = new JLabel(titulo);
        t.setFont(t.getFont().deriveFont(Font.PLAIN, 12f));
        valor.setFont(valor.getFont().deriveFont(Font.BOLD, 22f));
        valor.putClientProperty("acento", Boolean.TRUE);
        p.add(t);
        p.add(valor);
        return p;
    }

    public static JButton boton(String texto, ActionListener accion) {
        JButton b = new JButton(texto);
        b.addActionListener(accion);
        b.setFocusPainted(false);
        return b;
    }

    public static JPanel formulario() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        return p;
    }

    /** Agrega una fila "etiqueta + campo" en un panel GridBagLayout. */
    public static void fila(JPanel p, int y, String etiqueta, JComponent campo) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = y; g.insets = new Insets(5, 5, 5, 5); g.anchor = GridBagConstraints.WEST;
        g.gridx = 0; p.add(new JLabel(etiqueta), g);
        g.gridx = 1; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL; p.add(campo, g);
    }

    public static DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int f, int c) { return false; }
        };
    }

    public static JTable tabla(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setRowHeight(24);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    public static void info(Component padre, String msg) {
        JOptionPane.showMessageDialog(padre, msg, "DUTS Wallet", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component padre, String msg) {
        JOptionPane.showMessageDialog(padre, msg, "Atención", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirmar(Component padre, String msg) {
        return JOptionPane.showConfirmDialog(padre, msg, "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
