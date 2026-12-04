package Interfaz;

import java.awt.*;
import java.util.Calendar;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import Deportes.ReservaInstalacion;
import Usuario.Socio;

public class PanelSocioPerfil extends JPanel {
	public PanelSocioPerfil(Socio s) {
		setLayout(new BorderLayout(8, 8));
		setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

		JPanel p = new JPanel(new GridLayout(0, 2, 10, 6));
		p.setBorder(BorderFactory.createTitledBorder("Mi perfil"));
		fila(p, "Nombre", s.getNombre());
		fila(p, "Edad", String.valueOf(s.getEdad()));
		fila(p, "Puntos de fidelidad", String.valueOf(s.getPuntosFidelidad()));
		fila(p, "Equipos", String.valueOf(s.getEquipos().size()));
		fila(p, "Disciplinas individuales", String.valueOf(s.getInscripciones().size()));
		fila(p, "Reservas", String.valueOf(s.getReservas().size()));
		fila(p, "Partidos de práctica", String.valueOf(s.getPartidosPractica().size()));
		add(p, BorderLayout.NORTH);

		DefaultTableModel tabla = new DefaultTableModel(
				new String[] { "Instalación", "Fecha", "Hora", "Modalidad", "Jugadores" }, 0) {
			@Override
			public boolean isCellEditable(int r, int c) {
				return false;
			}
		};
		Calendar c = Calendar.getInstance();
		for (ReservaInstalacion r : s.getReservas()) {
			c.setTime(r.getBloqueHorario());
			tabla.addRow(new Object[] { r.getInstalacion().getNombre(), Util.formato(r.getFecha()),
					c.get(Calendar.HOUR_OF_DAY) + ":00", r.getModalidad(), r.getNumJugadores() });
		}
		JScrollPane sp = new JScrollPane(new JTable(tabla));
		sp.setBorder(BorderFactory.createTitledBorder("Mis reservas"));
		add(sp, BorderLayout.CENTER);
	}

	private void fila(JPanel p, String k, String v) {
		p.add(new JLabel(k + ":"));
		JLabel l = new JLabel(v);
		l.setFont(l.getFont().deriveFont(Font.BOLD));
		p.add(l);
	}
}
