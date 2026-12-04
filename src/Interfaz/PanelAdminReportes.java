package Interfaz;

import java.awt.*;
import java.util.*;
import javax.swing.*;
import Deportes.*;
import Persistencia.DatosClub;
import Usuario.*;

/**
 * Admin: todos los reportes. Se elige el reporte, se llenan los datos que pide
 * y se pulsa Generar.
 */
public class PanelAdminReportes extends JPanel {
	private static final String[] REPORTES = { "Ventas entre dos fechas", "Ventas por periodo",
			"Resultados de partidos", "Historial de partidos", "Evolución del ranking (disciplina)",
			"Asistencia a entrenamientos (fechas)", "Desempeño de un jugador (fechas)",
			"Desempeño de todos los socios (fechas)", "Historial de sesiones", "Estado de instalaciones (fecha y hora)",
			"Historial de reservas", "Estado del inventario" };
	private final DatosClub datos;
	private final Administrador admin;
	private final JComboBox<String> combo = new JComboBox<>(REPORTES);
	private final JTextField desde = new JTextField(9), hasta = new JTextField(9);
	private final JComboBox<String> disciplina = new JComboBox<>(Util.DISCIPLINAS);
	private final JComboBox<String> periodo = new JComboBox<>(
			new String[] { Administrador.DIARIO, Administrador.SEMANAL, Administrador.MENSUAL });
	private final JComboBox<Socio> jugador = new JComboBox<>();
	private final JSpinner hora = new JSpinner(new SpinnerNumberModel(10, 0, 23, 1));
	private final JTextArea salida = new JTextArea();

	public PanelAdminReportes(DatosClub datos, Administrador admin) {
		this.datos = datos;
		this.admin = admin;
		setLayout(new BorderLayout(6, 6));
		setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		for (Usuario u : datos.getUsuarios())
			if (u instanceof Socio)
				jugador.addItem((Socio) u);
		jugador.setRenderer(new DefaultListCellRenderer() {
			@Override
			public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
				super.getListCellRendererComponent(l, v, i, s, f);
				if (v instanceof Socio)
					setText(((Socio) v).getNombre());
				return this;
			}
		});
		JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
		fila1.add(combo);
		fila1.add(new JLabel("Desde:"));
		fila1.add(desde);
		fila1.add(new JLabel("Hasta (o fecha):"));
		fila1.add(hasta);
		JButton gen = new JButton("Generar");
		gen.addActionListener(e -> generar());
		fila1.add(gen);
		JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
		fila2.add(new JLabel("Disciplina:"));
		fila2.add(disciplina);
		fila2.add(new JLabel("Periodo:"));
		fila2.add(periodo);
		fila2.add(new JLabel("Jugador:"));
		fila2.add(jugador);
		fila2.add(new JLabel("Hora:"));
		fila2.add(hora);
		JPanel filtros = new JPanel(new GridLayout(2, 1));
		filtros.add(fila1);
		filtros.add(fila2);
		add(filtros, BorderLayout.NORTH);
		salida.setEditable(false);
		salida.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
		add(new JScrollPane(salida), BorderLayout.CENTER);
		add(new JLabel("Fechas en formato aaaa-mm-dd. Solo se usan los campos que pide cada reporte."),
				BorderLayout.SOUTH);
	}

	private DeporteIndividual deporte(String d) {
		if (d.equals("TENIS"))
			return new Tenis(DeporteIndividual.PRINCIPIANTE);
		if (d.equals("PADEL"))
			return new Padel(DeporteIndividual.PRINCIPIANTE);
		return new TenisMesa(DeporteIndividual.PRINCIPIANTE);
	}

	private ArrayList<Socio> socios() {
		ArrayList<Socio> l = new ArrayList<>();
		for (Usuario u : datos.getUsuarios())
			if (u instanceof Socio)
				l.add((Socio) u);
		return l;
	}

	private void generar() {
		try {
			salida.setText(construir(combo.getSelectedIndex()).trim());
			salida.setCaretPosition(0);
		} catch (RuntimeException ex) {
			Util.error(this, ex.getMessage());
		}
	}

	private String construir(int r) {
		switch (r) {
		case 0: {
			Date d = Util.fecha(desde.getText()), h = Util.finDelDia(Util.fecha(hasta.getText()));
			StringBuilder sb = new StringBuilder(admin.reporteVentas(datos.getRegistroVentas().getVentas(), d, h));
			Map<String, Double> rubros = datos.getRegistroVentas().totalesPorRubro(d, h);
			if (!rubros.isEmpty()) {
				sb.append("\n\nTOTALES POR RUBRO\n");
				for (Map.Entry<String, Double> e : rubros.entrySet())
					sb.append("  ").append(e.getKey()).append(": $").append(String.format("%.2f", e.getValue()))
							.append("\n");
			}
			return sb.toString();
		}
		case 1:
			return admin.reporteVentasPorPeriodo(datos.getRegistroVentas().getVentas(),
					Util.finDelDia(Util.fecha(hasta.getText())), (String) periodo.getSelectedItem());
		case 2:
			return admin.reporteResultadosPartidos(datos.getPartidos());
		case 3:
			return admin.historialPartidos(datos.getPartidos(), datos.getPartidosPractica());
		case 4: {
			ArrayList<InscripcionIndividual> ins = new ArrayList<>();
			for (Socio s : socios())
				ins.addAll(s.getInscripciones());
			return admin.reporteEvolucionRanking(ins, deporte((String) disciplina.getSelectedItem()));
		}
		case 5:
			return admin.reporteAsistenciaEntrenamientos(datos.getSesiones(), Util.fecha(desde.getText()),
					Util.finDelDia(Util.fecha(hasta.getText())));
		case 6: {
			Socio s = (Socio) jugador.getSelectedItem();
			if (s == null)
				throw new IllegalArgumentException("No hay jugadores.");
			return admin.reporteDesempenoJugador(s, Util.fecha(desde.getText()),
					Util.finDelDia(Util.fecha(hasta.getText())), datos.getSesiones(), datos.getPartidos(),
					datos.getPartidosPractica());
		}
		case 7:
			return admin.reporteDesempenoSocios(socios(), Util.fecha(desde.getText()),
					Util.finDelDia(Util.fecha(hasta.getText())), datos.getSesiones(), datos.getPartidos(),
					datos.getPartidosPractica());
		case 8:
			return admin.historialSesiones(datos.getSesiones());
		case 9: {
			Date f = Util.fecha(hasta.getText());
			Calendar c = Calendar.getInstance();
			c.setTime(f);
			c.set(Calendar.HOUR_OF_DAY, (Integer) hora.getValue());
			c.set(Calendar.MINUTE, 0);
			c.set(Calendar.SECOND, 0);
			c.set(Calendar.MILLISECOND, 0);
			return admin.reporteEstadoInstalaciones(datos.getInstalaciones(), f, c.getTime());
		}
		case 10:
			return admin.historialReservas(datos.getInstalaciones());
		default:
			return admin.reporteEstadoInventario(datos.getInventario());
		}
	}
}
