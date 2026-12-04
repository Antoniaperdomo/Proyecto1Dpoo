package Interfaz;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import Administradores.SugerenciaProducto;
import Persistencia.DatosClub;
import Usuario.Administrador;

public class PanelAdminSugerencias extends JPanel {
	private final DatosClub datos;
	private final Administrador admin;
	private final DefaultListModel<String> modelo = new DefaultListModel<>();
	private final JList<String> lista = new JList<>(modelo);
	private final ArrayList<SugerenciaProducto> pendientes = new ArrayList<>();

	public PanelAdminSugerencias(DatosClub datos, Administrador admin) {
		this.datos = datos;
		this.admin = admin;
		setLayout(new BorderLayout(8, 8));
		setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		add(new JLabel("Sugerencias pendientes de evaluar:"), BorderLayout.NORTH);
		add(new JScrollPane(lista), BorderLayout.CENTER);
		JPanel botones = new JPanel();
		JButton ap = new JButton("Aprobar");
		JButton re = new JButton("Rechazar");
		ap.addActionListener(e -> evaluar(true));
		re.addActionListener(e -> evaluar(false));
		botones.add(ap);
		botones.add(re);
		add(botones, BorderLayout.SOUTH);
		refrescar();
	}

	private void refrescar() {
		modelo.clear();
		pendientes.clear();
		pendientes.addAll(admin.getSugerenciasPendientes(datos.getSugerencias()));
		for (SugerenciaProducto s : pendientes) {
			modelo.addElement(
					s.getNombre() + " (" + s.getCategoria() + ") - sugerido por " + s.getEmpleado().getNombre());
			;
		}
	}

	private void evaluar(boolean aprobar) {
		int i = lista.getSelectedIndex();
		if (i < 0) {
			Util.error(this, "Selecciones una sugerencia.");
			return;
		}
		admin.evaluarSugerencia(pendientes.get(i), aprobar);
		Util.info(this,
				aprobar ? "Sugerencia aporbada. Puede agregar el producto en Inventario." : "Sugerencia rechazada");
		refrescar();
	}

}
