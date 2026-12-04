package Interfaz;

import java.awt.*;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import Persistencia.DatosClub;
import Tienda.VentaCafeteria;
import Tienda.VentaTienda;
import graficas.GraficaBarras;

public class PanelGraficaIngresos extends JPanel {
	private static final int DIAS = 5;
	private static final String[] FUENTES = { "Todas (comparar)", "Tienda", "Cafetería", "Mensualidades" };

	private final DatosClub datos;
	private final JTextField campoDesde = new JTextField(Util.formato(sumarDias(new Date(), -(DIAS - 1))), 9);
	private final JComboBox<String> comboFuente = new JComboBox<>(FUENTES);
	private final GraficaBarras barras = new GraficaBarras("Ingresos netos (sin impuestos)", "COP");
	private final JLabel info = new JLabel(" ");

	public PanelGraficaIngresos(DatosClub datos) {
		this.datos = datos;
		setLayout(new BorderLayout(8, 8));
		setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

		JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
		filtros.add(new JLabel("Desde (aaaa-mm-dd), " + DIAS + " días:"));
		filtros.add(campoDesde);
		filtros.add(new JLabel("Fuente:"));
		filtros.add(comboFuente);
		JButton actualizar = new JButton("Actualizar");
		filtros.add(actualizar);
		add(filtros, BorderLayout.NORTH);
		add(barras, BorderLayout.CENTER);
		add(info, BorderLayout.SOUTH);

		actualizar.addActionListener(e -> actualizar());
		campoDesde.addActionListener(e -> actualizar());
		comboFuente.addActionListener(e -> actualizar());
		actualizar();
	}

	private static Date sumarDias(Date d, int dias) {
		Calendar c = Calendar.getInstance();
		c.setTime(d);
		c.add(Calendar.DAY_OF_MONTH, dias);
		return c.getTime();
	}

	private double ingreso(int fuente, Date desde, Date hasta) {
		if (fuente == 1) return datos.getRegistroVentas().ingresoNeto(VentaTienda.class, desde, hasta);
		if (fuente == 2) return datos.getRegistroVentas().ingresoNeto(VentaCafeteria.class, desde, hasta);
		return datos.getRegistroMensualidades().ingresoNeto(desde, hasta);
	}

	private void actualizar() {
		try {
			Date inicio = Util.fecha(campoDesde.getText());
			Date fin = Util.finDelDia(sumarDias(inicio, DIAS - 1));
			List<String> etiquetas = new ArrayList<>();
			List<Double> valores = new ArrayList<>();
			int fuente = comboFuente.getSelectedIndex();
			if (fuente == 0) {
				for (int f = 1; f <= 3; f++) {
					etiquetas.add(FUENTES[f]);
					valores.add(ingreso(f, inicio, fin));
				}
			} else {
				for (int i = 0; i < DIAS; i++) {
					Date dia = sumarDias(inicio, i);
					etiquetas.add(Util.formato(dia).substring(5));
					valores.add(ingreso(fuente, dia, Util.finDelDia(dia)));
				}
			}
			barras.setDatos(etiquetas, valores);
			double total = 0;
			for (double v : valores) total += v;
			info.setText("Del " + Util.formato(inicio) + " al " + Util.formato(sumarDias(inicio, DIAS - 1))
					+ "  |  Total neto: $" + String.format("%,.0f", total));
		} catch (RuntimeException ex) {
			Util.error(this, ex.getMessage());
		}
	}
}