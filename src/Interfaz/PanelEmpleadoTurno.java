package Interfaz;

import java.awt.*;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import Administradores.*;
import Persistencia.DatosClub;
import Usuario.Empleado;

// Empleado: perfil, mis turnos, solicitar cambio de turno, sugerir producto.
public class PanelEmpleadoTurno extends JPanel {
	private final DatosClub datos;
	private final Empleado emp;
	private final DefaultTableModel tTurnos = new DefaultTableModel(new String[] { "Día", "Inicio", "Fin" }, 0);
	private final DefaultTableModel tSolic = new DefaultTableModel(
			new String[] { "Turno actual", "Propuesto", "Estado" }, 0);
	private final DefaultTableModel tSug = new DefaultTableModel(new String[] { "Producto", "Categoría", "Estado" }, 0);
	private final ArrayList<Turno> mios = new ArrayList<>();
	private final JTable jTurnos = new JTable(tTurnos);
	private final JComboBox<String> dia = new JComboBox<>(Util.DIAS);
	private final JSpinner inicio = new JSpinner(new SpinnerNumberModel(8, 0, 23, 1));
	private final JSpinner fin = new JSpinner(new SpinnerNumberModel(16, 1, 24, 1));
	private final JTextField nombreProd = new JTextField(12), categoria = new JTextField(10);

	public PanelEmpleadoTurno(DatosClub datos, Empleado emp) {
		this.datos = datos;
		this.emp = emp;
		setLayout(new BorderLayout(8, 8));
		setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		JLabel perfil = new JLabel(emp.getNombre() + " - " + Util.cargo(emp) + " - login " + emp.getLogin() + " - "
				+ emp.getEdad() + " años - contratado " + Util.formato(emp.getFechaContratacion()) + " - descuento "
				+ Math.round(emp.getDescuentoPropio() * 100) + "%");
		add(perfil, BorderLayout.NORTH);

		JPanel centro = new JPanel(new GridLayout(1, 3, 8, 8));
		JPanel a = new JPanel(new BorderLayout(4, 4));
		a.setBorder(BorderFactory.createTitledBorder("Mis turnos"));
		a.add(new JScrollPane(jTurnos), BorderLayout.CENTER);
		JPanel cambio = new JPanel(new FlowLayout());
		cambio.add(dia);
		cambio.add(inicio);
		cambio.add(fin);
		JButton solicitar = new JButton("Solicitar cambio del turno seleccionado");
		solicitar.addActionListener(e -> solicitar());
		JPanel sur = new JPanel(new GridLayout(2, 1));
		sur.add(cambio);
		sur.add(solicitar);
		a.add(sur, BorderLayout.SOUTH);
		JPanel b = new JPanel(new BorderLayout());
		b.setBorder(BorderFactory.createTitledBorder("Mis solicitudes de cambio"));
		b.add(new JScrollPane(new JTable(tSolic)));
		JPanel c = new JPanel(new BorderLayout(4, 4));
		c.setBorder(BorderFactory.createTitledBorder("Mis sugerencias de producto"));
		c.add(new JScrollPane(new JTable(tSug)), BorderLayout.CENTER);
		JPanel f = new JPanel(new GridLayout(3, 1, 2, 2));
		f.add(nombreProd);
		f.add(categoria);
		JButton sug = new JButton("Sugerir");
		sug.addActionListener(e -> sugerir());
		f.add(sug);
		c.add(f, BorderLayout.SOUTH);
		centro.add(a);
		centro.add(b);
		centro.add(c);
		add(centro, BorderLayout.CENTER);
		add(new JLabel("Producto / categoría (ej. Ropa, Equipo, Bebida, Snack)"), BorderLayout.SOUTH);
		refrescar();
	}

	private boolean pendiente(Turno t) {
		for (SolicitudCambioTurno s : datos.getSolicitudes())
			if (s.getTurnoActual() == t && s.getEstado().equals(SolicitudCambioTurno.PENDIENTE))
				return true;
		return false;
	}

	private void refrescar() {
		mios.clear();
		tTurnos.setRowCount(0);
		tSolic.setRowCount(0);
		tSug.setRowCount(0);
		for (Turno t : datos.getTurnos())
			if (t.getEmpleado().getId() == emp.getId())
				mios.add(t);
		final java.util.List<String> dias = Arrays.asList(Util.DIAS);
		mios.sort((x, y) -> dias.indexOf(x.getDiaSemana()) - dias.indexOf(y.getDiaSemana()));
		for (Turno t : mios)
			tTurnos.addRow(new Object[] { t.getDiaSemana(), t.getHoraInicio() + ":00", t.getHoraFin() + ":00" });
		for (SolicitudCambioTurno s : datos.getSolicitudes())
			if (s.getEmpleado().getId() == emp.getId())
				tSolic.addRow(new Object[] { Util.horario(s.getTurnoActual()), Util.horario(s.getTurnoPropuesto()),
						s.getEstado() });
		for (SugerenciaProducto s : datos.getSugerencias())
			if (s.getEmpleado().getId() == emp.getId())
				tSug.addRow(new Object[] { s.getNombre(), s.getCategoria(), s.getEstado() });
	}

	private void solicitar() {
		int i = jTurnos.getSelectedRow();
		if (i < 0) {
			Util.error(this, "Seleccione uno de sus turnos.");
			return;
		}
		Turno actual = mios.get(i);
		if (pendiente(actual)) {
			Util.error(this, "Ya hay una solicitud pendiente para ese turno.");
			return;
		}
		try {
			Turno propuesto = new Turno(emp, (String) dia.getSelectedItem(), (Integer) inicio.getValue(),
					(Integer) fin.getValue());
			emp.solicitarCambioTurno(actual, propuesto, datos.getSolicitudes());
			Util.info(this, "Solicitud enviada. Un administrador la revisará.");
			refrescar();
		} catch (RuntimeException ex) {
			Util.error(this, ex.getMessage());
		}
	}

	private void sugerir() {
		String n = nombreProd.getText().trim(), c = categoria.getText().trim();
		if (n.isEmpty() || c.isEmpty()) {
			Util.error(this, "Escriba el nombre y la categoría.");
			return;
		}
		emp.sugerirProducto(n, c, datos.getSugerencias());
		nombreProd.setText("");
		categoria.setText("");
		Util.info(this, "Sugerencia enviada. Un administrador la evaluará.");
		refrescar();
	}
}
