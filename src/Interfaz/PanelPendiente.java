package Interfaz;

import java.awt.BorderLayout;
import javax.swing.*;

// Marcador de lugar: se reemplaza por el panel real de cada integrante.
public class PanelPendiente extends JPanel {
	public PanelPendiente(String texto) {
		setLayout(new BorderLayout());
		JLabel l = new JLabel("Pendiente: " + texto, SwingConstants.CENTER);
		add(l, BorderLayout.CENTER);
	}
}