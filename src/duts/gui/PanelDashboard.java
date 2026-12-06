package duts.gui;

import duts.modelo.Estudiante;
import duts.modelo.Movimiento;
import duts.modelo.Periodo;
import duts.modelo.TipoMovimiento;
import duts.servicio.Datos;
import duts.servicio.ServicioFinanzas;
import duts.servicio.ServicioUsuarios;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Dashboard del estudiante: indicadores, progreso hacia la meta, gráficos y últimos movimientos. */
public class PanelDashboard extends JPanel implements Refrescable {
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int DIAS_GRAFICO = 30;

    private final Estudiante est;
    private final ServicioFinanzas finanzas;
    private final ServicioUsuarios usuarios;
    private final JLabel vSaldo = new JLabel(), vProgreso = new JLabel(), vSemestre = new JLabel(), vRanking = new JLabel();
    private final JProgressBar barra = new JProgressBar(0, 100);
    private final JLabel lblFaltante = new JLabel();
    private final Graficos.Linea linea = new Graficos.Linea();
    private final Graficos.Barras barras = new Graficos.Barras();
    private final DefaultTableModel modelo = Ui.modelo("Fecha", "Tipo", "Monto", "Saldo", "Descripción");

    public PanelDashboard(Datos datos, Estudiante est) {
        this.est = est;
        this.finanzas = new ServicioFinanzas(datos);
        this.usuarios = new ServicioUsuarios(datos);
        setLayout(new BorderLayout(0, 10));
        setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel kpis = new JPanel(new GridLayout(1, 4, 10, 0));
        kpis.add(Ui.tarjeta("Saldo actual (DUTS)", vSaldo));
        kpis.add(Ui.tarjeta("Progreso a la meta", vProgreso));
        kpis.add(Ui.tarjeta("Semestre actual", vSemestre));
        kpis.add(Ui.tarjeta("Puesto en el ranking", vRanking));

        barra.setStringPainted(true);
        barra.setPreferredSize(new Dimension(100, 26));
        JPanel progreso = new JPanel(new BorderLayout(0, 4));
        progreso.add(barra, BorderLayout.CENTER);
        progreso.add(lblFaltante, BorderLayout.SOUTH);

        JPanel norte = new JPanel(new BorderLayout(0, 8));
        norte.add(kpis, BorderLayout.NORTH);
        norte.add(progreso, BorderLayout.CENTER);
        add(norte, BorderLayout.NORTH);

        JPanel graficos = new JPanel(new GridLayout(1, 2, 10, 0));
        graficos.add(linea);
        graficos.add(barras);
        add(graficos, BorderLayout.CENTER);

        JPanel sur = new JPanel(new BorderLayout(0, 4));
        sur.add(Ui.subtitulo("Últimos movimientos"), BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(Ui.tabla(modelo));
        sp.setPreferredSize(new Dimension(100, 130));
        sur.add(sp, BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);
        refrescar();
    }

    @Override
    public void refrescar() {
        vSaldo.setText(Ui.fmt(est.getSaldo()));
        vProgreso.setText(est.getProgreso() + "%");
        vSemestre.setText(est.getSemestre() + " de " + Estudiante.MAX_SEMESTRES);
        vRanking.setText(usuarios.posicionEnRanking(est) + "° de " + usuarios.estudiantes().size());
        barra.setValue(est.getProgreso());
        barra.setString(Ui.fmt(est.getSaldo()) + " / " + Ui.fmt(Estudiante.META_DUTS) + " DUTS");
        lblFaltante.setText(est.getFaltante() == 0
                ? "¡Meta de graduación alcanzada!"
                : "Te faltan " + Ui.fmt(est.getFaltante()) + " DUTS para la meta de graduación.");

        LocalDate hoy = LocalDate.now();
        DateTimeFormatter dm = DateTimeFormatter.ofPattern("dd/MM");
        linea.setDatos("Saldo de los últimos " + DIAS_GRAFICO + " días (DUTS)",
                finanzas.saldoDiario(est.getCodigo(), DIAS_GRAFICO),
                hoy.minusDays(DIAS_GRAFICO - 1).format(dm), hoy.format(dm));

        Periodo[] ps = Periodo.values();
        String[] et = new String[ps.length];
        long[] val = new long[ps.length];
        for (int i = 0; i < ps.length; i++) {
            et[i] = ps[i].toString();
            val[i] = Math.round(finanzas.promedio(est.getCodigo(), ps[i]));
        }
        barras.setDatos("Promedio de saldo por periodo (DUTS)", et, val);

        modelo.setRowCount(0);
        List<Movimiento> todos = finanzas.listarMovimientos(est.getCodigo());
        for (Movimiento m : todos.subList(0, Math.min(5, todos.size()))) {
            String signo = m.getTipo() == TipoMovimiento.TRANSFERENCIA_ENVIADA ? "-" : "+";
            modelo.addRow(new Object[]{m.getFecha().format(FECHA), m.getTipo(),
                    signo + Ui.fmt(m.getMonto()), Ui.fmt(m.getSaldoResultante()), m.getDescripcion()});
        }
    }
}
