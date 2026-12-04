package Interfaz;

import java.awt.BorderLayout;
import java.awt.Component;
import java.util.ArrayList;
import java.util.Date;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import Persistencia.DatosClub;
import Torneos.InscripcionTorneo;
import Torneos.Torneo;
import Usuario.Participante;
import Usuario.Socio;

public class PanelTorneosParticipantes extends PanelDeporteBase {
	private static final String[] ESTADOS = { Torneo.ABIERTO, TODOS, Torneo.EN_CURSO, Torneo.FINALIZADO };
	private final Participante yo;
	private final JComboBox<String> comboEstado = new JComboBox<String>(ESTADOS);
	private final DefaultTableModel modelo = modeloTabla(COLUMNAS_TORNEOS);
	private final JTable tabla = new JTable(modelo);
	private ArrayList<Torneo> mostrados = new ArrayList<Torneo>();

	public PanelTorneosParticipantes(DatosClub datos, Participante yo, boolean puedeInscribirse) {
		super(datos);
		this.yo = yo;
		setLayout(new BorderLayout());

		comboEstado.addActionListener(e -> refrescar());
		add(seccion("Torneos individuales",
				new JPanel[] { fila(new Component[] { new JLabel("Estado:"), comboEstado }) }), BorderLayout.NORTH);
		add(tablaConTitulo("Torneos (seleccione uno)", tabla), BorderLayout.CENTER);

		JButton botonHistorial = new JButton("Ver historial");
		botonHistorial.addActionListener(e -> verHistorial());
		JPanel botones = fila(new Component[] { botonHistorial });
		if (puedeInscribirse) {
			JButton botonInscribirme = new JButton("Inscribirme");
			botonInscribirme.addActionListener(e -> inscribirme());
			JButton botonSalir = new JButton("Salirme");
			botonSalir.addActionListener(e -> salirme());
			botones.add(botonInscribirme);
			botones.add(botonSalir);
		} else {
			botones.add(new JLabel("Para inscribirse en un torneo, solicítelo al administrador del club."));
		}
		add(botones, BorderLayout.SOUTH);

		refrescar();
	}

	@Override
	public void refrescar() {
		// TODO Auto-generated method stub
		mostrados = new ArrayList<Torneo>();
		for (Torneo t : torneosFiltrados(filtro(textoElegido(comboEstado)), null, null)) {
			if (t.esIndividual()) {
				mostrados.add(t);
			}
		}
		llenarTablaTorneos(modelo, mostrados, yo);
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

	private void inscribirme() {
		Torneo t = seleccionado();
		if (t == null) {
			return;
		}
		Socio companero = null;
		if (Torneo.DOBLES.equals(t.getModalidad())) {
			companero = elegirSocioEnDialogo("¿Quién es su compañero?", sociosActivos());
			if (companero == null) {
				return;
			}
		}
		try {
			InscripcionTorneo i = t.inscribirParticipante(yo, companero, null, todosLosSocios(), datos.getTurnos(),
					new Date());
			String texto = "Inscripción realizada en cupo " + i.getTipoCupo().toLowerCase() + ".";
			if (i.getTarifaPagada() > 0) {
				texto += "\nTarifa cobrada: $" + i.getTarifaPagada();
			} else {
				texto += "\nSin costo de inscripción para empleados en este torneo.";
			}
			info(texto);
			refrescar();
		} catch (IllegalArgumentException | IllegalStateException ex) {
			error(ex.getMessage());
		}
	}

	private void salirme() {
		Torneo t = seleccionado();
		if (t == null) {
			return;
		}
		if (t.buscarInscripcion(yo) == null) {
			error("No está inscrito en ese torneo");
			return;
		}
		if (!cofirmar("¿Seguro que desea salirse de " + t.getNombre() + "?")) {
			return;
		}
		try {
			info(t.mensajeRetiro(t.retirarParticipante(yo)));
			refrescar();
		} catch (IllegalArgumentException | IllegalStateException ex) {
			error(ex.getMessage());
		}
	}

}
