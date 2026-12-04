package Interfaz;

import java.awt.BorderLayout;
import java.awt.Component;
import java.util.ArrayList;
import java.util.Date;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

import Deportes.Equipo;
import Persistencia.DatosClub;
import Torneos.BonoDescuento;
import Torneos.InscripcionTorneo;
import Torneos.Torneo;
import Usuario.Socio;

public class PanelTorneosSocio extends PanelDeporteBase {
	private static final String[] ESTADOS = { Torneo.ABIERTO, TODOS, Torneo.EN_CURSO, Torneo.FINALIZADO };

	private final Socio socio;

	private final JComboBox<String> comboEstado = new JComboBox<String>(ESTADOS);
	private final JComboBox<String> comboTipo = new JComboBox<String>(
			new String[] { TODOS, "RECREATIVO", "COMPETITIVO" });
	private final JComboBox<String> comboDeporte = new JComboBox<String>();
	private final DefaultTableModel modelo = modeloTabla(COLUMNAS_TORNEOS);
	private final JTable tabla = new JTable(modelo);
	private ArrayList<Torneo> mostrados = new ArrayList<Torneo>();

	private final JTextArea areaBonos = new JTextArea(4, 40);

	@Override
	public void refrescar() {
		mostrados = torneosFiltrados(filtro(textoElegido(comboEstado)), filtro(textoElegido(comboTipo)),
				filtro(textoElegido(comboDeporte)));
		llenarTablaTorneos(modelo, mostrados, socio);

		if (socio.getBonos().isEmpty()) {
			areaBonos.setText("No tienes bonos. Los ganas siendo campeón de un torneo recreativo.");
		} else {
			String texto = "";
			for (BonoDescuento b : socio.getBonos()) {
				texto += b.toString() + "\n";
			}
			texto += "Bonos disponibles: " + socio.getBonosDisponibles().size()
					+ " (se usan al comprar en la tienda o cafetería)";
			areaBonos.setText(texto);
		}
	}

	private Torneo seleccionado() {
		int filaSel = tabla.getSelectedRow();
		if (filaSel < 0) {
			error("Seleccione un torneo en la tabla");
			return null;
		}
		return mostrados.get(filaSel);
	}

	private void verHistorial() {
		Torneo t = seleccionado();
		if (t != null) {
			mostrarTexto("Historial de " + t.getNombre(), t.getHistorial());
		}
	}

	private boolean confirmarTarifa(Torneo t) {
		if (t.getTarifa() > 0) {
			return cofirmar("Este torneo cobra una tarifa de $" + t.getTarifa() + ". ¿Confirma la inscripción?");
		}
		return true;
	}

	private void informarInscripcion(Torneo t, InscripcionTorneo i) {
		String texto = "Inscripción exitosa en " + t.getNombre() + " con cupo " + i.getTipoCupo().toLowerCase() + ".";
		if (i.getTarifaPagada() > 0) {
			texto += "\nTarifa registrada como pagada: $" + i.getTarifaPagada();
		}
		info(texto);
	}

	private void inscribirEquipo() {
		Torneo t = seleccionado();
		if (t == null) {
			return;
		}
		if (t.esIndividual()) {
			error("Ese torneo es individual. Use \"Inscribirme\".");
			return;
		}
		ArrayList<String> descripciones = new ArrayList<String>();
		for (Equipo e : socio.getEquipos()) {
			descripciones
					.add(e.getNombre() + " | " + e.getDeporte().getNombre() + " | " + e.getCategoria().getNombre());
		}
		Equipo equipo = elegirEnDialogo("¿Qué equipo inscribe?", socio.getEquipos(), descripciones);
		if (equipo == null || !confirmarTarifa(t)) {
			return;
		}
		try {
			informarInscripcion(t,
					t.inscribirEquipo(equipo, socio, datos.getEquipos(), datos.getPartidos(), new Date()));
			refrescar();
		} catch (IllegalArgumentException | IllegalStateException ex) {
			error(ex.getMessage());
		}
	}

	private void inscribirme() {
		Torneo t = seleccionado();
		if (t == null) {
			return;
		}
		if (!t.esIndividual()) {
			error("Ese torneo es de conjunto. Use \"Inscribir a mi equipo\".");
			return;
		}
		Socio companero = null;
		if (Torneo.DOBLES.equals(t.getModalidad())) {
			ArrayList<Socio> candidatos = new ArrayList<Socio>();
			for (Socio s : sociosActivos()) {
				if (s != socio && s.buscarInscripcion(t.getDeporte().getNombre()) != null) {
					candidatos.add(s);
				}
			}
			companero = elegirSocioEnDialogo("Elija a su compañero de dobles", candidatos);
			if (companero == null) {
				return;
			}
		}
		if (!confirmarTarifa(t)) {
			return;
		}
		try {
			informarInscripcion(t,
					t.inscribirParticipante(socio, companero, null, todosLosSocios(), datos.getTurnos(), new Date()));
			refrescar();
		} catch (IllegalArgumentException | IllegalStateException ex) {
			error(ex.getMessage());
		}
	}

	private InscripcionTorneo inscripcionPropia(Torneo t) {
		InscripcionTorneo i = t.buscarInscripcion(socio);
		if (i != null) {
			return i;
		}
		for (Equipo e : socio.getEquipos()) {
			i = t.buscarInscripcion(e);
			if (i != null) {
				return i;
			}
		}
		return null;
	}

	private void salirme() {
		Torneo t = seleccionado();
		if (t == null) {
			return;
		}
		InscripcionTorneo propia = inscripcionPropia(t);
		if (propia == null) {
			error("No estás inscrito en ese torneo");
			return;
		}
		if (!cofirmar("¿Seguro que desea salirse de " + t.getNombre() + "?")) {
			return;
		}
		try {
			InscripcionTorneo retirada;
			if (propia.getEquipo() != null) {
				retirada = t.retirarEquipo(propia.getEquipo(), socio);
			} else {
				retirada = t.retirarParticipante(socio);
			}
			info(t.mensajeRetiro(retirada));
			refrescar();
		} catch (IllegalArgumentException | IllegalStateException ex) {
			error(ex.getMessage());
		}
	}

	public PanelTorneosSocio(DatosClub datos, Socio socio) {
		super(datos);
		this.socio = socio;
		setLayout(new BorderLayout());

		comboDeporte.addItem(TODOS);
		for (String d : DEPORTES_TORNEO) {
			comboDeporte.addItem(d);
		}
		comboEstado.addActionListener(e -> refrescar());
		comboTipo.addActionListener(e -> refrescar());
		comboDeporte.addActionListener(e -> refrescar());
		add(seccion("Consultar torneos", new JPanel[] { fila(new Component[] { new JLabel("Estado:"), comboEstado,
				new JLabel("Tipo:"), comboTipo, new JLabel("Deporte:"), comboDeporte }) }), BorderLayout.NORTH);

		add(tablaConTitulo("Torneos (seleccione uno y use los botones de abajo)", tabla), BorderLayout.CENTER);

		JButton botonHistorial = new JButton("Ver historial");
		botonHistorial.addActionListener(e -> verHistorial());
		JButton botonEquipo = new JButton("Inscribir a mi equipo");
		botonEquipo.addActionListener(e -> inscribirEquipo());
		JButton botonInscribirme = new JButton("Inscribirme");
		botonInscribirme.addActionListener(e -> inscribirme());
		JButton botonSalir = new JButton("Salirme");
		botonSalir.addActionListener(e -> salirme());
		areaBonos.setEditable(false);
		JPanel abajo = columna(new JPanel[] {
				seccion("Acciones sobre el torneo seleccionado",
						new JPanel[] {
								fila(new Component[] { botonHistorial, botonEquipo, botonInscribirme, botonSalir }) }),
				seccion("Mis bonos de descuento",
						new JPanel[] { fila(new Component[] { new JScrollPane(areaBonos) }) }) });
		add(abajo, BorderLayout.SOUTH);

		refrescar();
	}

}
