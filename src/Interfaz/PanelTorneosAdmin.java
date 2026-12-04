package Interfaz;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Date;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import Deportes.Categoria;
import Deportes.Deporte;
import Deportes.DeporteIndividual;
import Persistencia.DatosClub;
import Torneos.EncuentroTorneo;
import Torneos.InscripcionTorneo;
import Torneos.Torneo;
import Usuario.Administrador;
import Usuario.Externo;
import Usuario.Participante;
import Usuario.Socio;
import Usuario.Usuario;

public class PanelTorneosAdmin extends PanelDeporteBase {
	private static final String[] ESTADOS = { TODOS, Torneo.ABIERTO, Torneo.EN_CURSO, Torneo.FINALIZADO };
	private static final String[] CATEGORIAS = { Categoria.SUB13, Categoria.SUB15, Categoria.SUB17, Categoria.MAYORES };
	private static final String[] NIVELES = { DeporteIndividual.PRINCIPIANTE, DeporteIndividual.INTERMEDIO,
			DeporteIndividual.AVANZADO };
	private static final String[] MODALIDADES = { Torneo.SENCILLOS, Torneo.DOBLES };
	private final Administrador admin;
	private final JComboBox<String> comboTipo = new JComboBox<String>(TIPOS_TORNEO);
	private final JTextField campoNombre = new JTextField(12);
	private final JComboBox<String> comboDeporte = new JComboBox<String>(DEPORTES_TORNEO);
	private final JComboBox<String> comboCategoria = new JComboBox<String>(CATEGORIAS);
	private final JComboBox<String> comboNivel = new JComboBox<String>(NIVELES);
	private final JComboBox<String> comboModalidad = new JComboBox<String>(MODALIDADES);
	private final JSpinner spinnerCupos = new JSpinner(new SpinnerNumberModel(8, 2, 1000, 1));
	private final JTextField campoInicio = new JTextField("2026-12-20", 8);
	private final JTextField campoLimite = new JTextField("2026-12-15", 8);
	private final JTextField campoTarifa = new JTextField("20000", 6);
	private final JSpinner spinnerBono = new JSpinner(new SpinnerNumberModel(10, 1, 100, 1));
	private final JComboBox<String> comboEstado = new JComboBox<String>(ESTADOS);
	private final DefaultTableModel modelo = modeloTabla(COLUMNAS_TORNEOS);
	private final JTable tabla = new JTable(modelo);
	private ArrayList<Torneo> mostrados = new ArrayList<Torneo>();

	private void ajustarCampos() {
		boolean individual = esDisciplinaIndividual(textoElegido(comboDeporte));
		comboCategoria.setEnabled(!individual);
		comboNivel.setEnabled(individual);
		comboModalidad.setEnabled(individual);
		boolean recreativo = "RECREATIVO".equals(textoElegido(comboTipo));
		campoTarifa.setEnabled(!recreativo);
		spinnerBono.setEnabled(recreativo);
	}

	private Torneo seleccionado() {
		int filaSel = tabla.getSelectedRow();
		if (filaSel < 0) {
			error("Seleccione un torneo en la tabla");
			return null;
		}
		return mostrados.get(filaSel);
	}

	// hu16
	private void crearTorneo() {
		try {
			String nombre = campoNombre.getText();
			String nombreDeporte = textoElegido(comboDeporte);
			Deporte deporte;
			Categoria categoria = null;
			String nivel = null;
			String modalidad = null;
			if (esDisciplinaIndividual(nombreDeporte)) {
				deporte = crearDeporteIndividual(nombreDeporte);
				nivel = textoElegido(comboNivel);
				modalidad = textoElegido(comboModalidad);
			} else {
				deporte = crearDeporteConjunto(nombreDeporte);
				categoria = new Categoria(textoElegido(comboCategoria));
			}
			int cupos = (Integer) spinnerCupos.getValue();
			Date inicio = leerFecha(campoInicio.getText(), "yyyy-MM-dd");
			Date limite = leerFecha(campoLimite.getText(), "yyyy-MM-dd");
			Torneo torneo;
			if ("RECREATIVO".equals(textoElegido(comboTipo))) {
				int bono = (Integer) spinnerBono.getValue();
				torneo = admin.crearTorneoRecreativo(datos.getTorneos(), nombre, deporte, categoria, nivel, modalidad,
						cupos, inicio, limite, 0, bono);
			} else {
				double tarifa = leerDecimal(campoTarifa.getText(), "La tarifa");
				torneo = admin.crearTorneoCompetitivo(datos.getTorneos(), nombre, deporte, categoria, nivel, modalidad,
						cupos, inicio, limite, tarifa);
			}
			info("Torneo creado: [" + torneo.getId() + "] " + torneo.getNombre());
			campoNombre.setText("");
			refrescar();
		} catch (IllegalArgumentException | IllegalStateException ex) {
			error(ex.getMessage());
		}
	}

	// hu17
	private void verHistorial() {
		Torneo t = seleccionado();
		if (t != null) {
			mostrarTexto("Historial de " + t.getNombre(), admin.historialTorneo(datos.getTorneos(), t.getId()));
		}
	}

	// hu18
	private void iniciar() {
		Torneo t = seleccionado();
		if (t == null) {
			return;
		}
		if (!cofirmar("Inscritos: " + t.getInscripciones().size() + " de " + t.getCupos()
				+ " cupos.\nAl iniciar se cierran las inscripciones. ¿Continuar?")) {
			return;
		}
		try {
			admin.iniciarTorneo(t);
			info("Torneo iniciado. Encuentros generados: " + t.getEncuentros().size());
			refrescar();
		} catch (IllegalArgumentException | IllegalStateException ex) {
			error(ex.getMessage());
		}
	}

	private void finalizar() {
		Torneo t = seleccionado();
		if (t == null) {
			return;
		}
		try {
			admin.finalizarTorneo(t);
			mostrarTexto("Torneo finalizado", admin.historialTorneo(datos.getTorneos(), t.getId()));
			refrescar();
		} catch (IllegalArgumentException | IllegalStateException ex) {
			error(ex.getMessage());
		}
	}

	private int siguienteIdUsuario() {
		int max = 0;
		for (Usuario u : datos.getUsuarios()) {
			if (u.getId() > max) {
				max = u.getId();
			}
		}
		return max + 1;
	}

	// hu19
	private void registrarResultado() {
		Torneo t = seleccionado();
		if (t == null) {
			return;
		}
		ArrayList<EncuentroTorneo> pendientes = new ArrayList<EncuentroTorneo>();
		JComboBox<String> comboEncuentro = new JComboBox<String>();
		for (EncuentroTorneo e : t.getEncuentros()) {
			if (!e.isJugado()) {
				pendientes.add(e);
				comboEncuentro.addItem(e.toString());
			}
		}
		if (pendientes.isEmpty()) {
			error("Ese torneo no tiene encuentros pendientes (¿ya lo inició?)");
			return;
		}
		JSpinner spinnerLocal = new JSpinner(new SpinnerNumberModel(0, 0, 999, 1));
		JSpinner spinnerVisitante = new JSpinner(new SpinnerNumberModel(0, 0, 999, 1));
		JPanel form = new JPanel(new GridLayout(3, 2));
		form.add(new JLabel("Encuentro:"));
		form.add(comboEncuentro);
		form.add(new JLabel("Marcador local:"));
		form.add(spinnerLocal);
		form.add(new JLabel("Marcador visitante:"));
		form.add(spinnerVisitante);
		if (!dialogoFormulario("Registrar resultado", form)) {
			return;
		}
		EncuentroTorneo encuentro = elegido(comboEncuentro, pendientes);
		try {
			admin.registrarResultadoEncuentro(t, encuentro, (Integer) spinnerLocal.getValue(),
					(Integer) spinnerVisitante.getValue());
			info("Resultado registrado. Encuentros por jugar: " + t.encuentrosFaltantes());
			refrescar();
		} catch (IllegalArgumentException | IllegalStateException ex) {
			error(ex.getMessage());
		}
	}

	// hu20
	private void registrarExterno() {
		JTextField nombre = new JTextField(15);
		JTextField login = new JTextField(15);
		JPasswordField clave = new JPasswordField(15);
		JTextField nacimiento = new JTextField("2000-01-01", 10);
		JCheckBox estudiante = new JCheckBox("Es estudiante de la universidad");
		JPanel form = new JPanel(new GridLayout(5, 2));
		form.add(new JLabel("Nombre completo:"));
		form.add(nombre);
		form.add(new JLabel("Login:"));
		form.add(login);
		form.add(new JLabel("Contraseña:"));
		form.add(clave);
		form.add(new JLabel("Nacimiento (yyyy-MM-dd):"));
		form.add(nacimiento);
		form.add(new JLabel(""));
		form.add(estudiante);
		if (!dialogoFormulario("Registrar participante externo", form)) {
			return;
		}
		try {
			Date fecha = leerFecha(nacimiento.getText(), "yyyy-MM-dd");
			Externo x = admin.registrarExterno(datos.getUsuarios(), siguienteIdUsuario(), nombre.getText(),
					login.getText(), new String(clave.getPassword()), fecha, estudiante.isSelected());
			info("Participante externo registrado: " + x.getNombre() + " (id " + x.getId() + ")");
		} catch (IllegalArgumentException | IllegalStateException ex) {
			error(ex.getMessage());
		}
	}

	private Externo elegirExterno(String titulo, ArrayList<Externo> candidatos) {
		ArrayList<String> descripciones = new ArrayList<String>();
		for (Externo x : candidatos) {
			descripciones.add(x.getNombre() + " (id " + x.getId() + ")");
		}
		return elegirEnDialogo(titulo, candidatos, descripciones);
	}

	// hu21
	private void inscribirExterno() {
		Torneo t = seleccionado();
		if (t == null) {
			return;
		}
		if (!t.esIndividual()) {
			error("Los externos solo pueden jugar torneos individuales");
			return;
		}
		Externo externo = elegirExterno("¿Qué externo inscribe?", externos());
		if (externo == null) {
			return;
		}
		ArrayList<String> textosNivel = new ArrayList<String>();
		ArrayList<String> niveles = new ArrayList<String>();
		for (String n : NIVELES) {
			niveles.add(n);
			textosNivel.add(n);
		}
		String nivel = elegirEnDialogo("Nivel declarado por el externo", niveles, textosNivel);
		if (nivel == null) {
			return;
		}
		Participante companero = null;
		if (Torneo.DOBLES.equals(t.getModalidad())) {
			ArrayList<Participante> posibles = new ArrayList<Participante>();
			ArrayList<String> descripciones = new ArrayList<String>();
			for (Socio s : sociosActivos()) {
				posibles.add(s);
				descripciones.add(s.getNombre() + " (socio)");
			}
			for (Externo x : externos()) {
				if (x.getId() != externo.getId()) {
					posibles.add(x);
					descripciones.add(x.getNombre() + " (externo)");
				}
			}
			companero = elegirEnDialogo("¿Quién es su compañero?", posibles, descripciones);
			if (companero == null) {
				return;
			}
		}
		try {
			InscripcionTorneo i = admin.inscribirExterno(t, externo, nivel, companero, datos.getUsuarios(),
					todosLosSocios(), new Date());
			info("Inscripción realizada en cupo " + i.getTipoCupo().toLowerCase() + ". Tarifa: $"
					+ i.getTarifaPagada());
			refrescar();
		} catch (IllegalArgumentException | IllegalStateException ex) {
			error(ex.getMessage());
		}
	}

	private void retirarExterno() {
		Torneo t = seleccionado();
		if (t == null) {
			return;
		}
		ArrayList<Externo> inscritos = new ArrayList<Externo>();
		for (Externo x : externos()) {
			if (t.buscarInscripcion(x) != null) {
				inscritos.add(x);
			}
		}
		Externo externo = elegirExterno("¿Qué externo retira?", inscritos);
		if (externo == null) {
			return;
		}
		try {
			info(t.mensajeRetiro(admin.retirarExterno(t, externo)));
			refrescar();
		} catch (IllegalArgumentException | IllegalStateException ex) {
			error(ex.getMessage());
		}
	}

	@Override
	public void refrescar() {
		mostrados = torneosFiltrados(filtro(textoElegido(comboEstado)), null, null);
		llenarTablaTorneos(modelo, mostrados, null);
	}

	public PanelTorneosAdmin(DatosClub datos, Administrador admin) {
		super(datos);
		this.admin = admin;
		setLayout(new BorderLayout());

		comboDeporte.addActionListener(e -> ajustarCampos());
		comboTipo.addActionListener(e -> ajustarCampos());
		JButton botonCrear = new JButton("Crear torneo");
		botonCrear.addActionListener(e -> crearTorneo());
		comboEstado.addActionListener(e -> refrescar());

		JPanel crear = seccion("Crear un torneo",
				new JPanel[] {
						fila(new Component[] { new JLabel("Tipo:"), comboTipo, new JLabel("Nombre:"), campoNombre,
								new JLabel("Deporte:"), comboDeporte, new JLabel("Categoría:"), comboCategoria }),
						fila(new Component[] { new JLabel("Nivel:"), comboNivel, new JLabel("Modalidad:"),
								comboModalidad, new JLabel("Cupos:"), spinnerCupos, new JLabel("Inicio:"), campoInicio,
								new JLabel("Límite reserva:"), campoLimite }),
						fila(new Component[] { new JLabel("Tarifa (competitivo):"), campoTarifa,
								new JLabel("Bono % (recreativo):"), spinnerBono, botonCrear }) });
		JPanel filtro = seccion("Ver torneos",
				new JPanel[] { fila(new Component[] { new JLabel("Estado:"), comboEstado }) });
		add(columna(new JPanel[] { crear, filtro }), BorderLayout.NORTH);

		add(tablaConTitulo("Torneos (seleccione uno y use los botones)", tabla), BorderLayout.CENTER);

		JButton botonHistorial = new JButton("Ver historial");
		botonHistorial.addActionListener(e -> verHistorial());
		JButton botonIniciar = new JButton("Iniciar");
		botonIniciar.addActionListener(e -> iniciar());
		JButton botonResultado = new JButton("Registrar resultado");
		botonResultado.addActionListener(e -> registrarResultado());
		JButton botonFinalizar = new JButton("Finalizar");
		botonFinalizar.addActionListener(e -> finalizar());
		JButton botonNuevoExterno = new JButton("Registrar externo");
		botonNuevoExterno.addActionListener(e -> registrarExterno());
		JButton botonInscribirExterno = new JButton("Inscribir externo");
		botonInscribirExterno.addActionListener(e -> inscribirExterno());
		JButton botonRetirarExterno = new JButton("Retirar externo");
		botonRetirarExterno.addActionListener(e -> retirarExterno());
		add(columna(new JPanel[] {
				seccion("Torneo seleccionado",
						new JPanel[] { fila(
								new Component[] { botonHistorial, botonIniciar, botonResultado, botonFinalizar }) }),
				seccion("Participantes externos", new JPanel[] {
						fila(new Component[] { botonNuevoExterno, botonInscribirExterno, botonRetirarExterno }) }) }),
				BorderLayout.SOUTH);

		ajustarCampos();
		refrescar();
	}

}
