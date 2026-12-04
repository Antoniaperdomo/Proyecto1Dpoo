package Interfaz;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import Administradores.SolicitudCambioTurno;
import Administradores.Turno;
import Persistencia.DatosClub;
import Usuario.*;

// Admin: ver turnos, asignar turno y evaluar solicitudes de cambio.
public class PanelAdminTurnos extends JPanel {
	private final DatosClub datos;
	private final Administrador admin;
	private final DefaultTableModel tablaTurnos = new DefaultTableModel(
			new String[] { "Empleado", "Cargo", "Día", "Inicio", "Fin" }, 0);
	private final DefaultListModel<String> modeloSolicitudes = new DefaultListModel<>();
	private final ArrayList<SolicitudCambioTurno> pendientes = new ArrayList<>();
	private final JList<String> listaSolicitudes = new JList<>(modeloSolicitudes);
	private final JComboBox<Empleado> comboEmpleado = new JComboBox<>();
	private final JComboBox<String> comboDia = new JComboBox<>(Util.DIAS);
	private final JSpinner inicio = new JSpinner(new SpinnerNumberModel(8, 0, 23, 1));
	private final JSpinner fin = new JSpinner(new SpinnerNumberModel(16, 1, 24, 1));

	public PanelAdminTurnos(DatosClub datos, Administrador admin) {
		this.datos = datos;
		this.admin = admin;
		setLayout(new BorderLayout(8, 8));
		setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

		add(new JScrollPane(new JTable(tablaTurnos)), BorderLayout.CENTER);

		JPanel abajo = new JPanel(new GridLayout(1, 2, 8, 8));
		// Solicitudes
		JPanel sol = new JPanel(new BorderLayout(4, 4));
		sol.setBorder(BorderFactory.createTitledBorder("Solicitudes de cambio pendientes"));
		sol.add(new JScrollPane(listaSolicitudes), BorderLayout.CENTER);
		JButton evaluar = new JButton("Evaluar solicitud seleccionada");
		evaluar.addActionListener(e -> evaluar());
		sol.add(evaluar, BorderLayout.SOUTH);
		// Asignar
		JPanel asig = new JPanel(new GridLayout(0, 2, 4, 4));
		asig.setBorder(BorderFactory.createTitledBorder("Asignar turno"));
		for (Usuario u : datos.getUsuarios()) {
			if (u instanceof Empleado)
				comboEmpleado.addItem((Empleado) u);
		}
		comboEmpleado.setRenderer(new DefaultListCellRenderer() {
			@Override
			public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
				super.getListCellRendererComponent(l, v, i, s, f);
				if (v instanceof Empleado)
					setText(((Empleado) v).getNombre() + " (" + Util.cargo((Empleado) v) + ")");
				return this;
			}
		});
		asig.add(new JLabel("Empleado:"));
		asig.add(comboEmpleado);
		asig.add(new JLabel("Día:"));
		asig.add(comboDia);
		asig.add(new JLabel("Hora inicio:"));
		asig.add(inicio);
		asig.add(new JLabel("Hora fin:"));
		asig.add(fin);
		JButton asignar = new JButton("Asignar");
		asignar.addActionListener(e -> asignar());
		asig.add(new JLabel());
		asig.add(asignar);
		abajo.add(sol);
		abajo.add(asig);
		abajo.setPreferredSize(new Dimension(100, 220));
		add(abajo, BorderLayout.SOUTH);
		refrescar();
	}

	private void refrescar() {
		tablaTurnos.setRowCount(0);
		for (Turno t : datos.getTurnos()) {
			tablaTurnos.addRow(new Object[] { t.getEmpleado().getNombre(), Util.cargo(t.getEmpleado()),
					t.getDiaSemana(), t.getHoraInicio() + ":00", t.getHoraFin() + ":00" });
		}
		modeloSolicitudes.clear();
		pendientes.clear();
		pendientes.addAll(admin.getSolicitudesPendientes(datos.getSolicitudes()));
		for (SolicitudCambioTurno s : pendientes) {
			modeloSolicitudes.addElement(s.getEmpleado().getNombre() + ": " + Util.horario(s.getTurnoActual())
					+ "  ->  " + Util.horario(s.getTurnoPropuesto()));
		}
	}

	private void evaluar() {
		int i = listaSolicitudes.getSelectedIndex();
		if (i < 0) {
			Util.error(this, "Seleccione una solicitud.");
			return;
		}
		SolicitudCambioTurno s = pendientes.get(i);
		admin.evaluarSolicitud(s, datos.getTurnos());
		if (s.getEstado().equals(SolicitudCambioTurno.APROBADA)) {
			Util.info(this, "Solicitud APROBADA. El turno del empleado fue actualizado.");
		} else {
			Util.info(this, "Solicitud RECHAZADA: se cruza con otro turno del empleado o dejaría el horario actual "
					+ "sin el personal mínimo (2 entrenadores y 1 fisioterapeuta).");
		}
		refrescar();
	}

	private void asignar() {
		try {
			Empleado e = (Empleado) comboEmpleado.getSelectedItem();
			Turno t = admin.asignarTurno(e, (String) comboDia.getSelectedItem(), (Integer) inicio.getValue(),
					(Integer) fin.getValue(), datos.getTurnos());
			Util.info(this, "Turno asignado a " + e.getNombre() + ": " + Util.horario(t));
			refrescar();
		} catch (RuntimeException ex) {
			Util.error(this, ex.getMessage());
		}
	}
}