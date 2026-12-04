package Interfaz;

import java.awt.BorderLayout;
import java.awt.Component;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import Deportes.Equipo;
import Deportes.EstadisticaPractica;
import Deportes.InscripcionIndividual;
import Deportes.Partido;
import Deportes.PartidoPractica;
import Deportes.Suspension;
import Persistencia.DatosClub;
import Torneos.EncuentroTorneo;
import Torneos.InscripcionTorneo;
import Torneos.Torneo;
import Usuario.Socio;
import graficas.GraficaBarras;
import graficas.GraficaLineas;
import graficas.GraficaPastel;

public class PanelGraficasDeportes extends PanelDeporteBase {
	private static final String EQUIPO = "Equipo";
	private static final String JUGADOR = "Jugador individual";
	private static final String INTERNOS = "Partidos internos";
	private static final String EXTERNOS = "Competencias externas";
	private static final String TORNEOS = "Torneos del club";
	private static final String PRACTICA = "Partidos de práctica";
	private static final String TODO = "Todo el historial";
	private static final String ULTIMOS_5 = "Últimos 5";
	private static final String ULTIMOS_10 = "Últimos 10";
	// para las graficas de pastel
	private final GraficaPastel pastel = new GraficaPastel("Victorias / derrotas / empates");
	private final JComboBox<String> comboModo = new JComboBox<String>(new String[] { EQUIPO, JUGADOR });
	private final JComboBox<String> comboDisciplinaPastel = new JComboBox<String>(DISCIPLINAS);
	private final JComboBox<String> comboSujeto = new JComboBox<String>();
	private final JComboBox<String> comboCompetencia = new JComboBox<String>();
	private final JComboBox<String> comboTemporada = new JComboBox<String>();
	private ArrayList<Equipo> equiposPastel = new ArrayList<Equipo>();
	private ArrayList<Socio> sociosPastel = new ArrayList<Socio>();

	private String anio(Date fecha) {
		if (fecha == null) {
			return "";
		}
		return new SimpleDateFormat("yyyy").format(fecha);
	}

	private void agregarAnio(ArrayList<String> anios, Date fecha) {
		String a = anio(fecha);
		if (!a.isEmpty() && !anios.contains(a)) {
			anios.add(a);
		}
	}

	private void llenarTemporadas() {
		ArrayList<String> anios = new ArrayList<String>();
		for (Partido p : datos.getPartidos()) {
			agregarAnio(anios, p.getFecha());
		}
		for (PartidoPractica p : datos.getPartidosPractica()) {
			agregarAnio(anios, p.getFecha());
		}
		for (Torneo t : datos.getTorneos()) {
			for (EncuentroTorneo e : t.getEncuentros()) {
				agregarAnio(anios, e.getFecha());
			}
		}
		comboTemporada.removeAllItems();
		comboTemporada.addItem(TODOS);
		for (String a : anios) {
			comboTemporada.addItem(a);
		}
	}

	private boolean incluye(String competencia) {
		String elegida = textoElegido(comboCompetencia);
		return elegida == null || TODOS.equals(elegida) || competencia.equals(elegida);
	}

	private void sumar(int[] conteo, int propio, int rival) {
		if (propio > rival) {
			conteo[0]++;
		} else if (propio < rival) {
			conteo[1]++;
		} else {
			conteo[2]++;
		}
	}

	private void contarEquipo(Equipo equipo, int[] conteo) {
		for (Partido p : datos.getPartidos()) {
			if (!p.isJugado() || !enTemporada(p.getFecha())) {
				continue;
			}
			String tipo = EXTERNOS;
			if (Suspension.INTERNO.equals(p.getAmbito())) {
				tipo = INTERNOS;
			}
			if (!incluye(tipo)) {
				continue;
			}
			if (p.getEquipo1() == equipo) {
				sumar(conteo, p.getMarcadorEquipo1(), p.getMarcadorEquipo2());
			} else if (p.getEquipos().contains(equipo)) {
				sumar(conteo, p.getMarcadorEquipo2(), p.getMarcadorEquipo1());
			}
			if (!incluye(TORNEOS)) {
				return;
			}
			for (Torneo t : datos.getTorneos()) {
				for (EncuentroTorneo e : t.getEncuentros()) {
					if (!e.isJugado() || !enTemporada(e.getFecha())) {
						continue;
					}
					if (e.getLocal().esDeEquipo(equipo)) {
						sumar(conteo, e.getMarcadorLocal(), e.getMarcadorVisitante());
					} else if (e.getVisitante().esDeEquipo(equipo)) {
						sumar(conteo, e.getMarcadorVisitante(), e.getMarcadorLocal());
					}
				}
			}
		}
	}

	private void contarJugador(Socio socio, String disciplina, int[] conteo) {
		if (incluye(PRACTICA)) {
			for (PartidoPractica p : datos.getPartidosPractica()) {
				if (!p.isFinalizado() || !p.getDisciplina().equals(disciplina) || !enTemporada(p.getFecha())
						|| !p.getJugadoresParticipantes().contains(socio)
						|| p.getJugadoresParticipantes().size() != 2) {
					continue;
				}
				Socio rival = p.getJugadoresParticipantes().get(0);
				if (rival == socio) {
					rival = p.getJugadoresParticipantes().get(1);
				}
				EstadisticaPractica mia = p.getEstadisticasPorJugador().get(socio);
				EstadisticaPractica suya = p.getEstadisticasPorJugador().get(rival);
				if (mia != null && suya != null) {
					sumar(conteo, mia.getSetsGanados(), suya.getSetsGanados());
				}
			}
		}
		if (!incluye(TORNEOS)) {
			return;
		}
		for (Torneo t : datos.getTorneos()) {
			if (!t.esIndividual() || !t.getDeporte().getNombre().equals(disciplina)) {
				continue;
			}
			for (EncuentroTorneo e : t.getEncuentros()) {
				if (!e.isJugado() || !enTemporada(e.getFecha())) {
					continue;
				}
				InscripcionTorneo local = e.getLocal();
				InscripcionTorneo visitante = e.getVisitante();
				if (local.incluye(socio)) {
					sumar(conteo, e.getMarcadorLocal(), e.getMarcadorVisitante());
				} else if (visitante.incluye(socio)) {
					sumar(conteo, e.getMarcadorVisitante(), e.getMarcadorLocal());
				}
			}
		}
	}

	private void actualizarPastel() {
		if (cargando) {
			return;
		}
		int[] conteo = new int[3];
		if (EQUIPO.equals(textoElegido(comboModo))) {
			Equipo equipo = elegido(comboSujeto, equiposPastel);
			if (equipo != null) {
				contarEquipo(equipo, conteo);
			}
		} else {
			Socio socio = elegido(comboSujeto, sociosPastel);
			if (socio != null) {
				contarJugador(socio, textoElegido(comboDisciplinaPastel), conteo);
			}
		}

		Map<String, Double> m = new LinkedHashMap<String, Double>();
		m.put("Victorias", (double) conteo[0]);
		m.put("Derrotas", (double) conteo[1]);
		m.put("Empates", (double) conteo[2]);
		pastel.setDatos(m);
	}

	private void cambiarModoPastel() {
		cargando = true;
		boolean equipo = EQUIPO.equals(textoElegido(comboModo));
		comboDisciplinaPastel.setEnabled(!equipo);
		comboCompetencia.removeAllItems();
		comboCompetencia.addItem(TODOS);
		if (equipo) {
			equiposPastel = datos.getEquipos();
			llenarComboEquipos(comboSujeto, equiposPastel);
			comboCompetencia.addItem(INTERNOS);
			comboCompetencia.addItem(EXTERNOS);
		} else {
			String disciplina = textoElegido(comboDisciplinaPastel);
			sociosPastel = new ArrayList<Socio>();
			for (Socio s : todosLosSocios()) {
				if (s.buscarInscripcion(disciplina) != null) {
					sociosPastel.add(s);
				}
			}
			llenarComboSocios(comboSujeto, sociosPastel);
			comboCompetencia.addItem(PRACTICA);
		}
		comboCompetencia.addItem(TORNEOS);
		llenarTemporadas();
		cargando = false;
		actualizarPastel();
	}

	private boolean enTemporada(Date fecha) {
		String temporada = textoElegido(comboTemporada);
		if (temporada == null || TODOS.equals(temporada)) {
			return true;
		}
		return temporada.equals(anio(fecha));
	}

	private JPanel armarPastel() {
		limitarAncho(comboSujeto);
		comboModo.addActionListener(e -> cambiarModoPastel());
		comboDisciplinaPastel.addActionListener(e -> cambiarModoPastel());
		comboSujeto.addActionListener(e -> actualizarPastel());
		comboCompetencia.addActionListener(e -> actualizarPastel());
		comboTemporada.addActionListener(e -> actualizarPastel());
		JPanel p = new JPanel(new BorderLayout());
		p.add(columna(new JPanel[] {
				fila(new Component[] { new JLabel("Ver:"), comboModo, new JLabel("Disciplina (jugador):"),
						comboDisciplinaPastel }),
				fila(new Component[] { new JLabel("Equipo / jugador:"), comboSujeto, new JLabel("Competencia:"),
						comboCompetencia, new JLabel("Temporada:"), comboTemporada }) }),
				BorderLayout.NORTH);
		p.add(pastel, BorderLayout.CENTER);
		return p;
	}

	private boolean cargando = false;
	// lineas
	private final GraficaLineas lineas = new GraficaLineas("Evolución del ranking ELO", "ELO");
	private final JComboBox<String> comboDisciplinaLineas = new JComboBox<String>(DISCIPLINAS);
	private final JComboBox<String> comboJugadorLineas = new JComboBox<String>();
	private final JComboBox<String> comboCantidad = new JComboBox<String>(new String[] { TODO, ULTIMOS_5, ULTIMOS_10 });
	private ArrayList<Socio> sociosLineas = new ArrayList<Socio>();

	private void actualizarLineas() {
		List<String> etiquetas = new ArrayList<String>();
		List<Double> valores = new ArrayList<Double>();
		Socio socio = elegido(comboJugadorLineas, sociosLineas);
		if (socio != null) {
			InscripcionIndividual insc = socio.buscarInscripcion(textoElegido(comboDisciplinaLineas));
			ArrayList<Integer> historial = insc.getHistorialElo();
			int desde = 0;
			String cantidad = textoElegido(comboCantidad);
			if (ULTIMOS_5.equals(cantidad)) {
				desde = historial.size() - 5;
			} else if (ULTIMOS_10.equals(cantidad)) {
				desde = historial.size() - 10;
			}
			if (desde < 0) {
				desde = 0;
			}
			for (int k = desde; k < historial.size(); k++) {
				if (k == 0) {
					etiquetas.add("Inicio");
				} else {
					etiquetas.add("P" + k);
				}
				valores.add((double) historial.get(k));
			}
		}
		lineas.setDatos(etiquetas, valores);
	}

	private void cambiarDisciplinaLineas() {
		String disciplina = textoElegido(comboDisciplinaLineas);
		sociosLineas = new ArrayList<Socio>();
		for (Socio s : todosLosSocios()) {
			if (s.buscarInscripcion(disciplina) != null) {
				sociosLineas.add(s);
			}
		}
		llenarComboSocios(comboJugadorLineas, sociosLineas);
		actualizarLineas();
	}

	private JPanel armarLineas() {
		limitarAncho(comboJugadorLineas);
		comboDisciplinaLineas.addActionListener(e -> cambiarDisciplinaLineas());
		comboJugadorLineas.addActionListener(e -> actualizarLineas());
		comboCantidad.addActionListener(e -> actualizarLineas());
		JPanel p = new JPanel(new BorderLayout());
		p.add(fila(new Component[] { new JLabel("Disciplina:"), comboDisciplinaLineas, new JLabel("Jugador:"),
				comboJugadorLineas, new JLabel("Mostrar:"), comboCantidad }), BorderLayout.NORTH);
		p.add(lineas, BorderLayout.CENTER);
		p.add(fila(new Component[] {
				new JLabel("Cada punto es el ELO después de un partido (\"Inicio\" = ELO al inscribirse).") }),
				BorderLayout.SOUTH);
		return p;
	}

	// para barras
	private final GraficaBarras barras = new GraficaBarras("Ocupación de torneos (% de cupos llenos)", "% cupos");
	private final JComboBox<String> comboEstadoBarras = new JComboBox<String>(
			new String[] { TODOS, Torneo.ABIERTO, Torneo.EN_CURSO, Torneo.FINALIZADO });
	private final JComboBox<String> comboDeporteBarras = new JComboBox<String>();

	private void actualizarBarras() {
		List<String> etiquetas = new ArrayList<String>();
		List<Double> valores = new ArrayList<Double>();
		for (Torneo t : torneosFiltrados(filtro(textoElegido(comboEstadoBarras)), null,
				filtro(textoElegido(comboDeporteBarras)))) {
			etiquetas.add("#" + t.getId());
			valores.add(100.0 * t.getInscripciones().size() / t.getCupos());
		}
		barras.setDatos(etiquetas, valores);
	}

	private JPanel armarBarras() {
		comboDeporteBarras.addItem(TODOS);
		for (String d : DEPORTES_TORNEO) {
			comboDeporteBarras.addItem(d);
		}
		comboEstadoBarras.addActionListener(e -> actualizarBarras());
		comboDeporteBarras.addActionListener(e -> actualizarBarras());
		JPanel p = new JPanel(new BorderLayout());
		p.add(fila(new Component[] { new JLabel("Estado:"), comboEstadoBarras, new JLabel("Deporte:"),
				comboDeporteBarras }), BorderLayout.NORTH);
		p.add(barras, BorderLayout.CENTER);
		p.add(fila(new Component[] {
				new JLabel("Cada barra es un torneo (#id). Sirve para ver qué torneos tienen más demanda.") }),
				BorderLayout.SOUTH);
		return p;
	}

	public PanelGraficasDeportes(DatosClub datos) {
		super(datos);
		setLayout(new BorderLayout());
		JTabbedPane pestanas = new JTabbedPane();
		pestanas.addTab("Resultados (pastel)", armarPastel());
		pestanas.addTab("Ranking ELO (líneas)", armarLineas());
		pestanas.addTab("Ocupación torneos (barras)", armarBarras());
		add(pestanas, BorderLayout.CENTER);
		refrescar();
	}

	@Override
	public void refrescar() {
		cambiarModoPastel();
		cambiarDisciplinaLineas();
		actualizarBarras();
	}
}
