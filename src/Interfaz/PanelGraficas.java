package Interfaz;

import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import javax.swing.*;
import Deportes.*;
import Entrenamiento.RegistroAsistencia;
import Entrenamiento.SesionEntrenamiento;
import graficas.*;
import Persistencia.DatosClub;
import Tienda.Venta;
import Usuario.Participante;

/**
 * Panel con 4 graficas hechas con los datos reales del sistema. Cada una tiene
 * sus filtros: 1. Pastel : victorias / derrotas / empates de un equipo (filtro:
 * equipo y tipo de partido) 2. Barras : ingresos netos de impuestos en 5 dias
 * (filtro: tienda / cafeteria / todos y fecha inicial) 3. Lineas : asistencia
 * semanal a entrenamientos de un equipo (filtro: equipo) 4. Extra : barras con
 * los goles de cada jugador de un equipo (filtro: equipo)
 */
public class PanelGraficas extends JPanel {
	private final DatosClub datos;
	private static final String TODOS = "TODOS";

	// grafica 1
	private final GraficaPastel pastel = new GraficaPastel("Resultados del equipo");
	private final JComboBox<String> p1Equipo = new JComboBox<>();
	private final JComboBox<String> p1Tipo = new JComboBox<>(new String[] { TODOS, "INTERNO", "COMPETENCIA" });
	// grafica 2
	private final GraficaBarras barras = new GraficaBarras("Ingresos netos de impuestos (5 días)", "COP");
	private final JComboBox<String> p2Rubro = new JComboBox<>(new String[] { TODOS, "TIENDA", "CAFETERIA" });
	private final JTextField p2Fecha = new JTextField("2026-11-30", 8);
	// grafica 3
	private final GraficaLineas lineas = new GraficaLineas("Asistencia semanal a entrenamientos", "asistentes");
	private final JComboBox<String> p3Equipo = new JComboBox<>();
	// grafica 4 (extra)
	private final GraficaBarras goles = new GraficaBarras("Goles por jugador", "goles");
	private final JComboBox<String> p4Equipo = new JComboBox<>();

	public PanelGraficas(DatosClub datos) {
		this.datos = datos;
		for (Equipo e : datos.getEquipos()) {
			p1Equipo.addItem(e.getNombre());
			p3Equipo.addItem(e.getNombre());
			p4Equipo.addItem(e.getNombre());
		}
		setLayout(new GridLayout(2, 2, 6, 6));
		add(caja(pastel, "Equipo:", p1Equipo, "Partidos:", p1Tipo));
		add(caja(barras, "Rubro:", p2Rubro, "Desde (aaaa-mm-dd):", p2Fecha));
		add(caja(lineas, "Equipo:", p3Equipo, null, null));
		add(caja(goles, "Equipo:", p4Equipo, null, null));
		// al cambiar cualquier filtro se recalcula esa grafica
		p1Equipo.addActionListener(e -> actualizarPastel());
		p1Tipo.addActionListener(e -> actualizarPastel());
		p2Rubro.addActionListener(e -> actualizarBarras());
		p2Fecha.addActionListener(e -> actualizarBarras());
		p3Equipo.addActionListener(e -> actualizarLineas());
		p4Equipo.addActionListener(e -> actualizarGoles());
		actualizarPastel();
		actualizarBarras();
		actualizarLineas();
		actualizarGoles();
	}

	private JPanel caja(JPanel grafica, String t1, JComponent c1, String t2, JComponent c2) {
		JPanel p = new JPanel(new BorderLayout());
		JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
		filtros.add(new JLabel(t1));
		filtros.add(c1);
		if (t2 != null) {
			filtros.add(new JLabel(t2));
			filtros.add(c2);
		}
		p.add(filtros, BorderLayout.NORTH);
		p.add(grafica, BorderLayout.CENTER);
		return p;
	}

	// 1. PASTEL: victorias, derrotas, empates
	private void actualizarPastel() {
		String nombre = (String) p1Equipo.getSelectedItem();
		String tipo = (String) p1Tipo.getSelectedItem();
		double ganados = 0, perdidos = 0, empatados = 0;
		for (Partido p : datos.getPartidos()) {
			if (!p.isJugado())
				continue;
			if (!tipo.equals(TODOS) && !p.getAmbito().equals(tipo))
				continue;
			int propio, rival;
			if (p.getEquipo1().getNombre().equals(nombre)) {
				propio = p.getMarcadorEquipo1();
				rival = p.getMarcadorEquipo2();
			} else if (p.getEquipos().size() > 1 && p.getEquipos().get(1) != null
					&& p.getEquipos().get(1).getNombre().equals(nombre)) {
				propio = p.getMarcadorEquipo2();
				rival = p.getMarcadorEquipo1();
			} else {
				continue; // el equipo no jugo ese partido
			}
			if (propio > rival)
				ganados++;
			else if (propio < rival)
				perdidos++;
			else
				empatados++;
		}
		Map<String, Double> m = new LinkedHashMap<>();
		m.put("Victorias", ganados);
		m.put("Derrotas", perdidos);
		m.put("Empates", empatados);
		pastel.setDatos(m);
	}

	// 2. BARRAS: ingresos netos de impuestos por dia
	private void actualizarBarras() {
		String rubro = (String) p2Rubro.getSelectedItem();
		Date inicio;
		try {
			inicio = Util.fecha(p2Fecha.getText());
		} catch (IllegalArgumentException e) {
			Util.error(this, e.getMessage());
			return;
		}
		SimpleDateFormat etiqueta = new SimpleDateFormat("dd/MM");
		List<String> dias = new ArrayList<>();
		List<Double> valores = new ArrayList<>();
		Calendar c = Calendar.getInstance();
		c.setTime(inicio);
		for (int i = 0; i < 5; i++) {
			Date desde = c.getTime();
			Date hasta = Util.finDelDia(desde);
			double total = 0;
			for (Venta v : datos.getRegistroVentas().consultarPorFecha(desde, hasta)) {
				String tipo = (v instanceof Tienda.VentaTienda) ? "TIENDA" : "CAFETERIA";
				if (rubro.equals(TODOS) || rubro.equals(tipo)) {
					total += v.getRubros().get("Base gravable"); // base = total sin impuestos
				}
			}
			dias.add(etiqueta.format(desde));
			valores.add(total);
			c.add(Calendar.DAY_OF_MONTH, 1);
		}
		barras.setDatos(dias, valores);
	}

	// 3. LINEAS: asistencia semanal de un equipo
	private Equipo equipo(String nombre) {
		return datos.buscarEquipo(nombre);
	}

	private boolean esDelEquipo(Equipo e, Participante p) {
		return e != null && e.tieneJugador(p);
	}

	private void actualizarLineas() {
		Equipo e = equipo((String) p3Equipo.getSelectedItem());
		// semana (lunes) -> asistentes del equipo
		TreeMap<Date, Integer> porSemana = new TreeMap<>();
		for (SesionEntrenamiento s : datos.getSesiones()) {
			int asistentes = 0;
			boolean esDelEquipo = false;
			for (RegistroAsistencia r : s.getRegistrosAsistencia()) {
				if (esDelEquipo(e, r.getSocio())) {
					esDelEquipo = true;
					if (r.asistio())
						asistentes++;
				}
			}
			if (!esDelEquipo)
				continue;
			Calendar c = Calendar.getInstance();
			c.setTime(s.getFecha());
			c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
			c.set(Calendar.HOUR_OF_DAY, 0);
			c.set(Calendar.MINUTE, 0);
			c.set(Calendar.SECOND, 0);
			c.set(Calendar.MILLISECOND, 0);
			porSemana.merge(c.getTime(), asistentes, Integer::sum);
		}
		SimpleDateFormat etiqueta = new SimpleDateFormat("dd/MM");
		List<String> semanas = new ArrayList<>();
		List<Double> valores = new ArrayList<>();
		for (Map.Entry<Date, Integer> en : porSemana.entrySet()) {
			semanas.add(etiqueta.format(en.getKey()));
			valores.add((double) en.getValue());
		}
		lineas.setDatos(semanas, valores);
	}

	// 4. EXTRA: goles por jugador del equipo
	private void actualizarGoles() {
		Equipo e = equipo((String) p4Equipo.getSelectedItem());
		Map<String, Double> porJugador = new LinkedHashMap<>();
		if (e != null) {
			for (JugadorEquipo j : e.getJugadores())
				porJugador.put(j.getParticipante().getNombre(), 0.0);
			for (Partido p : datos.getPartidos()) {
				for (EstadisticaJugadorPartido est : p.getEstadisticas()) {
					if (est instanceof EstadisticaFutbol && porJugador.containsKey(est.getJugador().getNombre())) {
						porJugador.merge(est.getJugador().getNombre(), (double) ((EstadisticaFutbol) est).getGoles(),
								Double::sum);
					}
				}
			}
		}
		List<String> nombres = new ArrayList<>();
		for (String n : porJugador.keySet())
			nombres.add(n.split(" ")[0]); // solo primer nombre
		goles.setDatos(nombres, new ArrayList<>(porJugador.values()));
	}
}
