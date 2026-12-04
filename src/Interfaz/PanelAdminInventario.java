package Interfaz;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import Persistencia.DatosClub;
import Tienda.Articulo;
import Tienda.ExistenciaArticulo;
import Tienda.Producto;
import Tienda.Ubicacion;
import Usuario.Administrador;

/** Admin: ver el inventario, reabastecer un articulo y moverlo entre ubicaciones. */
public class PanelAdminInventario extends JPanel {
	private final DatosClub datos;
	private final Administrador admin;
	private final DefaultTableModel tabla = new DefaultTableModel(
			new String[] { "Artículo", "Categoría", "Ubicación", "Cantidad" }, 0) {
		@Override
		public boolean isCellEditable(int fila, int col) {
			return false;
		}
	};
	private final JComboBox<Articulo> comboArticulo = new JComboBox<>();
	private final JComboBox<Ubicacion> comboOrigen = new JComboBox<>();
	private final JComboBox<Ubicacion> comboDestino = new JComboBox<>();
	private final JSpinner cantidad = new JSpinner(new SpinnerNumberModel(1, 1, 10000, 1));

	public PanelAdminInventario(DatosClub datos, Administrador admin) {
		this.datos = datos;
		this.admin = admin;
		setLayout(new BorderLayout(8, 8));
		setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

		add(new JScrollPane(new JTable(tabla)), BorderLayout.CENTER);

		for (Producto p : datos.getProductos()) {
			if (p instanceof Articulo) comboArticulo.addItem((Articulo) p);
		}
		for (Ubicacion u : datos.getUbicaciones()) {
			comboOrigen.addItem(u);
			comboDestino.addItem(u);
		}
		ListCellRenderer<Object> render = new DefaultListCellRenderer() {
			@Override
			public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
				super.getListCellRendererComponent(l, v, i, s, f);
				if (v instanceof Articulo) setText(((Articulo) v).getNombre());
				if (v instanceof Ubicacion) setText(((Ubicacion) v).getNombre());
				return this;
			}
		};
		comboArticulo.setRenderer(render);
		comboOrigen.setRenderer(render);
		comboDestino.setRenderer(render);

		JPanel form = new JPanel(new GridLayout(0, 2, 4, 4));
		form.setBorder(BorderFactory.createTitledBorder("Operaciones"));
		form.add(new JLabel("Artículo:")); form.add(comboArticulo);
		form.add(new JLabel("Ubicación (reabastecer u origen):")); form.add(comboOrigen);
		form.add(new JLabel("Destino (solo para mover):")); form.add(comboDestino);
		form.add(new JLabel("Cantidad:")); form.add(cantidad);
		JButton reabastecer = new JButton("Reabastecer");
		JButton mover = new JButton("Mover origen → destino");
		reabastecer.addActionListener(e -> reabastecer());
		mover.addActionListener(e -> mover());
		form.add(reabastecer); form.add(mover);
		add(form, BorderLayout.SOUTH);
		refrescar();
	}

	private void refrescar() {
		tabla.setRowCount(0);
		for (ExistenciaArticulo e : datos.getInventario().getExistencias()) {
			tabla.addRow(new Object[] { e.getArticulo().getNombre(), e.getArticulo().getCategoria(),
					e.getUbicacion().getNombre(), e.getCantidadDisponible() });
		}
	}

	private void reabastecer() {
		try {
			Articulo a = (Articulo) comboArticulo.getSelectedItem();
			Ubicacion u = (Ubicacion) comboOrigen.getSelectedItem();
			if (a == null || u == null) throw new IllegalArgumentException("Seleccione artículo y ubicación.");
			admin.reabastecer(a, u, (Integer) cantidad.getValue(), datos.getInventario().getExistencias());
			Util.info(this, "Inventario actualizado.");
			refrescar();
		} catch (RuntimeException ex) {
			Util.error(this, ex.getMessage());
		}
	}

	private void mover() {
		try {
			Articulo a = (Articulo) comboArticulo.getSelectedItem();
			Ubicacion o = (Ubicacion) comboOrigen.getSelectedItem();
			Ubicacion d = (Ubicacion) comboDestino.getSelectedItem();
			if (a == null || o == null || d == null) throw new IllegalArgumentException("Seleccione artículo, origen y destino.");
			admin.moverArticulo(a, o, d, (Integer) cantidad.getValue(), datos.getInventario().getExistencias());
			Util.info(this, "Artículo movido.");
			refrescar();
		} catch (RuntimeException ex) {
			Util.error(this, ex.getMessage());
		}
	}
}