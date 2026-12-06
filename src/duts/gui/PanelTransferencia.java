package duts.gui;

import duts.excepciones.DutsException;
import duts.modelo.Estudiante;
import duts.servicio.Datos;
import duts.servicio.Mantenimiento;
import duts.servicio.ServicioFinanzas;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Transferencias peer-to-peer entre estudiantes. */
public class PanelTransferencia extends JPanel implements Refrescable {
    private final Estudiante est;
    private final ServicioFinanzas finanzas;
    private final Runnable alCambiar;
    private final JLabel lblSaldo = new JLabel();
    private final JTextField txtDestino = new JTextField(15);
    private final JTextField txtMonto = new JTextField(15);
    private final JTextField txtNota = new JTextField(15);

    public PanelTransferencia(Datos datos, Estudiante est, Runnable alCambiar) {
        this.est = est;
        this.finanzas = new ServicioFinanzas(datos);
        this.alCambiar = alCambiar;
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(20, 40, 20, 40));

        JPanel arriba = new JPanel(new GridLayout(2, 1));
        arriba.add(Ui.subtitulo("Transferir DUTS a otro estudiante"));
        arriba.add(lblSaldo);
        add(arriba, BorderLayout.NORTH);

        JPanel form = Ui.formulario();
        Ui.fila(form, 0, "Código del destinatario:", txtDestino);
        Ui.fila(form, 1, "Monto (DUTS):", txtMonto);
        Ui.fila(form, 2, "Nota (opcional):", txtNota);
        JPanel centro = new JPanel(new FlowLayout(FlowLayout.LEFT));
        centro.add(form);
        add(centro, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(Ui.boton("Transferir", e -> transferir()));
        botones.add(Ui.boton("Limpiar", e -> limpiar()));
        add(botones, BorderLayout.SOUTH);
        refrescar();
    }

    private void transferir() {
        try {
            if (!Ui.confirmar(this, "¿Confirmas enviar " + txtMonto.getText().trim() + " DUTS al código "
                    + txtDestino.getText().trim() + "?")) return;
            finanzas.transferir(est, txtDestino.getText(), txtMonto.getText(), txtNota.getText());
            Ui.info(this, "Transferencia realizada correctamente.");
            limpiar();
            alCambiar.run();
        } catch (DutsException ex) {
            Ui.error(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Mantenimiento.registrarError("Transferencia: " + ex);
            Ui.error(this, "Ocurrió un error inesperado. Revisa el log de errores.");
        }
        refrescar();
    }

    private void limpiar() { txtDestino.setText(""); txtMonto.setText(""); txtNota.setText(""); }

    @Override public void refrescar() { lblSaldo.setText("Saldo disponible: " + Ui.fmt(est.getSaldo()) + " DUTS"); }
}
