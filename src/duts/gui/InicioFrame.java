package duts.gui;

import duts.servicio.Datos;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Menú inicial del prototipo: puerta de entrada a login, registro e información del proyecto. */
public class InicioFrame extends JFrame {
    public static final String NOMBRE = "DUTS Wallet";

    public InicioFrame(Datos datos) {
        super(NOMBRE + " - UTS");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel raiz = new JPanel(new BorderLayout(10, 10));
        raiz.add(Ui.cabecera(NOMBRE, "Plataforma de Inclusión Financiera - UTS"), BorderLayout.NORTH);

        JLabel imagen = new JLabel(cargarImagen(150), SwingConstants.CENTER);
        imagen.setBorder(new EmptyBorder(15, 0, 0, 0));

        JLabel desc = new JLabel("<html><div style='text-align:center;width:300px'>"
                + "Gana <b>DUTS</b> asistiendo a los eventos de la universidad, transfiérelos a tus compañeros "
                + "y sigue tu progreso hacia la meta de <b>70.000 DUTS</b> para tu graduación.</div></html>",
                SwingConstants.CENTER);
        JPanel centro = new JPanel(new BorderLayout());
        centro.setBorder(new EmptyBorder(10, 30, 0, 30));
        centro.add(imagen, BorderLayout.NORTH);
        centro.add(desc, BorderLayout.CENTER);
        raiz.add(centro, BorderLayout.CENTER);

        JPanel botones = new JPanel(new GridLayout(5, 1, 0, 8));
        botones.setBorder(new EmptyBorder(5, 90, 20, 90));
        botones.add(Ui.boton("Iniciar sesión", e -> { new LoginFrame(datos).setVisible(true); dispose(); }));
        botones.add(Ui.boton("Registrarse", e -> { new RegistroFrame(datos).setVisible(true); dispose(); }));
        botones.add(Ui.boton("Acerca del proyecto", e -> Ui.info(this,
                NOMBRE + " - Versión 2\nProyecto de Programación Orientada a Objetos 2026\n"
                + "Unidades Tecnológicas de Santander\n\n"
                + "Persistencia en archivos, herencia, polimorfismo,\nabstracción e interfaces (ver LEEME.txt)."))); 
        botones.add(Ui.boton(Tema.isOscuro() ? "Modo claro" : "Modo oscuro", e -> {
            Tema.alternar();
            ((JButton) e.getSource()).setText(Tema.isOscuro() ? "Modo claro" : "Modo oscuro");
            Tema.aplicar(this);
        }));
        botones.add(Ui.boton("Salir", e -> System.exit(0)));
        raiz.add(botones, BorderLayout.SOUTH);

        setContentPane(raiz);
        pack();
        setSize(Math.max(getWidth(), 460), getHeight());
        setLocationRelativeTo(null);
        Tema.aplicar(this);
    }

    /**
     * Imagen de la pantalla de inicio. Se toma de imagenes/inicio.png (o .jpg) junto al
     * programa: para cambiarla basta reemplazar ese archivo. Si no existe se dibuja una moneda.
     */
    private static Icon cargarImagen(int tam) {
        for (String nombre : new String[]{"imagenes/inicio.png", "imagenes/inicio.jpg", "imagenes/inicio.jpeg"}) {
            try {
                File f = new File(nombre);
                BufferedImage img = f.isFile() ? ImageIO.read(f) : null;
                if (img != null) {
                    double e = Math.min((double) tam / img.getWidth(), (double) tam / img.getHeight());
                    int w = (int) Math.round(img.getWidth() * e), h = (int) Math.round(img.getHeight() * e);
                    BufferedImage r = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
                    Graphics2D g = r.createGraphics();
                    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                    g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                    g.drawImage(img, 0, 0, w, h, null);
                    g.dispose();
                    return new ImageIcon(r);
                }
            } catch (Exception ignorado) { /* se usa la imagen de respaldo */ }
        }
        return duts.util.Fotos.iniciales("D W", tam);
    }
}
