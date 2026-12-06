package duts;

import duts.gui.InicioFrame;
import duts.servicio.Datos;
import duts.servicio.Mantenimiento;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Punto de entrada de DUTS Wallet. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignorada) { }
            Datos datos = new Datos();
            try {
                datos.cargarTodo();
                datos.sembrarSiVacio();
            } catch (Exception e) {
                Mantenimiento.registrarError("Error al iniciar: " + e);
                JOptionPane.showMessageDialog(null, "No se pudieron cargar los datos:\n" + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            new InicioFrame(datos).setVisible(true);
        });
    }
}
