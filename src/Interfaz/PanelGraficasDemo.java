package Interfaz;

import javax.swing.JPanel;
import graficas.*;
import java.awt.*;
import java.util.*;

public class PanelGraficasDemo extends JPanel {
	public PanelGraficasDemo() {
		setLayout(new GridLayout(2, 2));
		GraficaPastel pastel = new GraficaPastel("Resultados del equipo");
		Map<String, Double> m = new LinkedHashMap<>();
		m.put("Victorias", 8.0); m.put("Derrotas", 3.0); m.put("Empates", 2.0);
		pastel.setDatos(m);
		GraficaBarras barras = new GraficaBarras("Ingresos por día", "COP");
		barras.setDatos(Arrays.asList("L", "M", "X", "J", "V"), Arrays.asList(120000.0, 95000.0, 150000.0, 80000.0, 170000.0));
		GraficaLineas lineas = new GraficaLineas("Asistencia por semana", "asistentes");
		lineas.setDatos(Arrays.asList("S1", "S2", "S3", "S4"), Arrays.asList(10.0, 12.0, 9.0, 14.0));
		add(pastel); add(barras); add(lineas);
	}
}

