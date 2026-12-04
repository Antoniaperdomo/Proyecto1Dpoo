package Interfaz;

import java.awt.*;
import java.util.Calendar;
import java.util.Date;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import Deportes.ReservaInstalacion;
import Persistencia.DatosClub;
import Usuario.Socio;

/** Socio: reservar una instalacion y ver mis reservas. */
public class PanelSocioReservar extends JPanel {
	private final DatosClub datos;
	private final Socio socio;
	private final JComboBox<String> disciplina = new JComboBox<>(Util.DISCIPLINAS);
	private final JComboBox<String> modalidad = new JComboBox<>(new String[] { "INDIVIDUAL", "DOBLES" });
	private final JTextField fecha = new JTextField(10);
	private final JSpinner hora = new JSpinner(new SpinnerNumberModel(10, 6, 21, 1));
	private final JSpinner jugadores = new JSpinner(new SpinnerNumberModel(2, 1, 10, 1));
	private final DefaultTableModel tabla = new DefaultTableModel(
			new String[] { "Instalación", "Fecha", "Hora", "Modalidad", "Jugadores" }, 0);

	public PanelSocioReservar(DatosClub datos, Socio socio) {
		this.datos = datos;
		this.socio = socio;
		setLayout(new BorderLayout(8, 8));
		setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
		form.setBorder(BorderFactory.createTitledBorder("Nueva reserva"));
		form.add(new JLabel("Disciplina:"));
		form.add(disciplina);
		form.add(new JLabel("Fecha (aaaa-mm-dd):"));
		form.add(fecha);
		form.add(new JLabel("Hora:"));
		form.add(hora);
		form.add(new JLabel("Modalidad:"));
		form.add(modalidad);
		form.add(new JLabel("Jugadores:"));
		form.add(jugadores);
		JButton b = new JButton("Reservar");
		b.addActionListener(e -> reservar());
		form.add(b);
		add(form, BorderLayout.NORTH);
		add(new JScrollPane(new JTable(tabla)), BorderLayout.CENTER);
		refrescar();
	}

	private void refrescar() {
		tabla.setRowCount(0);
		Calendar c = Calendar.getInstance();
		for (ReservaInstalacion r : socio.getReservas()) {
			c.setTime(r.getBloqueHorario());
			tabla.addRow(new Object[] { r.getInstalacion().getNombre(), Util.formato(r.getFecha()),
					c.get(Calendar.HOUR_OF_DAY) + ":00", r.getModalidad(), r.getNumJugadores() });
		}
	}

	private void reservar() {
		try {
			Date f = Util.fecha(fecha.getText());
			Calendar c = Calendar.getInstance();
			c.setTime(f);
			c.set(Calendar.HOUR_OF_DAY, (Integer) hora.getValue());
			c.set(Calendar.MINUTE, 0);
			c.set(Calendar.SECOND, 0);
			c.set(Calendar.MILLISECOND, 0);
			ReservaInstalacion r = socio.reservar(datos.getInstalaciones(), (String) disciplina.getSelectedItem(), f,
					c.getTime(), (String) modalidad.getSelectedItem(), (Integer) jugadores.getValue());
			Util.info(this,
					"Reserva confirmada en " + r.getInstalacion().getNombre() + " a las " + hora.getValue() + ":00");
			refrescar();
		} catch (RuntimeException ex) {
			Util.error(this, ex.getMessage());
		}
	}
}
