package duts.util;

import duts.excepciones.ValidacionException;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/** Foto de perfil de cada usuario: se guarda reducida como data/fotos/CODIGO.png. */
public final class Fotos {
    private static final Path DIR = Paths.get("data", "fotos");
    private static final long MAX_BYTES = 10L * 1024 * 1024;
    private static final int MAX_LADO = 300;

    private Fotos() { }

    private static Path ruta(String codigo) {
        return DIR.resolve(codigo.replaceAll("[^A-Za-z0-9_-]", "_") + ".png");
    }

    /** Devuelve la foto guardada del usuario o null si no tiene. */
    public static BufferedImage cargar(String codigo) {
        try {
            Path p = ruta(codigo);
            return Files.exists(p) ? ImageIO.read(p.toFile()) : null;
        } catch (IOException e) {
            return null;
        }
    }

    /** Lee la imagen elegida, la reduce (máx. 300 px) y la guarda como PNG. */
    public static void guardar(String codigo, File origen) throws ValidacionException {
        if (origen == null || !origen.isFile())
            throw new ValidacionException("No se encontró el archivo seleccionado.");
        if (origen.length() > MAX_BYTES)
            throw new ValidacionException("La imagen pesa más de 10 MB. Elige una más liviana.");
        try {
            BufferedImage img = ImageIO.read(origen);
            if (img == null)
                throw new ValidacionException("El archivo no es una imagen válida. Usa PNG, JPG o GIF.");
            double escala = Math.min(1.0, (double) MAX_LADO / Math.max(img.getWidth(), img.getHeight()));
            int w = Math.max(1, (int) Math.round(img.getWidth() * escala));
            int h = Math.max(1, (int) Math.round(img.getHeight() * escala));
            BufferedImage red = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = red.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.drawImage(img, 0, 0, w, h, null);
            g.dispose();
            Files.createDirectories(DIR);
            ImageIO.write(red, "png", ruta(codigo).toFile());
        } catch (IOException e) {
            throw new ValidacionException("No se pudo guardar la imagen: " + e.getMessage());
        }
    }

    public static void eliminar(String codigo) {
        try { Files.deleteIfExists(ruta(codigo)); } catch (IOException ignorado) { }
    }

    /** Recorta la imagen al cuadrado central y la deja circular, de 'tam' píxeles. */
    public static ImageIcon circular(BufferedImage img, int tam) {
        BufferedImage r = new BufferedImage(tam, tam, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = r.createGraphics();
        activarCalidad(g);
        g.setClip(new Ellipse2D.Double(0, 0, tam, tam));
        int lado = Math.min(img.getWidth(), img.getHeight());
        int x = (img.getWidth() - lado) / 2, y = (img.getHeight() - lado) / 2;
        g.drawImage(img, 0, 0, tam, tam, x, y, x + lado, y + lado, null);
        g.setClip(null);
        g.setColor(new Color(140, 85, 85));
        g.setStroke(new BasicStroke(3f));
        g.draw(new Ellipse2D.Double(1.5, 1.5, tam - 3, tam - 3));
        g.dispose();
        return new ImageIcon(r);
    }

    /** Círculo con las iniciales del nombre, para quien aún no tiene foto. */
    public static ImageIcon iniciales(String nombre, int tam) {
        StringBuilder sb = new StringBuilder();
        for (String p : nombre.trim().split("\\s+"))
            if (!p.isEmpty() && sb.length() < 2) sb.append(Character.toUpperCase(p.charAt(0)));
        BufferedImage r = new BufferedImage(tam, tam, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = r.createGraphics();
        activarCalidad(g);
        g.setColor(new Color(0x3F, 0x20, 0x21));
        g.fillOval(0, 0, tam, tam);
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, tam / 3));
        FontMetrics fm = g.getFontMetrics();
        String t = sb.toString();
        g.drawString(t, (tam - fm.stringWidth(t)) / 2, (tam - fm.getHeight()) / 2 + fm.getAscent());
        g.dispose();
        return new ImageIcon(r);
    }

    private static void activarCalidad(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }
}
