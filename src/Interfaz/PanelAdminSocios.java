package Interfaz;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import Persistencia.DatosClub;
import Usuario.*;

public class PanelAdminSocios extends JPanel {
	private final DatosClub datos;
	private final Administrador admin;
	private final DefaultTableModel tabla = new DefaultTableModel(
			new String[] { "Id", "Nombre", "Estado", "Puntos", "Equipos" }, 0) {
		@Override
		public boolean isCellEditable(int r, int c) {
			return false;
		}
	};
	private final JTable jtabla = new JTable(tabla);
	private final JTextField nombre = new JTextField(), login = new JTextField(), nacimiento = new JTextField();
	private final JPasswordField clave = new JPasswordField();

	public PanelAdminSocios(DatosClub datos, Administrador admin) {
		this.datos = datos;
		this.admin = admin;
		setLayout(new BorderLayout(8, 8));
		setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		add(new JScrollPane(jtabla), BorderLayout.CENTER);

		JPanel der = new JPanel(new BorderLayout(4, 4));
		JPanel form = new JPanel(new GridLayout(0, 1, 2, 2));
		form.setBorder(BorderFactory.createTitledBorder("Crear socio"));
		form.add(new JLabel("Nombre completo"));
		form.add(nombre);
		form.add(new JLabel("Login"));
		form.add(login);
		form.add(new JLabel("Contraseña"));
		form.add(clave);
		form.add(new JLabel("Nacimiento (aaaa-mm-dd)"));
		form.add(nacimiento);
		JButton crear = new JButton("Crear socio");
		crear.addActionListener(e -> crear());
		form.add(crear);
		der.add(form, BorderLayout.NORTH);
		JButton baja = new JButton("Dar de baja al socio seleccionado");
		baja.addActionListener(e -> darDeBaja());
		der.add(baja, BorderLayout.SOUTH);
		der.setPreferredSize(new Dimension(260, 100));
		add(der, BorderLayout.EAST);
		refrescar();
	}

	private ArrayList<Socio> socios() {
		ArrayList<Socio> l = new ArrayList<>();
		for (Usuario u : datos.getUsuarios())
			if (u instanceof Socio)
				l.add((Socio) u);
		return l;
	}

	private void refrescar() {
		tabla.setRowCount(0);
		for (Socio s : socios()) {
			tabla.addRow(new Object[] { s.getId(), s.getNombre(), s.isActivo() ? "activo" : "de baja",
					s.getPuntosFidelidad(), s.getEquipos().size() });
		}
	}

	private void crear() {
		try {
			int max = 0;
			for (Usuario u : datos.getUsuarios())
				max = Math.max(max, u.getId());
			Socio s = admin.crearSocio(max + 1, nombre.getText().trim(), login.getText().trim(),
					new String(clave.getPassword()), Util.fecha(nacimiento.getText()), datos.getUsuarios());
			Util.info(this, "Socio creado: " + s.getNombre() + " (id " + s.getId() + ")");
			nombre.setText("");
			login.setText("");
			clave.setText("");
			nacimiento.setText("");
			refrescar();
		} catch (RuntimeException ex) {
			Util.error(this, ex.getMessage());
		}
	}

	private void darDeBaja() {
		int fila = jtabla.getSelectedRow();
		if (fila < 0) {
			Util.error(this, "Seleccione un socio de la tabla.");
			return;
		}
		Socio s = datos.buscarSocio((Integer) tabla.getValueAt(fila, 0));
		if (!s.isActivo()) {
			Util.error(this, "Ese socio ya está de baja.");
			return;
		}
		if (!Util.confirmar(this, "¿Confirma dar de baja a " + s.getNombre() + "?"))
			return;
		try {
			admin.darDeBajaSocio(s, socios());
			Util.info(this, s.getNombre() + " fue dado de baja y ya no podrá iniciar sesión.");
			refrescar();
		} catch (RuntimeException ex) {
			Util.error(this, ex.getMessage());
		}
	}
}
