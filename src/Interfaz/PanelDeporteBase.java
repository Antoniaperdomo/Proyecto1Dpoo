package Interfaz;

import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

import Deportes.Baloncesto;
import Deportes.DeporteConjunto;
import Deportes.DeporteIndividual;
import Deportes.Equipo;
import Deportes.Futbol;
import Deportes.Padel;
import Deportes.Tenis;
import Deportes.TenisMesa;
import Deportes.Voleibol;
import Persistencia.DatosClub;
import Torneos.CatalogoTorneos;
import Torneos.InscripcionTorneo;
import Torneos.Torneo;
import Torneos.TorneoRecreativo;
import Usuario.Externo;
import Usuario.Participante;
import Usuario.Socio;
import Usuario.Usuario;

public abstract class PanelDeporteBase extends JPanel {
	public static final String[] DISCIPLINAS = { "TENIS", "PADEL", "TENISDEMESA" };
	public static final String[] DEPORTES_CONJUNTO = { "FUTBOL", "BALONCESTO", "VOLEIBOL" };
	public static final String[] DEPORTES_TORNEO = { "FUTBOL", "BALONCESTO", "VOLEIBOL", "TENIS", "PADEL",
			"TENISDEMESA" };
	public static final String[] TIPOS_TORNEO = { "RECREATIVO", "COMPETITIVO" };
	public static final String TODOS = "TODOS";
	public static final String[] COLUMNAS_TORNEOS = { "Id", "Nombre", "Tipo", "Deporte", "Categoría / nivel", "Inicio",
			"Cupos reg.", "Cupos pref.", "Tarifa / premio", "Estado", "Inscrito" };
	protected final DatosClub datos;

	public abstract void refrescar();

	public PanelDeporteBase(DatosClub datos) {
		this.datos = datos;
		addComponentListener(new ComponentAdapter() {
			@Override
			public void componentShown(ComponentEvent e) {
				refrescar();
			}
		});
	}
	

	protected void info(String mensaje) {
		JOptionPane.showMessageDialog(this, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
	}

	protected void error(String mensaje) {
		JOptionPane.showMessageDialog(this, mensaje, "No se pudo completar", JOptionPane.WARNING_MESSAGE);
	}

	protected boolean cofirmar(String pregunta) {
		int r = JOptionPane.showConfirmDialog(this, pregunta, "Confirmar", JOptionPane.YES_NO_OPTION);
		return r == JOptionPane.YES_OPTION;
	}

	protected void mostratTexto(String titulo, String texto) {
		JTextArea area = new JTextArea(texto, 18, 60);
		area.setEditable(false);
		JOptionPane.showMessageDialog(this, new JScrollPane(area), titulo, JOptionPane.PLAIN_MESSAGE);
	}

	protected boolean dialogoFormulario(String titulo, JPanel formulario) {
		int r = JOptionPane.showConfirmDialog(this, formulario, titulo, JOptionPane.OK_CANCEL_OPTION,
				JOptionPane.PLAIN_MESSAGE);
		return r == JOptionPane.OK_OPTION;
	}

	protected <T> T elegido(JComboBox<String> combo, ArrayList<T> lista) {
		int pos = combo.getSelectedIndex();
		if (pos < 0 || pos >= lista.size()) {
			return null;
		}
		return lista.get(pos);
	}

	protected <T> T elegirEnDialogo(String titulo, ArrayList<T> items, ArrayList<String> descripciones) {
		if (items.isEmpty()) {
			error("No hay opciones disponibles para: " + titulo);
			return null;
		}
		JComboBox<String> combo = new JComboBox<String>();
		for (String d : descripciones) {
			combo.addItem(d);
		}
		JPanel p = new JPanel(new GridLayout(2, 1));
		p.add(new JLabel(titulo));
		p.add(combo);
		if (!dialogoFormulario(titulo, p)) {
			return null;
		}
		return elegido(combo, items);
	}

	protected Socio elegirSocioEnDialogo(String titulo, ArrayList<Socio> socios) {
		ArrayList<String> descripciones = new ArrayList<String>();
		for (Socio s : socios) {
			descripciones.add(s.getNombre() + " (id " + s.getId() + ")");
		}
		return elegirEnDialogo(titulo, socios, descripciones);
	}

	protected boolean estaInscrito(Torneo t, Participante yo) {
		for (InscripcionTorneo i : t.getInscripciones()) {
			if (i.incluye(yo)) {
				return true;
			}
		}
		return false;
	}

	protected void llenarTablaTorneos(DefaultTableModel modelo, ArrayList<Torneo> torneos, Participante yo) {
		modelo.setRowCount(0);
		for (Torneo t : torneos) {
			String categoriaONivel;
			if (t.esIndividual()) {
				categoriaONivel = t.getNivel() + " " + t.getModalidad();
			} else {
				categoriaONivel = t.getCategoria().getNombre();
			}
			String premio;
			if (t.getTipo().equals("RECREATIVO")) {
				premio = "bono " + ((TorneoRecreativo) t).getPorcentajeBono() + "%";
			} else {
				premio = "$" + t.getTarifa();
			}
			String inscrito = "";
			if (yo != null && estaInscrito(t, yo)) {
				inscrito = "SÍ";
			}
			modelo.addRow(new Object[] { t.getId(), t.getNombre(), t.getTipo(), t.getDeporte().getNombre(),
					categoriaONivel, new SimpleDateFormat("yyyy-MM-dd").format(t.getFechaInicio()),
					t.contarOcupados(InscripcionTorneo.REGULAR) + "/" + t.getCuposRegulares(),
					t.contarOcupados(InscripcionTorneo.PREFERENCIAL) + "/" + t.getCuposPreferenciales(), premio,
					t.getEstado(), inscrito });
		}
	}
	protected void mostrarTexto(String titulo, String texto) {
		JTextArea area = new JTextArea(texto, 18, 60);
		area.setEditable(false);
		JOptionPane.showMessageDialog(this, new JScrollPane(area), titulo, JOptionPane.PLAIN_MESSAGE);
	}

	protected DefaultTableModel modeloTabla(String[] columnas) {
		return new DefaultTableModel(columnas, 0) {
			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};
	}

	protected JPanel seccion(String titulo, JPanel... filas) {
		JPanel p = new JPanel();
		p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
		for (JPanel f : filas) {
			p.add(f);
		}
		p.setBorder(BorderFactory.createTitledBorder(titulo));
		return p;
	}

	protected JScrollPane tablaConTitulo(String titulo, JTable tabla) {
		JScrollPane sp = new JScrollPane(tabla);
		sp.setBorder(BorderFactory.createTitledBorder(titulo));
		return sp;
	}

	protected JPanel columna(JPanel... secciones) {
		JPanel p = new JPanel();
		p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
		for (JPanel s : secciones) {
			p.add(s);
		}
		return p;
	}

	protected void limitarAncho(JComboBox<String> combo) {
		combo.setPrototypeDisplayValue("XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX");
	}

	protected Date leerFecha(String texto, String formato) {
		SimpleDateFormat sdf = new SimpleDateFormat(formato);
		sdf.setLenient(false);
		try {
			return sdf.parse(texto);
		} catch (ParseException e) {
			throw new IllegalArgumentException("Fecha inválida, use el formato " + formato);
		}
	}

	protected String formatear(Date fecha) {
		if (fecha == null) {
			return "";
		}
		return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(fecha);
	}

	protected int leerEntero(String texto, String campo) {
		try {
			return Integer.parseInt(texto);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException(campo + " debe ser un número entero");
		}
	}

	protected double leerDecimal(String texto, String campo) {
		try {
			return Double.parseDouble(texto);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException(campo + " debe ser un número");
		}
	}

	protected String textoElegido(JComboBox<String> combo) {
		Object o = combo.getSelectedItem();
		if (o == null) {
			return null;
		}
		return o.toString();
	}

	protected ArrayList<Socio> todosLosSocios() {
		ArrayList<Socio> socios = new ArrayList<Socio>();
		for (Usuario u : datos.getUsuarios()) {
			Socio s = datos.buscarSocio(u.getId());
			if (s != null) {
				socios.add(s);
			}
		}
		return socios;
	}

	protected ArrayList<Socio> sociosActivos() {
		ArrayList<Socio> activos = new ArrayList<Socio>();
		for (Socio s : todosLosSocios()) {
			if (s.isActivo()) {
				activos.add(s);
			}
		}
		return activos;
	}

	protected ArrayList<Externo> externos() {
		ArrayList<Externo> lista = new ArrayList<Externo>();
		for (Usuario u : datos.getUsuarios()) {
			if (u.getClass() == Externo.class) {
				lista.add((Externo) u);
			}
		}
		return lista;
	}

	protected ArrayList<Equipo> equiposActivos() {
		ArrayList<Equipo> activos = new ArrayList<Equipo>();
		for (Equipo e : datos.getEquipos()) {
			if (e.isActivo()) {
				activos.add(e);
			}
		}
		return activos;
	}

	protected void llenarComboSocios(JComboBox<String> combo, ArrayList<Socio> socios) {
		limitarAncho(combo);
		combo.removeAllItems();
		for (Socio s : socios) {
			combo.addItem(s.getNombre() + " (id " + s.getId() + ")");
		}
	}

	protected void llenarComboEquipos(JComboBox<String> combo, ArrayList<Equipo> equipos) {
		limitarAncho(combo);
		combo.removeAllItems();
		for (Equipo e : equipos) {
			combo.addItem(e.getNombre() + " | " + e.getDeporte().getNombre() + " | " + e.getCategoria().getNombre()
					+ " | " + e.getJugadores().size() + "/" + e.getCupoMax());
		}
	}

	protected ArrayList<Torneo> torneosFiltrados(String estado, String tipo, String deporte) {
		return CatalogoTorneos.filtrar(datos.getTorneos(), estado, tipo, deporte);
	}

	protected String filtro(String valor) {
		if (valor == null || TODOS.equals(valor)) {
			return null;
		}
		return valor;
	}

	protected DeporteConjunto crearDeporteConjunto(String nombre) {
		if (nombre.equals("FUTBOL")) {
			return new Futbol();
		} else if (nombre.equals("BALONCESTO")) {
			return new Baloncesto();
		}
		return new Voleibol();
	}

	protected DeporteIndividual crearDeporteIndividual(String disciplina) {
		if (disciplina.equals("TENIS")) {
			return new Tenis(DeporteIndividual.PRINCIPIANTE);
		} else if (disciplina.equals("PADEL")) {
			return new Padel(DeporteIndividual.PRINCIPIANTE);
		}
		return new TenisMesa(DeporteIndividual.PRINCIPIANTE);
	}

	protected boolean esDisciplinaIndividual(String deporte) {
		for (String d : DISCIPLINAS) {
			if (d.equals(deporte)) {
				return true;
			}
		}
		return false;
	}

	protected JPanel fila(Component... componentes) {
		JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
		for (Component c : componentes) {
			p.add(c);
		}
		return p;
	}

}
