package graficas;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

public class GraficaLineas extends JPanel {
	private String titulo, ejeY;
	private List<String> etiquetas = new ArrayList<>();
	private List<Double> valores = new ArrayList<>();

	public GraficaLineas(String titulo, String ejeY) {
		this.titulo = titulo;
		this.ejeY = ejeY;
		setBackground(Color.WHITE);
		setPreferredSize(new Dimension(520, 320));
	}

	public void setDatos(List<String> etiquetas, List<Double> valores) {
		this.etiquetas = etiquetas;
		this.valores = valores;
		repaint();
	}

	@Override
	protected void paintComponent(Graphics g0) {
		super.paintComponent(g0);
		Graphics2D g = (Graphics2D) g0;
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setFont(getFont().deriveFont(Font.BOLD, 14f));
		g.drawString(titulo, 10, 20);
		g.setFont(getFont().deriveFont(11f));
		if (valores.isEmpty()) {
			g.drawString("Sin datos", 10, 45);
			return;
		}
		int izq = 60, der = 20, arriba = 40, abajo = 45;
		int w = getWidth() - izq - der, h = getHeight() - arriba - abajo;
		double min = Double.MAX_VALUE, max = -Double.MAX_VALUE;
		for (double v : valores) {
			min = Math.min(min, v);
			max = Math.max(max, v);
		}
		if (max == min) {
			max += 1;
			min -= 1;
		}
		for (int k = 0; k <= 5; k++) {
			int y = arriba + h - (int) (h * k / 5.0);
			g.setColor(new Color(0xDDDDDD));
			g.drawLine(izq, y, izq + w, y);
			g.setColor(Color.BLACK);
			g.drawString(String.format("%.1f", min + (max - min) * k / 5.0), 5, y + 4);
		}
		g.drawString(ejeY, 5, arriba - 8);
		g.drawLine(izq, arriba, izq, arriba + h);
		g.drawLine(izq, arriba + h, izq + w, arriba + h);
		int n = valores.size();
		int[] px = new int[n], py = new int[n];
		for (int i = 0; i < n; i++) {
			px[i] = n == 1 ? izq + w / 2 : izq + i * w / (n - 1);
			py[i] = arriba + h - (int) (h * (valores.get(i) - min) / (max - min));
		}
		g.setColor(Colores.de(0));
		g.setStroke(new BasicStroke(2f));
		for (int i = 0; i + 1 < n; i++)
			g.drawLine(px[i], py[i], px[i + 1], py[i + 1]);
		g.setStroke(new BasicStroke(1f));
		for (int i = 0; i < n; i++) {
			g.fillOval(px[i] - 4, py[i] - 4, 8, 8);
			g.setColor(Color.BLACK);
			g.drawString(etiquetas.get(i), px[i] - 12, arriba + h + 15);
			g.setColor(Colores.de(0));
		}
	}
}
