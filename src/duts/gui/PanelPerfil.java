package duts.gui;

import duts.excepciones.DutsException;
import duts.modelo.Administrador;
import duts.modelo.Estudiante;
import duts.modelo.Usuario;
import duts.servicio.Datos;
import duts.servicio.ServicioUsuarios;
import duts.util.Fotos;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Foto de perfil, edición de datos y cambio de contraseña. */
public class PanelPerfil extends JPanel implements Refrescable {
    private final Usuario usuario;
    private final ServicioUsuarios servicio;
    private final Runnable alCambiar;
    private final JTextField txtNombre = new JTextField(22);
    private final JTextField txtCorreo = new JTextField(22);
    private final JTextField txtExtra = new JTextField(22);
    private final JComboBox<Integer> cmbSemestre = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10});
    private final JPasswordField txtActual = new JPasswordField(22);
    private final JPasswordField txtNueva = new JPasswordField(22);
    private final JPasswordField txtConfirma = new JPasswordField(22);
    private static final int TAM_FOTO = 150;
    private final JLabel lblFoto = new JLabel();

    public PanelPerfil(Datos datos, Usuario usuario, Runnable alCambiar) {
        this.usuario = usuario;
        this.servicio = new ServicioUsuarios(datos);
        this.alCambiar = alCambiar;
        setLayout(new GridBagLayout());
        setBorder(new EmptyBorder(20, 30, 20, 30));

        JPanel p0 = new JPanel(new BorderLayout());
        p0.add(Ui.subtitulo("Foto de perfil"), BorderLayout.NORTH);
        lblFoto.setHorizontalAlignment(SwingConstants.CENTER);
        lblFoto.setBorder(new EmptyBorder(0, 0, 8, 0));
        JPanel zonaFoto = new JPanel(new GridBagLayout());   // foto y botones juntos, centrados
        GridBagConstraints z = new GridBagConstraints();
        z.gridx = 0; z.fill = GridBagConstraints.HORIZONTAL; z.insets = new Insets(0, 10, 8, 10);
        zonaFoto.add(lblFoto, z);
        zonaFoto.add(Ui.boton("Cargar imagen", e -> elegirFoto()), z);
        zonaFoto.add(Ui.boton("Quitar imagen", e -> quitarFoto()), z);
        p0.add(zonaFoto, BorderLayout.CENTER);

        JPanel p1 = new JPanel(new BorderLayout());
        p1.add(Ui.subtitulo("Editar perfil"), BorderLayout.NORTH);
        JPanel f1 = Ui.formulario();
        JTextField codigo = new JTextField(usuario.getCodigo());
        codigo.setEditable(false);
        Ui.fila(f1, 0, "Código:", codigo);
        Ui.fila(f1, 1, "Nombre:", txtNombre);
        Ui.fila(f1, 2, "Correo:", txtCorreo);
        Ui.fila(f1, 3, usuario instanceof Estudiante ? "Carrera:" : "Dependencia:", txtExtra);
        if (usuario instanceof Estudiante) Ui.fila(f1, 4, "Semestre actual:", cmbSemestre);
        p1.add(f1, BorderLayout.CENTER);
        JPanel b1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        b1.add(Ui.boton("Guardar cambios", e -> guardarPerfil()));
        p1.add(b1, BorderLayout.SOUTH);

        JPanel p2 = new JPanel(new BorderLayout());
        p2.add(Ui.subtitulo("Cambiar contraseña"), BorderLayout.NORTH);
        JPanel f2 = Ui.formulario();
        Ui.fila(f2, 0, "Contraseña actual:", txtActual);
        Ui.fila(f2, 1, "Nueva contraseña:", txtNueva);
        Ui.fila(f2, 2, "Confirmar nueva:", txtConfirma);
        p2.add(f2, BorderLayout.CENTER);
        JPanel b2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        b2.add(Ui.boton("Cambiar contraseña", e -> cambiarPassword()));
        p2.add(b2, BorderLayout.SOUTH);

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH; gc.weighty = 1;
        gc.insets = new Insets(0, 0, 0, 20);
        gc.gridx = 0; gc.weightx = 0.22; add(p0, gc);
        gc.gridx = 1; gc.weightx = 0.39; add(p1, gc);
        gc.gridx = 2; gc.weightx = 0.39; gc.insets = new Insets(0, 0, 0, 0); add(p2, gc);
        refrescar();
    }

    @Override
    public void refrescar() {
        txtNombre.setText(usuario.getNombre());
        txtCorreo.setText(usuario.getCorreo());
        txtExtra.setText(usuario instanceof Estudiante e ? e.getCarrera() : ((Administrador) usuario).getDependencia());
        if (usuario instanceof Estudiante e) cmbSemestre.setSelectedItem(e.getSemestre());
        mostrarFoto();
    }

    private void mostrarFoto() {
        BufferedImage img = Fotos.cargar(usuario.getCodigo());
        lblFoto.setIcon(img != null ? Fotos.circular(img, TAM_FOTO) : Fotos.iniciales(usuario.getNombre(), TAM_FOTO));
    }

    private void elegirFoto() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Elige tu foto de perfil");
        fc.setFileFilter(new FileNameExtensionFilter("Imágenes (PNG, JPG, GIF)", "png", "jpg", "jpeg", "gif"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File archivo = fc.getSelectedFile();
        try {
            Fotos.guardar(usuario.getCodigo(), archivo);
            mostrarFoto();
            Ui.info(this, "Foto de perfil actualizada.");
        } catch (DutsException ex) {
            Ui.error(this, ex.getMessage());
        }
    }

    private void quitarFoto() {
        if (Fotos.cargar(usuario.getCodigo()) == null) { Ui.error(this, "Todavía no has cargado una foto."); return; }
        if (!Ui.confirmar(this, "¿Quitar tu foto de perfil?")) return;
        Fotos.eliminar(usuario.getCodigo());
        mostrarFoto();
    }

    private void guardarPerfil() {
        try {
            servicio.editarPerfil(usuario, txtNombre.getText(), txtCorreo.getText(), txtExtra.getText(),
                    (Integer) cmbSemestre.getSelectedItem());
            Ui.info(this, "Perfil actualizado.");
            alCambiar.run();
        } catch (DutsException ex) {
            Ui.error(this, ex.getMessage());
            refrescar();
        }
    }

    private void cambiarPassword() {
        try {
            servicio.cambiarPassword(usuario, new String(txtActual.getPassword()),
                    new String(txtNueva.getPassword()), new String(txtConfirma.getPassword()));
            Ui.info(this, "Contraseña actualizada correctamente.");
            txtActual.setText(""); txtNueva.setText(""); txtConfirma.setText("");
        } catch (DutsException ex) {
            Ui.error(this, ex.getMessage());
        }
    }
}
