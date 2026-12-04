package Interfaz;

import java.awt.BorderLayout;
import java.awt.Component;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import Deportes.Categoria;
import Deportes.Equipo;
import Deportes.JugadorEquipo;
import Persistencia.DatosClub;
import Usuario.Administrador;
import Usuario.Socio;

public class PanelEquiposAdmin extends PanelDeporteBase {
	private static final String[] CATEGORIAS = { Categoria.SUB13, Categoria.SUB15, Categoria.SUB17, Categoria.MAYORES };
	private final Administrador admin;
	private final JTextField campoNombre = new JTextField(12);
	private final JComboBox<String> comboDeporte = new JComboBox<String>(DEPORTES_CONJUNTO);
	private final JComboBox<String> comboCategoria = new JComboBox<String>(CATEGORIAS);
	private final JSpinner spinnerCupo = new JSpinner(new SpinnerNumberModel(15, 1, 50, 1));

	private final JComboBox<String> comboEquipoInscribir = new JComboBox<String>();
	private final JComboBox<String> comboSocio = new JComboBox<String>();
	private final JTextField campoPosicion = new JTextField(8);
	private final JSpinner spinnerCamiseta = new JSpinner(new SpinnerNumberModel(10, 1, 99, 1));
	private ArrayList<Equipo> equiposInscribir = new ArrayList<Equipo>();
	private ArrayList<Socio> socios = new ArrayList<Socio>();

	private final JComboBox<String> comboEquipoBaja = new JComboBox<String>();
	private ArrayList<Equipo> equiposBaja = new ArrayList<Equipo>();
	private final JComboBox<String> comboEquipoReactivar = new JComboBox<String>();
	private ArrayList<Equipo> equiposInactivos = new ArrayList<Equipo>();

	private final DefaultTableModel modelo = modeloTabla(
			new String[] { "Nombre", "Deporte", "Categoría", "Jugadores", "Estado" });
	private final JTable tabla = new JTable(modelo);

	@Override
	public void refrescar() {
		equiposInscribir = equiposActivos();
		llenarComboEquipos(comboEquipoInscribir, equiposInscribir);
		equiposBaja = equiposActivos();
		llenarComboEquipos(comboEquipoBaja, equiposBaja);
		equiposInactivos = new ArrayList<Equipo>();
		for (Equipo e : datos.getEquipos()) {
			if (!e.isActivo()) {
				equiposInactivos.add(e);
			}
		}
		llenarComboEquipos(comboEquipoReactivar, equiposInactivos);
		socios = sociosActivos();
		llenarComboSocios(comboSocio, socios);

		modelo.setRowCount(0);
		for (Equipo e : datos.getEquipos()) {
			String estado = "de baja";
			if (e.isActivo()) {
				estado = "activo";
			}
			modelo.addRow(new Object[] { e.getNombre(), e.getDeporte().getNombre(), e.getCategoria().getNombre(),
					e.getJugadores().size() + "/" + e.getCupoMax(), estado });
		}
	}

	private void crearEquipo() {
		try {
			String nombre = campoNombre.getText();
			if (nombre.isEmpty()) {
				throw new IllegalArgumentException("Escriba el nombre del equipo");
			}
			String deporte = textoElegido(comboDeporte);
			String categoria = textoElegido(comboCategoria);
			int cupo = (Integer) spinnerCupo.getValue();
			Equipo equipo = admin.crearEquipo(nombre, crearDeporteConjunto(deporte), cupo, new Categoria(categoria),
					datos.getEquipos());
			info("Equipo creado: " + equipo.getNombre() + " (" + deporte + ", " + categoria + ")");
			campoNombre.setText("");
			refrescar();
		} catch (IllegalArgumentException | IllegalStateException ex) {
			error(ex.getMessage());
		}
	}

	private void inscribirSocio() {
		Equipo equipo = elegido(comboEquipoInscribir, equiposInscribir);
		Socio socio = elegido(comboSocio, socios);
		if (equipo == null || socio == null) {
			error("Elija un equipo y un socio");
			return;
		}
		try {
			int camiseta = (Integer) spinnerCamiseta.getValue();
			admin.inscribirEnEquipo(socio, equipo, campoPosicion.getText(), camiseta, datos.getEquipos());
			socio.getEquipos().add(equipo);
			info(socio.getNombre() + " inscrito en " + equipo.getNombre() + " con la camiseta " + camiseta + ".");
			campoPosicion.setText("");
			refrescar();
		} catch (IllegalArgumentException | IllegalStateException ex) {
			error(ex.getMessage());
		}
	}

	private void darDeBaja() {
		Equipo equipo = elegido(comboEquipoBaja, equiposBaja);
		if (equipo == null) {
			error("No hay equipos activos");
			return;
		}
		if (!cofirmar("¿Confirma dar de baja el equipo " + equipo.getNombre() + "?")) {
			return;
		}
		admin.darDeBajaEquipo(equipo);
		info("Equipo dado de baja.");
		refrescar();
	}

	private void verJugadores() {
		int filaSel = tabla.getSelectedRow();
		if (filaSel < 0) {
			error("Seleccione un equipo en la tabla");
			return;
		}
		Equipo equipo = datos.getEquipos().get(filaSel);
		String texto = "Jugadores de " + equipo.getNombre() + ":\n";
		if (equipo.getJugadores().isEmpty()) {
			texto += "  (sin jugadores)\n";
		}
		for (JugadorEquipo j : equipo.getJugadores()) {
			texto += "  #" + j.getNumeroCamiseta() + " " + j.getParticipante().getNombre() + " - " + j.getPosiccion()
					+ "\n";
		}
		mostrarTexto("Equipo " + equipo.getNombre(), texto);
	}

	private void reactivar() {
		Equipo equipo = elegido(comboEquipoReactivar, equiposInactivos);
		if (equipo == null) {
			error("No hay equipos dados de baja");
			return;
		}
		try {
			admin.reactivarEquipo(equipo);
			info("El equipo " + equipo.getNombre() + " está activo otra vez.");
			refrescar();
		} catch (IllegalArgumentException | IllegalStateException ex) {
			error(ex.getMessage());
		}
	}

	public PanelEquiposAdmin(DatosClub datos, Administrador admin) {
		super(datos);
		this.admin = admin;
		setLayout(new BorderLayout());

		JButton botonCrear = new JButton("Crear equipo");
		botonCrear.addActionListener(e -> crearEquipo());
		JPanel crear = seccion("Crear un equipo",
				new JPanel[] {
						fila(new Component[] { new JLabel("Nombre:"), campoNombre, new JLabel("Deporte:"), comboDeporte,
								new JLabel("Categoría:"), comboCategoria }),
						fila(new Component[] { new JLabel("Cupo máximo:"), spinnerCupo, botonCrear }) });

		JButton botonInscribir = new JButton("Inscribir");
		botonInscribir.addActionListener(e -> inscribirSocio());
		JPanel inscribir = seccion("Inscribir un socio en un equipo", new JPanel[] {
				fila(new Component[] { new JLabel("Equipo:"), comboEquipoInscribir, new JLabel("Socio:"), comboSocio }),
				fila(new Component[] { new JLabel("Posición:"), campoPosicion, new JLabel("Camiseta:"), spinnerCamiseta,
						botonInscribir }) });

		JButton botonReactivar = new JButton("Reactivar");
		botonReactivar.addActionListener(e -> reactivar());
		JButton botonBaja = new JButton("Dar de baja");
		botonBaja.addActionListener(e -> darDeBaja());
		JPanel baja = seccion("Dar de baja o reactivar un equipo", new JPanel[] {
				fila(new Component[] { new JLabel("Equipo:"), comboEquipoBaja, botonBaja }),
				fila(new Component[] { new JLabel("Equipo de baja:"), comboEquipoReactivar, botonReactivar }) });
		add(columna(new JPanel[] { crear, inscribir, baja }), BorderLayout.NORTH);

		add(new JScrollPane(tabla), BorderLayout.CENTER);
		JButton botonJugadores = new JButton("Ver jugadores del equipo seleccionado");
		botonJugadores.addActionListener(e -> verJugadores());
		add(fila(new Component[] { botonJugadores }), BorderLayout.SOUTH);

		refrescar();
	}

}
