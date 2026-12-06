package duts.gui;

import duts.modelo.Estudiante;
import duts.modelo.Usuario;
import duts.servicio.Datos;
import duts.servicio.ServicioUsuarios;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Dashboard del administrador: totales de la plataforma y gráficos de estudiantes. */
public class PanelDashboardAdmin extends JPanel implements Refrescable {
    private final Datos datos;
    private final ServicioUsuarios usuarios;
    private final JLabel vEstudiantes = new JLabel(), vCirculacion = new JLabel(), vPromedio = new JLabel(),
            vNovedades = new JLabel(), vAsistencias = new JLabel(), vBloqueados = new JLabel();
    private final Graficos.Barras top = new Graficos.Barras();
    private final Graficos.Barras porSemestre = new Graficos.Barras();

    public PanelDashboardAdmin(Datos datos) {
        this.datos = datos;
        this.usuarios = new ServicioUsuarios(datos);
        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel kpis = new JPanel(new GridLayout(2, 3, 10, 10));
        kpis.add(Ui.tarjeta("Estudiantes registrados", vEstudiantes));
        kpis.add(Ui.tarjeta("DUTS en circulación", vCirculacion));
        kpis.add(Ui.tarjeta("Promedio por estudiante", vPromedio));
        kpis.add(Ui.tarjeta("Novedades publicadas", vNovedades));
        kpis.add(Ui.tarjeta("Asistencias registradas", vAsistencias));
        kpis.add(Ui.tarjeta("Cuentas bloqueadas", vBloqueados));
        add(kpis, BorderLayout.NORTH);

        JPanel graficos = new JPanel(new GridLayout(1, 2, 10, 0));
        graficos.add(top);
        graficos.add(porSemestre);
        add(graficos, BorderLayout.CENTER);
        refrescar();
    }

    @Override
    public void refrescar() {
        List<Estudiante> est = usuarios.estudiantes();
        long total = 0;
        for (Estudiante e : est) total += e.getSaldo();
        int bloqueados = 0;
        for (Usuario u : datos.getUsuarios()) if (u.isBloqueado()) bloqueados++;
        vEstudiantes.setText(String.valueOf(est.size()));
        vCirculacion.setText(Ui.fmt(total));
        vPromedio.setText(est.isEmpty() ? "0" : Ui.fmt(total / est.size()));
        vNovedades.setText(String.valueOf(datos.getNovedades().size()));
        vAsistencias.setText(String.valueOf(datos.getAsistencias().size()));
        vBloqueados.setText(String.valueOf(bloqueados));

        List<Estudiante> mejores = usuarios.ranking(8);
        String[] et = new String[mejores.size()];
        long[] val = new long[mejores.size()];
        for (int i = 0; i < mejores.size(); i++) {
            et[i] = mejores.get(i).getNombre().split(" ")[0];
            val[i] = mejores.get(i).getSaldo();
        }
        top.setDatos("Top 8 estudiantes por saldo (DUTS)", et, val);

        String[] sem = new String[Estudiante.MAX_SEMESTRES];
        long[] cant = new long[Estudiante.MAX_SEMESTRES];
        for (int i = 0; i < sem.length; i++) sem[i] = "S" + (i + 1);
        for (Estudiante e : est) if (e.getSemestre() >= 1 && e.getSemestre() <= sem.length) cant[e.getSemestre() - 1]++;
        porSemestre.setDatos("Estudiantes por semestre", sem, cant);
    }
}
