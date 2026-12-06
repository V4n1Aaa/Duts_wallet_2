package duts.gui;

import duts.excepciones.DutsException;
import duts.modelo.Usuario;
import duts.servicio.Datos;
import duts.servicio.Mantenimiento;
import duts.servicio.ServicioUsuarios;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class LoginFrame extends JFrame {
    private final Datos datos;
    private final JTextField txtCodigo = new JTextField(16);
    private final JPasswordField txtPass = new JPasswordField(16);

    public LoginFrame(Datos datos) {
        super("DUTS Wallet - Iniciar sesión");
        this.datos = datos;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel raiz = new JPanel(new BorderLayout(10, 10));
        raiz.setBorder(new EmptyBorder(0, 0, 15, 0));

        JPanel cab = Ui.cabecera("DUTS Wallet", "Iniciar sesión");

        JPanel form = Ui.formulario();
        form.setBorder(new EmptyBorder(15, 40, 5, 40));
        Ui.fila(form, 0, "Código:", txtCodigo);
        Ui.fila(form, 1, "Contraseña:", txtPass);

        JButton ingresar = Ui.boton("Ingresar", e -> ingresar());
        JButton registrar = Ui.boton("Registrarse", e -> {
            new RegistroFrame(datos).setVisible(true);
            dispose();
        });
        JButton volver = Ui.boton("Volver", e -> {
            new InicioFrame(datos).setVisible(true);
            dispose();
        });
        JButton tema = Ui.boton(Tema.isOscuro() ? "Modo claro" : "Modo oscuro", e -> {
            Tema.alternar();
            ((JButton) e.getSource()).setText(Tema.isOscuro() ? "Modo claro" : "Modo oscuro");
            Tema.aplicar(this);
        });
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        botones.add(ingresar); botones.add(registrar); botones.add(volver); botones.add(tema);

        raiz.add(cab, BorderLayout.NORTH);
        raiz.add(form, BorderLayout.CENTER);
        raiz.add(botones, BorderLayout.SOUTH);
        setContentPane(raiz);
        getRootPane().setDefaultButton(ingresar);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
        Tema.aplicar(this);
    }

    private void ingresar() {
        try {
            Usuario u = new ServicioUsuarios(datos).login(txtCodigo.getText(), new String(txtPass.getPassword()));
            new MenuPrincipalFrame(datos, u).setVisible(true);
            dispose();
        } catch (DutsException ex) {
            txtPass.setText("");
            Ui.error(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Mantenimiento.registrarError("Login: " + ex);
            Ui.error(this, "Ocurrió un error inesperado. Revisa el log de errores.");
        }
    }
}
