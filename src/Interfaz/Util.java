package Interfaz;

import java.awt.Component;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JOptionPane;
import Administradores.Turno;
import Usuario.Empleado;
import Usuario.Entrenador;

/** Funciones comunes a todos los paneles (mensajes, fechas, textos). */
public class Util {
	public static final String[] DIAS = { "lunes", "martes", "miercoles", "jueves", "viernes", "sabado", "domingo" };
	public static final String[] DISCIPLINAS = { "TENIS", "PADEL", "TENISDEMESA" };
	private static final SimpleDateFormat FORMATO = new SimpleDateFormat("yyyy-MM-dd");
	private static final long DIA_MS = 24L * 60 * 60 * 1000;

	static {
		FORMATO.setLenient(false);
	}

	public static void info(Component padre, String msg) {
		JOptionPane.showMessageDialog(padre, msg, "Club Séneca", JOptionPane.INFORMATION_MESSAGE);
	}

	public static void error(Component padre, String msg) {
		JOptionPane.showMessageDialog(padre, msg, "Error", JOptionPane.ERROR_MESSAGE);
	}

	public static boolean confirmar(Component padre, String msg) {
		return JOptionPane.showConfirmDialog(padre, msg, "Confirmar",
				JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
	}

	/**
	 * Convierte "2027-01-31" en Date. Lanza IllegalArgumentException si esta mal
	 * escrita.
	 */
	public static Date fecha(String texto) {
		try {
			return FORMATO.parse(texto.trim());
		} catch (ParseException e) {
			throw new IllegalArgumentException("Fecha inválida: use el formato aaaa-mm-dd (ej. 2027-01-31)");
		}
	}

	public static Date finDelDia(Date d) {
		return new Date(d.getTime() + DIA_MS - 1);
	}

	public static String formato(Date d) {
		return FORMATO.format(d);
	}

	public static String cargo(Empleado e) {
		return (e instanceof Entrenador) ? "Entrenador" : "Fisioterapeuta";
	}

	public static String horario(Turno t) {
		return t.getDiaSemana() + " de " + t.getHoraInicio() + ":00 a " + t.getHoraFin() + ":00";
	}
}
