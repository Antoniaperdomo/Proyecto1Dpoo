package Tienda;

import java.util.Date;
import Usuario.Socio;

/** Pago de la mensualidad de un socio. "valor" es el precio antes de IVA. */
public class Mensualidad {
	public static final int IVA = 19;

	private Socio socio;
	private Date fecha;
	private double valor;

	public Mensualidad(Socio socio, Date fecha, double valor) {
		if (socio == null || fecha == null) {
			throw new IllegalArgumentException("El socio y la fecha son obligatorios");
		}
		if (valor <= 0) {
			throw new IllegalArgumentException("El valor de la mensualidad debe ser mayor a cero");
		}
		this.socio = socio;
		this.fecha = fecha;
		this.valor = valor;
	}

	public Socio getSocio() {
		return socio;
	}

	public Date getFecha() {
		return fecha;
	}

	public double getValor() {
		return valor;
	}

	public double calcularIVA() {
		return valor * IVA / 100.0;
	}

	/** Lo que paga el socio: valor + IVA. */
	public double calcularTotal() {
		return valor + calcularIVA();
	}

	/** Lo que realmente queda como ingreso del club (sin impuestos). */
	public double calcularIngresoNeto() {
		return valor;
	}

}