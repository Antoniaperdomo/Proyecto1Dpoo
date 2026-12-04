package Interfaz;

import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import Persistencia.DatosClub;
import Persistencia.PersistenciaClub;

/** Punto de entrada de la aplicacion grafica (reemplaza a la consola). */
public class Aplicacion {
	public static final String CARPETA_DATOS = "datos";

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			try {
				DatosClub datos = PersistenciaClub.cargar(CARPETA_DATOS);
				new VentanaLogin(datos).setVisible(true);
			} catch (IOException e) {
				JOptionPane.showMessageDialog(null, "No se pudieron cargar los datos: " + e.getMessage(), "Error",
						JOptionPane.ERROR_MESSAGE);
			}
		});
	}

	/** Guarda todo; se llama al cerrar la ventana principal. */
	public static void guardar(DatosClub datos) {
		try {
			PersistenciaClub.guardar(datos, CARPETA_DATOS);
		} catch (IOException e) {
			JOptionPane.showMessageDialog(null, "No se pudieron guardar los datos: " + e.getMessage(), "Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}
}