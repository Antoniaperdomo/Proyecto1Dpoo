package Interfaz;

import java.awt.BorderLayout;
import java.awt.Component;
import java.util.ArrayList;
import java.util.Date;

import javax.swing.DefaultListModel;
import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import Deportes.EstadisticaPractica;
import Deportes.Instalacion;
import Deportes.PartidoPractica;
import Persistencia.DatosClub;
import Usuario.Socio;

public class PanelPartidoPractica extends PanelDeporteBase {
	private final Socio socio;
	private final JComboBox<String> comboDisciplina = new JComboBox<String>(DISCIPLINAS);
	private final JComboBox<String> comboInstalacion = new JComboBox<String>();
	private final JTextField campoFecha = new JTextField("2026-12-10 10:00", 12);
	private final DefaultListModel<String> modeloRivales = new DefaultListModel<String>();
	private final JList<String> listaRivales = new JList<String>(modeloRivales);
	private ArrayList<Instalacion> instalaciones = new ArrayList<Instalacion>();
	private ArrayList<Socio> rivales = new ArrayList<Socio>();
	private final JComboBox<String> comboPendientes = new JComboBox<String>();
	private final JLabel etiquetaJugador1 = new JLabel("Jugador 1:");
	private final JLabel etiquetaJugador2 = new JLabel("Jugador 2:");
	private final JSpinner spinnerSets1 = new JSpinner(new SpinnerNumberModel(0, 0, 5, 1));
	private final JSpinner spinnerSets2 = new JSpinner(new SpinnerNumberModel(0, 0, 5, 1));
	private ArrayList<PartidoPractica> pendientes = new ArrayList<PartidoPractica>();
	private final DefaultTableModel modelo = modeloTabla(
			new String[] { "Fecha", "Disciplina", "Instalación", "Jugadores", "Estado" });

	private void cambiarDisciplina() {
		String disciplina = textoElegido(comboDisciplina);
		instalaciones = new ArrayList<Instalacion>();
		comboInstalacion.removeAllItems();
		for (Instalacion i : datos.getInstalaciones()) {
			if (i.getDisciplina().equals(disciplina)) {
				instalaciones.add(i);
				comboInstalacion.addItem(
						i.getNombre() + " (" + i.getCapacidadMin() + "-" + i.getCapacidadMax() + " jugadores)");
			}
		}
		rivales = new ArrayList<Socio>();
		modeloRivales.clear();
		for (Socio s : sociosActivos()) {
			if (s != socio && s.buscarInscripcion(disciplina) != null) {
				rivales.add(s);
				modeloRivales
						.addElement(s.getNombre() + " - " + s.buscarInscripcion(disciplina).getDeporte().getNivel());
			}
		}
	}

	private void programar() {
		String disciplina = textoElegido(comboDisciplina);
		Instalacion instalacion = elegido(comboInstalacion, instalaciones);
		if (instalacion == null) {
			error("No hay instalaciones de " + disciplina);
			return;
		}
		int[] posiciones = listaRivales.getSelectedIndices();
		if (posiciones.length == 0) {
			error("Elija al menos un jugador más");
			return;
		}
		try {
			Date fecha = leerFecha(campoFecha.getText(), "yyyy-MM-dd HH:mm");
			ArrayList<Socio> jugadores = new ArrayList<Socio>();
			jugadores.add(socio);
			for (int pos : posiciones) {
				jugadores.add(rivales.get(pos));
			}
			PartidoPractica partido = socio.programarPartido(fecha, disciplina, instalacion, jugadores);
			partido.validarNiveles();
			partido.registrarEnJugadores();
			datos.getPartidosPractica().add(partido);
			info("Partido programado con " + jugadores.size() + " jugadores en " + instalacion.getNombre());
			refrescar();
		} catch (IllegalArgumentException | IllegalStateException ex) {
			error(ex.getMessage());
		}
	}

	private void actualizarEtiquetas() {
		PartidoPractica p = elegido(comboPendientes, pendientes);
		if (p == null) {
			etiquetaJugador1.setText("Jugador 1:");
			etiquetaJugador2.setText("Jugador 2:");
			return;
		}
		etiquetaJugador1.setText("Sets de " + p.getJugadoresParticipantes().get(0).getNombre() + ":");
		etiquetaJugador2.setText("Sets de " + p.getJugadoresParticipantes().get(1).getNombre() + ":");
	}

	private void registrarResultado() {
		PartidoPractica partido = elegido(comboPendientes, pendientes);
		if (partido == null) {
			error("No hay partidos pendientes de 2 jugadores");
			return;
		}
		try {
			int[] sets = { (Integer) spinnerSets1.getValue(), (Integer) spinnerSets2.getValue() };
			for (int k = 0; k < 2; k++) {
				Socio jugador = partido.getJugadoresParticipantes().get(k);
				EstadisticaPractica est = jugador.buscarInscripcion(partido.getDisciplina()).getDeporte()
						.crearEstadistica();
				est.setSetsGanados(sets[k]);
				partido.registrarEstadisticas(jugador, est);
			}
			info("Resultado registrado. Cambio de ranking:\n" + partido.finalizar());
			refrescar();
		} catch (IllegalArgumentException | IllegalStateException ex) {
			error(ex.getMessage());
		}
	}

	@Override
	public void refrescar() {
		cambiarDisciplina();

		pendientes = new ArrayList<PartidoPractica>();
		comboPendientes.removeAllItems();
		modelo.setRowCount(0);
		for (PartidoPractica p : socio.getPartidosPractica()) {
			String estado = "pendiente";
			if (p.isFinalizado()) {
				estado = "finalizado";
			}
			modelo.addRow(new Object[] { formatear(p.getFecha()), p.getDisciplina(), p.getInstalacion().getNombre(),
					nombres(p), estado });
			if (!p.isFinalizado() && p.getJugadoresParticipantes().size() == 2) {
				pendientes.add(p);
				comboPendientes.addItem(p.getDisciplina() + " | " + formatear(p.getFecha()) + " | " + nombres(p));
			}
		}
		actualizarEtiquetas();
	}

	private String nombres(PartidoPractica p) {
		String texto = "";
		for (Socio s : p.getJugadoresParticipantes()) {
			if (!texto.isEmpty()) {
				texto += " vs ";
			}
			texto += s.getNombre();
		}
		return texto;
	}

	public PanelPartidoPractica(DatosClub datos, Socio socio) {
		super(datos);
		this.socio = socio;
		setLayout(new BorderLayout());

		listaRivales.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
		listaRivales.setVisibleRowCount(4);
		comboDisciplina.addActionListener(e -> cambiarDisciplina());
		limitarAncho(comboPendientes);

		JButton botonProgramar = new JButton("Programar partido");
		botonProgramar.addActionListener(e -> programar());
		JScrollPane scrollRivales = new JScrollPane(listaRivales);

		JButton botonResultado = new JButton("Registrar resultado");
		botonResultado.addActionListener(e -> registrarResultado());
		comboPendientes.addActionListener(e -> actualizarEtiquetas());

		add(columna(new JPanel[] {
				seccion("Programar un partido de práctica", new JPanel[] {
						fila(new Component[] { new JLabel("Disciplina:"), comboDisciplina, new JLabel("Instalación:"),
								comboInstalacion, new JLabel("Fecha y hora (yyyy-MM-dd HH:mm):"), campoFecha }),
						fila(new Component[] { new JLabel("Otros jugadores (Ctrl+clic para varios):"), scrollRivales,
								botonProgramar }) }),
				seccion("Registrar resultado (partidos de 2 jugadores)",
						new JPanel[] { fila(new Component[] { new JLabel("Partido:"), comboPendientes }),
								fila(new Component[] { etiquetaJugador1, spinnerSets1, etiquetaJugador2, spinnerSets2,
										botonResultado }) }) }),
				BorderLayout.NORTH);
		add(tablaConTitulo("Mis partidos de práctica", new JTable(modelo)), BorderLayout.CENTER);

		refrescar();
	}

}
