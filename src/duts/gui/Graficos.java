package duts.gui;

import java.awt.*;
import java.awt.geom.Path2D;
import java.util.Locale;
import javax.swing.JComponent;

/** Gráficos sencillos dibujados con Java2D (sin librerías externas): línea y barras. */
public final class Graficos {
    private Graficos() { }

    static String compacto(long v) {
        if (v >= 10_000) return (v / 1000) + "k";
        if (v >= 1_000) return String.format(Locale.forLanguageTag("es-CO"), "%.1fk", v / 1000.0);
        return String.valueOf(v);
    }

    private static Color conAlfa(Color c, int alfa) { return new Color(c.getRed(), c.getGreen(), c.getBlue(), alfa); }

    /** Base común: fondo, borde y título del gráfico. */
    private abstract static class Base extends JComponent {
        protected String titulo = "";

        Base() { setPreferredSize(new Dimension(320, 210)); }

        protected Graphics2D preparar(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setColor(getBackground());
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(conAlfa(getForeground(), 70));
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g.setColor(getForeground());
            g.setFont(fuente(Font.BOLD, 13f));
            g.drawString(titulo, 12, 20);
            return g;
        }

        protected Font fuente(int estilo, float tam) {
            Font f = getFont() == null ? new Font(Font.SANS_SERIF, Font.PLAIN, 12) : getFont();
            return f.deriveFont(estilo, tam);
        }
    }

    /** Gráfico de línea con área (evolución del saldo en el tiempo). */
    public static class Linea extends Base {
        private long[] valores = new long[0];
        private String etiquetaInicio = "", etiquetaFin = "";

        public void setDatos(String titulo, long[] valores, String etiquetaInicio, String etiquetaFin) {
            this.titulo = titulo; this.valores = valores;
            this.etiquetaInicio = etiquetaInicio; this.etiquetaFin = etiquetaFin;
            repaint();
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = preparar(g0);
            int n = valores.length;
            if (n >= 2) {
                int izq = 66, der = 18, arr = 38, aba = 30;
                int w = getWidth() - izq - der, h = getHeight() - arr - aba;
                long min = Long.MAX_VALUE, max = Long.MIN_VALUE;
                for (long v : valores) { min = Math.min(min, v); max = Math.max(max, v); }
                double rango = max - min, lo, hi;
                if (rango == 0) { lo = Math.max(0, min * 0.9 - 1); hi = max * 1.1 + 1; }
                else { lo = Math.max(0, min - rango * 0.15); hi = max + rango * 0.15; }

                g.setFont(fuente(Font.PLAIN, 11f));
                FontMetrics fm = g.getFontMetrics();
                for (int i = 0; i <= 4; i++) {
                    int y = arr + h - (int) Math.round(h * i / 4.0);
                    g.setColor(conAlfa(getForeground(), 45));
                    g.drawLine(izq, y, izq + w, y);
                    String s = Ui.fmt(Math.round(lo + (hi - lo) * i / 4.0));
                    g.setColor(conAlfa(getForeground(), 200));
                    g.drawString(s, izq - 8 - fm.stringWidth(s), y + fm.getAscent() / 2 - 1);
                }
                Path2D.Double linea = new Path2D.Double(), area = new Path2D.Double();
                area.moveTo(izq, arr + h);
                double ux = 0, uy = 0;
                for (int i = 0; i < n; i++) {
                    ux = izq + w * i / (n - 1.0);
                    uy = arr + h - h * (valores[i] - lo) / (hi - lo);
                    if (i == 0) linea.moveTo(ux, uy); else linea.lineTo(ux, uy);
                    area.lineTo(ux, uy);
                }
                area.lineTo(izq + w, arr + h);
                area.closePath();
                Color ac = Tema.acento();
                g.setColor(conAlfa(ac, 55));
                g.fill(area);
                g.setColor(ac);
                g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(linea);
                g.fillOval((int) ux - 4, (int) uy - 4, 8, 8);
                g.setStroke(new BasicStroke(1f));
                g.setColor(conAlfa(getForeground(), 200));
                g.drawString(etiquetaInicio, izq, arr + h + 18);
                g.drawString(etiquetaFin, izq + w - fm.stringWidth(etiquetaFin), arr + h + 18);
            }
            g.dispose();
        }
    }

    /** Gráfico de barras verticales con valor sobre cada barra y etiqueta debajo. */
    public static class Barras extends Base {
        private String[] etiquetas = new String[0];
        private long[] valores = new long[0];

        public void setDatos(String titulo, String[] etiquetas, long[] valores) {
            this.titulo = titulo; this.etiquetas = etiquetas; this.valores = valores;
            repaint();
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = preparar(g0);
            int n = valores.length;
            if (n > 0) {
                int izq = 14, der = 14, arr = 42, aba = 30;
                int w = getWidth() - izq - der, h = getHeight() - arr - aba;
                long max = 1;
                for (long v : valores) max = Math.max(max, v);
                double slot = (double) w / n, ancho = Math.min(slot * 0.62, 64);
                g.setFont(fuente(Font.PLAIN, 11f));
                FontMetrics fm = g.getFontMetrics();
                g.setColor(conAlfa(getForeground(), 90));
                g.drawLine(izq, arr + h, izq + w, arr + h);
                for (int i = 0; i < n; i++) {
                    double x = izq + slot * i + (slot - ancho) / 2;
                    int alto = (int) Math.round(h * (double) valores[i] / max);
                    g.setColor(Tema.acento());
                    g.fillRoundRect((int) x, arr + h - alto, (int) ancho, alto, 6, 6);
                    String v = compacto(valores[i]);
                    g.setColor(getForeground());
                    g.drawString(v, (int) (x + (ancho - fm.stringWidth(v)) / 2), arr + h - alto - 5);
                    String e = etiquetas[i];
                    while (e.length() > 1 && fm.stringWidth(e) > slot - 2) e = e.substring(0, e.length() - 1);
                    g.setColor(conAlfa(getForeground(), 210));
                    g.drawString(e, (int) (izq + slot * i + (slot - fm.stringWidth(e)) / 2), arr + h + 17);
                }
            }
            g.dispose();
        }
    }
}
