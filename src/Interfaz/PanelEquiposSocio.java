package Interfaz;

import java.awt.BorderLayout;
import java.awt.Component;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import Deportes.Equipo;
import Deportes.JugadorEquipo;
import Persistencia.DatosClub;
import Usuario.Socio;

public class PanelEquiposSocio extends PanelDeporteBase {
	private final Socio socio;
	private final JComboBox<String> comboEquipo = new JComboBox<String>();
	private final JTextField campoPosicion = new JTextField(10);
	private final JSpinner spinnerCamiseta = new JSpinner(new SpinnerNumberModel(10, 1, 99, 1));
	private ArrayList<Equipo> disponibles = new ArrayList<Equipo>();
	private final DefaultTableModel modelo = modeloTabla(
			new String[] { "Equipo", "Deporte", "Categoría", "Posición", "Camiseta", "Jugadores" });

	private void unirme() {
		Equipo equipo = elegido(comboEquipo, disponibles);
		if (equipo == null) {
			error("No hay equipos disponibles");
			return;
		}
		try {
			socio.unirseEquipo(equipo, campoPosicion.getText(), (Integer) spinnerCamiseta.getValue());
			info("Ahora haces parte del equipo " + equipo.getNombre());
			campoPosicion.setText("");
			refrescar();
		} catch (IllegalArgumentException | IllegalStateException ex) {
			error(ex.getMessage());
		}
	}

	@Override
	public void refrescar() {
		disponibles = new ArrayList<Equipo>();
		for (Equipo e : equiposActivos()) {
			if (!e.tieneJugador(socio)) {
				disponibles.add(e);
			}
		}
		llenarComboEquipos(comboEquipo, disponibles);

		modelo.setRowCount(0);
		for (Equipo e : socio.getEquipos()) {
			JugadorEquipo j = e.buscarJugador(socio);
			String posicion = "";
			String camiseta = "";
			if (j != null) {
				posicion = j.getPosiccion();
				camiseta = "" + j.getNumeroCamiseta();
			}
			modelo.addRow(new Object[] { e.getNombre(), e.getDeporte().getNombre(), e.getCategoria().getNombre(),
					posicion, camiseta, e.getJugadores().size() + "/" + e.getCupoMax() });
		}
	}

	public PanelEquiposSocio(DatosClub datos, Socio socio) {
		super(datos);
		this.socio = socio;
		setLayout(new BorderLayout());

		JButton botonUnirme = new JButton("Unirme");
		botonUnirme.addActionListener(e -> unirme());
		add(seccion("Unirme a un equipo",
				new JPanel[] { fila(new Component[] { new JLabel("Equipo:"), comboEquipo }),
						fila(new Component[] { new JLabel("Posición:"), campoPosicion,
								new JLabel("Número de camiseta:"), spinnerCamiseta, botonUnirme }) }),
				BorderLayout.NORTH);

		JTable tabla = new JTable(modelo);
		add(tablaConTitulo("Mis equipos", tabla), BorderLayout.CENTER);

		refrescar();
	}

}
