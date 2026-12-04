package Tienda;

import java.util.ArrayList;
import java.util.Date;

public class RegistroMensualidades {
	private ArrayList<Mensualidad> mensualidades = new ArrayList<Mensualidad>();

	public void registrar(Mensualidad mensualidad) {
		if (mensualidad == null) {
			throw new IllegalArgumentException("La mensualidad es obligatoria");
		}
		mensualidades.add(mensualidad);
	}

	public ArrayList<Mensualidad> getMensualidades() {
		return new ArrayList<Mensualidad>(mensualidades);
	}

	/** Suma de ingresos netos (sin IVA) de las mensualidades pagadas entre dos fechas, inclusive. */
	public double ingresoNeto(Date desde, Date hasta) {
		double total = 0;
		for (Mensualidad m : mensualidades) {
			if (!m.getFecha().before(desde) && !m.getFecha().after(hasta)) {
				total += m.calcularIngresoNeto();
			}
		}
		return total;
	}

}