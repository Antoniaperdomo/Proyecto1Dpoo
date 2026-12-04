package graficas;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

public class GraficaBarras extends JPanel {
	private String titulo, ejeY;
	private List<String> etiquetas = new ArrayList<>();
	private List<Double> valores = new ArrayList<>();

	public GraficaBarras(String titulo, String ejeY) {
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
		int izq = 60, der = 15, arriba = 40, abajo = 45;
		int w = getWidth() - izq - der, h = getHeight() - arriba - abajo;
		double max = 0;
		for (double v : valores)
			max = Math.max(max, v);
		if (max <= 0)
			max = 1;
		if (max < 10)
			max = Math.ceil(max); // para valores pequenos, el eje queda en enteros
		// ejes y lineas guia (5 divisiones)
		for (int k = 0; k <= 5; k++) {
			int y = arriba + h - (int) (h * k / 5.0);
			g.setColor(new Color(0xDDDDDD));
			g.drawLine(izq, y, izq + w, y);
			g.setColor(Color.BLACK);
			g.drawString(max < 10 ? String.format("%.1f", max * k / 5.0) : String.format("%.0f", max * k / 5.0), 5,
					y + 4);
		}
		g.drawString(ejeY, 5, arriba - 8);
		g.drawLine(izq, arriba, izq, arriba + h);
		g.drawLine(izq, arriba + h, izq + w, arriba + h);
		int n = valores.size();
		int ancho = w / n;
		for (int i = 0; i < n; i++) {
			int alto = (int) (h * valores.get(i) / max);
			int x = izq + i * ancho + ancho / 6;
			g.setColor(Colores.de(0));
			g.fillRect(x, arriba + h - alto, ancho * 2 / 3, alto);
			g.setColor(Color.BLACK);
			String v = String.format("%.0f", valores.get(i));
			g.drawString(v, x, arriba + h - alto - 4);
			g.drawString(etiquetas.get(i), x, arriba + h + 15);
		}
	}

}
