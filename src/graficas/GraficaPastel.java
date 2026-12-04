package graficas;

import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JPanel;

public class GraficaPastel extends JPanel {
	private String titulo;
	private Map<String, Double> datos = new LinkedHashMap<>();

	public GraficaPastel(String titulo) {
		this.titulo = titulo;
		setBackground(Color.WHITE);
		setPreferredSize(new Dimension(420, 320));
	}

	public void setDatos(Map<String, Double> datos) {
		this.datos = datos;
		repaint();
	}

	@Override
	protected void paintComponent(Graphics g0) {
		super.paintComponent(g0);
		Graphics2D g = (Graphics2D) g0;
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setFont(getFont().deriveFont(Font.BOLD, 14f));
		g.drawString(titulo, 10, 20);
		g.setFont(getFont().deriveFont(12f));

		double total = 0;
		for (double v : datos.values())
			total += v;
		if (total <= 0) {
			g.drawString("Sin datos", 10, 45);
			return;
		}
		int lado = Math.min(getWidth() - 180, getHeight() - 50);
		if (lado < 40)
			lado = 40;
		int x = 15, y = 35;
		double angulo = 90; // empieza arriba
		int i = 0;
		for (Map.Entry<String, Double> e : datos.entrySet()) {
			double barrido = -360.0 * e.getValue() / total;
			g.setColor(Colores.de(i));
			g.fillArc(x, y, lado, lado, (int) Math.round(angulo), (int) Math.round(barrido));
			angulo += barrido;
			// leyenda a la derecha
			int ly = 50 + i * 22;
			g.fillRect(x + lado + 20, ly - 10, 12, 12);
			g.setColor(Color.BLACK);
			int pct = (int) Math.round(100 * e.getValue() / total);
			g.drawString(e.getKey() + ": " + fmt(e.getValue()) + " (" + pct + "%)", x + lado + 38, ly);
			i++;
		}
	}

	private static String fmt(double v) {
		return v == Math.rint(v) ? String.valueOf((long) v) : String.format("%.2f", v);
	}

}
