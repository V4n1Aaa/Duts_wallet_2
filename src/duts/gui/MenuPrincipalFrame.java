package duts.gui;

import duts.modelo.Estudiante;
import duts.modelo.Usuario;
import duts.servicio.Datos;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Ventana principal: las pestañas dependen del rol (estudiante o administrador). */
public class MenuPrincipalFrame extends JFrame {
    private final Datos datos;
    private final Usuario usuario;
    private final JLabel lblBienvenida = new JLabel();
    private final JLabel lblSaldo = new JLabel();
    private final JTabbedPane tabs = new JTabbedPane();

    public MenuPrincipalFrame(Datos datos, Usuario usuario) {
        super("DUTS Wallet - UTS");
        this.datos = datos;
        this.usuario = usuario;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1040, 720);
        setLocationRelativeTo(null);

        JPanel cab = new JPanel(new BorderLayout(10, 0));
        cab.setBorder(new EmptyBorder(10, 15, 10, 15));
        cab.putClientProperty("banda", Boolean.TRUE);
        lblBienvenida.setFont(lblBienvenida.getFont().deriveFont(Font.BOLD, 15f));
        lblBienvenida.putClientProperty("banda", Boolean.TRUE);
        lblSaldo.putClientProperty("banda", Boolean.TRUE);
        lblSaldo.setFont(lblSaldo.getFont().deriveFont(Font.BOLD, 15f));
        JPanel izq = new JPanel(new GridLayout(2, 1));
        izq.putClientProperty("banda", Boolean.TRUE);
        izq.add(lblBienvenida);
        izq.add(lblSaldo);
        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        der.putClientProperty("banda", Boolean.TRUE);
        JButton btnTema = Ui.boton(Tema.isOscuro() ? "Modo claro" : "Modo oscuro", e -> {
            Tema.alternar();
            ((JButton) e.getSource()).setText(Tema.isOscuro() ? "Modo claro" : "Modo oscuro");
            Tema.aplicar(this);
        });
        btnTema.putClientProperty("claro", Boolean.TRUE);
        der.add(btnTema);
        JButton btnSalir = Ui.boton("Cerrar sesión", e -> {
            new InicioFrame(datos).setVisible(true);
            dispose();
        });
        btnSalir.putClientProperty("claro", Boolean.TRUE);
        der.add(btnSalir);
        cab.add(izq, BorderLayout.WEST);
        cab.add(der, BorderLayout.EAST);

        Runnable alCambiar = this::actualizarEncabezado;
        if (usuario instanceof Estudiante est) {
            tabs.addTab("Dashboard", new PanelDashboard(datos, est));
            tabs.addTab("Transferir", new PanelTransferencia(datos, est, alCambiar));
            tabs.addTab("Movimientos", new PanelMovimientos(datos, est));
            tabs.addTab("Novedades", new PanelNovedades(datos, false));
            tabs.addTab("Ranking", new PanelRanking(datos));
            tabs.addTab("Calculadora de notas", new PanelCalculadora());
            tabs.addTab("Horario", new PanelHorario(est.getCodigo()));
            tabs.addTab("Perfil", new PanelPerfil(datos, est, alCambiar));
        } else {
            tabs.addTab("Dashboard", new PanelDashboardAdmin(datos));
            tabs.addTab("Novedades (CRUD)", new PanelNovedades(datos, true));
            tabs.addTab("DUTS (CRUD)", new PanelDuts(datos));
            tabs.addTab("Asistencia", new PanelAsistencia(datos));
            tabs.addTab("Ranking", new PanelRanking(datos));
            tabs.addTab("Mantenimiento", new PanelMantenimiento(datos));
            tabs.addTab("Perfil", new PanelPerfil(datos, usuario, alCambiar));
        }
        tabs.addChangeListener(e -> {
            Component c = tabs.getSelectedComponent();
            if (c instanceof Refrescable r) r.refrescar();
            actualizarEncabezado();
        });

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(cab, BorderLayout.NORTH);
        raiz.add(tabs, BorderLayout.CENTER);
        setContentPane(raiz);
        actualizarEncabezado();
        Tema.aplicar(this);
    }

    private void actualizarEncabezado() {
        lblBienvenida.setText("Bienvenido, " + usuario.getNombre() + "  -  " + usuario.getDescripcionPerfil());
        lblSaldo.setText(usuario instanceof Estudiante e ? "Saldo: " + Ui.fmt(e.getSaldo()) + " DUTS" : "Código: " + usuario.getCodigo());
    }
}
