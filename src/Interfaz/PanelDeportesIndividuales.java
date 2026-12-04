package Interfaz;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import Deportes.InscripcionIndividual;
import Persistencia.DatosClub;
import Usuario.Socio;

public class PanelDeportesIndividuales extends PanelDeporteBase {
	private final Socio socio;
	private final JComboBox<String> comboInscribir = new JComboBox<String>(DISCIPLINAS);
	private final JComboBox<String> comboRanking = new JComboBox<String>(DISCIPLINAS);
	private final DefaultTableModel modeloMias = modeloTabla(
			new String[] { "Disciplina", "Nivel", "ELO actual", "Historial ELO" });
	private final DefaultTableModel modeloRanking = modeloTabla(new String[] { "Puesto", "Socio", "Nivel", "ELO" });

	private void llenarRanking() {
		String disciplina = textoElegido(comboRanking);
		modeloRanking.setRowCount(0);
		if (disciplina == null) {
			return;
		}
		ArrayList<InscripcionIndividual> lista = new ArrayList<InscripcionIndividual>();
		for (Socio s : sociosActivos()) {
			InscripcionIndividual i = s.buscarInscripcion(disciplina);
			if (i != null) {
				lista.add(i);
			}
		}
		for (int i = 0; i < lista.size(); i++) {
			int mejor = i;
			for (int j = i + 1; j < lista.size(); j++) {
				if (lista.get(j).getRankingELO() > lista.get(mejor).getRankingELO()) {
					mejor = j;
				}
			}
			InscripcionIndividual temp = lista.get(i);
			lista.set(i, lista.get(mejor));
			lista.set(mejor, temp);
		}
		int puesto = 1;
		for (InscripcionIndividual i : lista) {
			modeloRanking.addRow(
					new Object[] { puesto, i.getSocio().getNombre(), i.getDeporte().getNivel(), i.getRankingELO() });
			puesto++;
		}
	}

	private void inscribirme() {
		String disciplina = textoElegido(comboInscribir);
		try {
			socio.inscribirse(disciplina);
			info("Inscripción exitosa en " + disciplina);
			refrescar();
		} catch (IllegalArgumentException | IllegalStateException ex) {
			error(ex.getMessage());
		}
	}

	public PanelDeportesIndividuales(DatosClub datos, Socio socio) {
		super(datos);
		this.socio = socio;
		setLayout(new BorderLayout());

		JButton botonInscribir = new JButton("Inscribirme");
		botonInscribir.addActionListener(e -> inscribirme());
		comboRanking.addActionListener(e -> llenarRanking());
		add(columna(new JPanel[] {
				seccion("Inscribirme en una disciplina",
						new JPanel[] {
								fila(new Component[] { new JLabel("Disciplina:"), comboInscribir, botonInscribir }) }),
				seccion("Ranking del club",
						new JPanel[] { fila(new Component[] { new JLabel("Ver ranking de:"), comboRanking }) }) }),
				BorderLayout.NORTH);

		JPanel tablas = new JPanel(new GridLayout(2, 1));
		tablas.add(tablaConTitulo("Mis inscripciones", new JTable(modeloMias)));
		tablas.add(tablaConTitulo("Ranking ELO de la disciplina", new JTable(modeloRanking)));
		add(tablas, BorderLayout.CENTER);

		refrescar();
	}

	@Override
	public void refrescar() {
		modeloMias.setRowCount(0);
		for (InscripcionIndividual i : socio.getInscripciones()) {
			String historial = "";
			for (int k = 0; k < i.getHistorialElo().size(); k++) {
				if (k > 0) {
					historial += " -> ";
				}
				historial += i.getHistorialElo().get(k);
			}
			modeloMias.addRow(new Object[] { i.getDeporte().getNombre(), i.getDeporte().getNivel(), i.getRankingELO(),
					historial });
		}
		llenarRanking();
	}

}
