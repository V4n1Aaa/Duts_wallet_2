package duts.gui;

import duts.excepciones.DutsException;
import duts.modelo.Usuario;
import duts.servicio.Datos;
import duts.servicio.Mantenimiento;
import duts.servicio.ServicioUsuarios;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Administrador: usuarios bloqueados, log de errores, integridad y corrección automática. */
public class PanelMantenimiento extends JPanel implements Refrescable {
    private final Datos datos;
    private final Mantenimiento mantenimiento;
    private final ServicioUsuarios usuarios;
    private final DefaultTableModel modelo = Ui.modelo("Código", "Nombre", "Rol", "Intentos fallidos", "Estado");
    private final JTable tabla = Ui.tabla(modelo);
    private final JTextArea salida = new JTextArea(10, 40);

    public PanelMantenimiento(Datos datos) {
        this.datos = datos;
        this.mantenimiento = new Mantenimiento(datos);
        this.usuarios = new ServicioUsuarios(datos);
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel arriba = new JPanel(new BorderLayout(5, 5));
        arriba.add(Ui.subtitulo("Usuarios del sistema"), BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(tabla);
        sp.setPreferredSize(new Dimension(100, 160));
        arriba.add(sp, BorderLayout.CENTER);
        JPanel bu = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bu.add(Ui.boton("Desbloquear seleccionado", e -> desbloquear()));
        arriba.add(bu, BorderLayout.SOUTH);
        add(arriba, BorderLayout.NORTH);

        salida.setEditable(false);
        salida.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JPanel centro = new JPanel(new BorderLayout(5, 5));
        centro.add(Ui.subtitulo("Mantenimiento"), BorderLayout.NORTH);
        centro.add(new JScrollPane(salida), BorderLayout.CENTER);
        JPanel bm = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bm.add(Ui.boton("Verificar integridad", e -> verificar()));
        bm.add(Ui.boton("Corregir automáticamente", e -> corregir()));
        bm.add(Ui.boton("Ver log de errores", e -> salida.setText(Mantenimiento.leerLog())));
        centro.add(bm, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);
        refrescar();
    }

    @Override
    public void refrescar() {
        modelo.setRowCount(0);
        for (Usuario u : datos.getUsuarios())
            modelo.addRow(new Object[]{u.getCodigo(), u.getNombre(), u.getRol(), u.getIntentosFallidos(),
                u.isBloqueado() ? "BLOQUEADO" : "Activo"});
    }

    private void desbloquear() {
        int f = tabla.getSelectedRow();
        if (f < 0) { Ui.error(this, "Selecciona un usuario de la tabla."); return; }
        try {
            Usuario u = datos.buscarUsuario(String.valueOf(modelo.getValueAt(f, 0)));
            usuarios.desbloquear(u);
            refrescar();
            Ui.info(this, "Usuario " + u.getCodigo() + " desbloqueado.");
        } catch (DutsException ex) {
            Ui.error(this, ex.getMessage());
        }
    }

    private void verificar() {
        List<String> p = mantenimiento.verificarIntegridad();
        salida.setText(p.isEmpty() ? "Verificación completada: no se encontraron problemas."
                : "Se encontraron " + p.size() + " problema(s):\n- " + String.join("\n- ", p));
    }

    private void corregir() {
        try {
            List<String> a = mantenimiento.corregirAutomaticamente();
            salida.setText(a.isEmpty() ? "No había nada que corregir."
                    : "Acciones realizadas:\n- " + String.join("\n- ", a));
            refrescar();
        } catch (DutsException ex) {
            Ui.error(this, ex.getMessage());
        }
    }
}
