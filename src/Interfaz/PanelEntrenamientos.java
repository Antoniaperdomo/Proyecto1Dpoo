package Interfaz;

import java.awt.*;
import java.util.ArrayList;
import java.util.Date;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import Deportes.Instalacion;
import Entrenamiento.AnaliticaJugador;
import Entrenamiento.RegistroAsistencia;
import Entrenamiento.SesionEntrenamiento;
import Persistencia.DatosClub;
import Usuario.Entrenador;
import Usuario.Socio;
import Usuario.Usuario;

public class PanelEntrenamientos extends JPanel {
	private static final String[] ESTADOS = { RegistroAsistencia.ASISTIO, RegistroAsistencia.LLEGO_TARDE,
			RegistroAsistencia.FALTO };

	private final DatosClub datos;
	private final Entrenador entrenador;
	private final ArrayList<SesionEntrenamiento> visibles = new ArrayList<>();
	private final DefaultTableModel tabla = new DefaultTableModel(
			new String[] { "Fecha", "Hora", "Instalación", "Convocados", "Estado" }, 0) {
		@Override
		public boolean isCellEditable(int f, int c) {
			return false;
		}
	};
	private final JTable tablaSesiones = new JTable(tabla);
	private final DefaultListModel<String> detalle = new DefaultListModel<>();
	private final JTextField campoFecha = new JTextField(Util.formato(new Date()), 9);
	private final JSpinner hora = new JSpinner(new SpinnerNumberModel(10, 0, 23, 1));
	private final JSpinner duracion = new JSpinner(new SpinnerNumberModel(1.0, 0.5, 8.0, 0.5));
	private final JComboBox<Instalacion> comboInstalacion = new JComboBox<>();

	public PanelEntrenamientos(DatosClub datos, Usuario usuario) {
		this.datos = datos;
		this.entrenador = (Entrenador) usuario;
		setLayout(new BorderLayout(8, 8));
		setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

		for (Instalacion i : datos.getInstalaciones()) comboInstalacion.addItem(i);
		comboInstalacion.setRenderer(new DefaultListCellRenderer() {
			@Override
			public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
				super.getListCellRendererComponent(l, v, i, s, f);
				if (v instanceof Instalacion) setText(((Instalacion) v).getNombre());
				return this;
			}
		});
		JPanel nueva = new JPanel(new FlowLayout(FlowLayout.LEFT));
		nueva.setBorder(BorderFactory.createTitledBorder("Nueva sesión"));
		nueva.add(new JLabel("Fecha (aaaa-mm-dd):")); nueva.add(campoFecha);
		nueva.add(new JLabel("Hora:")); nueva.add(hora);
		nueva.add(new JLabel("Duración (h):")); nueva.add(duracion);
		nueva.add(new JLabel("Instalación:")); nueva.add(comboInstalacion);
		JButton crear = new JButton("Crear sesión");
		crear.addActionListener(e -> crear());
		nueva.add(crear);
		add(nueva, BorderLayout.NORTH);

		tablaSesiones.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaSesiones.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) mostrarDetalle();
		});
		JPanel izq = new JPanel(new BorderLayout());
		izq.setBorder(BorderFactory.createTitledBorder("Mis sesiones"));
		izq.add(new JScrollPane(tablaSesiones), BorderLayout.CENTER);
		JPanel der = new JPanel(new BorderLayout());
		der.setBorder(BorderFactory.createTitledBorder("Convocados y asistencia"));
		der.add(new JScrollPane(new JList<>(detalle)), BorderLayout.CENTER);
		JPanel centro = new JPanel(new GridLayout(1, 2, 8, 8));
		centro.add(izq);
		centro.add(der);
		add(centro, BorderLayout.CENTER);

		JButton convocar = new JButton("Convocar jugador");
		JButton asistencia = new JButton("Registrar asistencia");
		JButton analitica = new JButton("Ver analítica de un jugador");
		convocar.addActionListener(e -> convocar());
		asistencia.addActionListener(e -> registrarAsistencia());
		analitica.addActionListener(e -> verAnalitica());
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
		botones.add(convocar); botones.add(asistencia); botones.add(analitica);
		add(botones, BorderLayout.SOUTH);

		refrescar();
	}


	private String estado(SesionEntrenamiento s) {
		if (!s.isFinalizada()) return "abierta";
		return s.asistenciaCompleta() ? "finalizada" : "finalizada, asistencia incompleta";
	}

	private void refrescar() {
		int seleccionada = tablaSesiones.getSelectedRow();
		visibles.clear();
		tabla.setRowCount(0);
		for (SesionEntrenamiento s : datos.getSesiones()) {
			if (s.getEntrenadorResponsable().getId() == entrenador.getId()) {
				visibles.add(s);
				tabla.addRow(new Object[] { Util.formato(s.getFecha()), s.getHora() + ":00",
						s.getInstalacionUtilizada(), s.getListaDeJugadoresConvocados().size(), estado(s) });
			}
		}
		if (seleccionada >= 0 && seleccionada < visibles.size()) {
			tablaSesiones.setRowSelectionInterval(seleccionada, seleccionada);
		}
		mostrarDetalle();
	}

	private void mostrarDetalle() {
		detalle.clear();
		int f = tablaSesiones.getSelectedRow();
		if (f < 0 || f >= visibles.size()) return;
		SesionEntrenamiento s = visibles.get(f);
		for (Socio socio : s.getListaDeJugadoresConvocados()) {
			RegistroAsistencia r = s.obtenerRegistro(socio);
			detalle.addElement(r == null ? socio.getNombre() + " - pendiente" : r.toString());
		}
	}

	private SesionEntrenamiento sesionSeleccionada() {
		int f = tablaSesiones.getSelectedRow();
		if (f < 0 || f >= visibles.size()) throw new IllegalArgumentException("Seleccione una sesión de la tabla.");
		return visibles.get(f);
	}


	private void crear() {
		try {
			Instalacion inst = (Instalacion) comboInstalacion.getSelectedItem();
			if (inst == null) throw new IllegalArgumentException("No hay instalaciones.");
			Date fecha = Util.fecha(campoFecha.getText());
			datos.getSesiones().add(new SesionEntrenamiento(fecha, (Integer) hora.getValue(),
					(Double) duracion.getValue(), entrenador, inst.getNombre()));
			Util.info(this, "Sesión creada. Ahora puede convocar jugadores.");
			refrescar();
		} catch (RuntimeException ex) {
			Util.error(this, ex.getMessage());
		}
	}

	private ArrayList<Socio> socios(boolean soloActivos) {
		ArrayList<Socio> l = new ArrayList<>();
		for (Usuario u : datos.getUsuarios()) {
			if (u instanceof Socio && (!soloActivos || ((Socio) u).isActivo())) l.add((Socio) u);
		}
		return l;
	}

	private String[] nombres(ArrayList<Socio> lista) {
		String[] n = new String[lista.size()];
		for (int i = 0; i < n.length; i++) n[i] = lista.get(i).getNombre() + " (id " + lista.get(i).getId() + ")";
		return n;
	}

	private void convocar() {
		try {
			SesionEntrenamiento s = sesionSeleccionada();
			if (s.isFinalizada()) throw new IllegalStateException("La sesión ya finalizó: no se pueden cambiar los convocados.");
			ArrayList<Socio> candidatos = new ArrayList<>();
			for (Socio socio : socios(true)) if (!s.estaConvocado(socio)) candidatos.add(socio);
			if (candidatos.isEmpty()) throw new IllegalStateException("No hay más socios activos para convocar.");
			String[] opciones = nombres(candidatos);
			Object elegido = JOptionPane.showInputDialog(this, "Socio a convocar:", "Convocar",
					JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
			if (elegido == null) return;
			for (int i = 0; i < opciones.length; i++) {
				if (opciones[i].equals(elegido)) s.convocarJugador(candidatos.get(i));
			}
			refrescar();
		} catch (RuntimeException ex) {
			Util.error(this, ex.getMessage());
		}
	}

	private void registrarAsistencia() {
		try {
			SesionEntrenamiento s = sesionSeleccionada();
			if (s.getListaDeJugadoresConvocados().isEmpty())
				throw new IllegalStateException("La sesión no tiene jugadores convocados.");
			if (s.isFinalizada() && s.asistenciaCompleta())
				throw new IllegalStateException("La asistencia de esta sesión ya está completa.");
			if (!s.isFinalizada()) {
				if (!Util.confirmar(this,
						"Esto finaliza la sesión y ya no se podrán cambiar los convocados. ¿Continuar?")) return;
				s.finalizarSesion();
			}
			for (Socio socio : new ArrayList<>(s.getListaDeJugadoresConvocados())) {
				if (s.obtenerRegistro(socio) != null) continue;
				if (!pedirAsistencia(s, socio)) {
					Util.info(this, "Registro interrumpido. Puede continuar más tarde con el mismo botón.");
					break;
				}
			}
		} catch (RuntimeException ex) {
			Util.error(this, ex.getMessage());
		} finally {
			refrescar();
		}
	}

	private boolean pedirAsistencia(SesionEntrenamiento s, Socio socio) {
		JComboBox<String> estado = new JComboBox<>(ESTADOS);
		JCheckBox evaluar = new JCheckBox("Evaluar desempeño");
		JSpinner nota = new JSpinner(new SpinnerNumberModel(3.0, 1.0, 5.0, 0.5));
		JTextField comentario = new JTextField(15);
		JPanel p = new JPanel(new GridLayout(0, 2, 4, 4));
		p.add(new JLabel("Estado:")); p.add(estado);
		p.add(evaluar); p.add(nota);
		p.add(new JLabel("Comentario:")); p.add(comentario);
		int r = JOptionPane.showConfirmDialog(this, p, "Asistencia de " + socio.getNombre(),
				JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
		if (r != JOptionPane.OK_OPTION) return false;
		String est = (String) estado.getSelectedItem();
		boolean falto = RegistroAsistencia.FALTO.equals(est);
		Double n = (evaluar.isSelected() && !falto) ? (Double) nota.getValue() : null;
		String c = (falto || comentario.getText().trim().isEmpty()) ? null : comentario.getText().trim();
		s.registrarAsistencia(socio, est, n, c);
		return true;
	}

	private void verAnalitica() {
		try {
			ArrayList<Socio> todos = socios(false);
			if (todos.isEmpty()) throw new IllegalStateException("No hay socios.");
			JComboBox<String> combo = new JComboBox<>(nombres(todos));
			JTextField desde = new JTextField(10), hasta = new JTextField(10);
			JPanel p = new JPanel(new GridLayout(0, 2, 4, 4));
			p.add(new JLabel("Jugador:")); p.add(combo);
			p.add(new JLabel("Desde (aaaa-mm-dd):")); p.add(desde);
			p.add(new JLabel("Hasta (aaaa-mm-dd):")); p.add(hasta);
			int r = JOptionPane.showConfirmDialog(this, p, "Analítica de un jugador", JOptionPane.OK_CANCEL_OPTION,
					JOptionPane.PLAIN_MESSAGE);
			if (r != JOptionPane.OK_OPTION) return;
			Socio socio = todos.get(combo.getSelectedIndex());
			AnaliticaJugador a = AnaliticaJugador.calcular(socio, Util.fecha(desde.getText()),
					Util.finDelDia(Util.fecha(hasta.getText())), datos.getSesiones(), datos.getPartidos(),
					datos.getPartidosPractica());
			JTextArea area = new JTextArea(a.resumen().replace(" | ", "\n"), 9, 40);
			area.setEditable(false);
			JOptionPane.showMessageDialog(this, new JScrollPane(area), "Analítica", JOptionPane.INFORMATION_MESSAGE);
		} catch (RuntimeException ex) {
			Util.error(this, ex.getMessage());
		}
	}
}