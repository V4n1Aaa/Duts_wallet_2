package duts.gui;

import duts.excepciones.DutsException;
import duts.servicio.Datos;
import duts.servicio.Mantenimiento;
import duts.servicio.ServicioUsuarios;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class RegistroFrame extends JFrame {
    private final Datos datos;
    private final JTextField txtCodigo = new JTextField(18);
    private final JTextField txtNombre = new JTextField(18);
    private final JTextField txtCorreo = new JTextField(18);
    private final JComboBox<String> cmbCarrera = new JComboBox<>(new String[]{
        "Ingeniería de Sistemas", "Electrónica", "Mecatrónica", "Administración", "Contaduría", "Otra"});
    private final JComboBox<Integer> cmbSemestre = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10});
    private final JPasswordField txtPass = new JPasswordField(18);
    private final JPasswordField txtConfirma = new JPasswordField(18);

    public RegistroFrame(Datos datos) {
        super("DUTS Wallet - Registro de estudiante");
        this.datos = datos;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent e) { volverAlLogin(); }
        });

        JPanel raiz = new JPanel(new BorderLayout(10, 10));
        raiz.setBorder(new EmptyBorder(0, 0, 15, 0));
        raiz.add(Ui.cabecera("DUTS Wallet", "Crear cuenta de estudiante"), BorderLayout.NORTH);

        JPanel form = Ui.formulario();
        Ui.fila(form, 0, "Código estudiantil:", txtCodigo);
        Ui.fila(form, 1, "Nombre completo:", txtNombre);
        Ui.fila(form, 2, "Correo:", txtCorreo);
        Ui.fila(form, 3, "Carrera:", cmbCarrera);
        Ui.fila(form, 4, "Semestre actual:", cmbSemestre);
        Ui.fila(form, 5, "Contraseña (mín. 6):", txtPass);
        Ui.fila(form, 6, "Confirmar contraseña:", txtConfirma);
        form.setBorder(new EmptyBorder(15, 40, 5, 40));
        raiz.add(form, BorderLayout.CENTER);

        JButton crear = Ui.boton("Registrarme", e -> registrar());
        JButton volver = Ui.boton("Cancelar", e -> dispose());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        botones.add(crear); botones.add(volver);
        raiz.add(botones, BorderLayout.SOUTH);

        setContentPane(raiz);
        pack();
        setLocationRelativeTo(null);
        Tema.aplicar(this);
    }

    private void registrar() {
        try {
            new ServicioUsuarios(datos).registrarEstudiante(txtCodigo.getText(), txtNombre.getText(),
                    txtCorreo.getText(), String.valueOf(cmbCarrera.getSelectedItem()), (Integer) cmbSemestre.getSelectedItem(),
                    new String(txtPass.getPassword()), new String(txtConfirma.getPassword()));
            Ui.info(this, "Cuenta creada correctamente. Ya puedes iniciar sesión.");
            dispose();
        } catch (DutsException ex) {
            Ui.error(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Mantenimiento.registrarError("Registro: " + ex);
            Ui.error(this, "Ocurrió un error inesperado. Revisa el log de errores.");
        }
    }

    private void volverAlLogin() {
        new LoginFrame(datos).setVisible(true);
    }
}
