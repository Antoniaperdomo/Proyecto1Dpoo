package Interfaz;

import java.awt.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import Persistencia.DatosClub;
import Tienda.*;
import Torneos.BonoDescuento;
import Usuario.Comprador;
import Usuario.Empleado;
import Usuario.Socio;
import Usuario.Usuario;

public class PanelComprar extends JPanel {
	private static final String TIENDA = "Tienda";
	private static final String CAFETERIA = "Cafetería";
	private static final String NINGUNO = "Ninguno";

	private final DatosClub datos;
	private final Usuario comprador;
	private final ArrayList<ItemVenta> carrito = new ArrayList<>();

	private final JComboBox<String> comboLugar = new JComboBox<>(new String[] { TIENDA, CAFETERIA });
	private final DefaultListModel<Producto> modeloProductos = new DefaultListModel<>();
	private final JList<Producto> listaProductos = new JList<>(modeloProductos);
	private final JSpinner cantidad = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
	private final DefaultTableModel tablaCarrito = new DefaultTableModel(
			new String[] { "Producto", "Cantidad", "Subtotal" }, 0) {
		@Override
		public boolean isCellEditable(int f, int c) {
			return false;
		}
	};
	private final JTable tabla = new JTable(tablaCarrito);
	private final JCheckBox chkCompartido = new JCheckBox("Tengo código de descuento de un empleado");
	private final JSpinner propina = new JSpinner(new SpinnerNumberModel(10.0, 0.0, 100.0, 1.0));
	private final JSpinner puntos = new JSpinner(new SpinnerNumberModel(0, 0, 0, 1));
	private final JComboBox<Object> comboBono = new JComboBox<>();
	private final JComboBox<Ubicacion> comboUbicacion = new JComboBox<>();
	private final JLabel lblPropina = new JLabel("Propina %:");
	private final JLabel lblUbicacion = new JLabel("Sale de:");
	private final JTextArea resumen = new JTextArea(8, 40);

	public PanelComprar(DatosClub datos, Usuario comprador) {
		this.datos = datos;
		this.comprador = comprador;
		setLayout(new BorderLayout(8, 8));
		setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

		JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT));
		norte.add(new JLabel("¿Dónde desea comprar?"));
		norte.add(comboLugar);
		add(norte, BorderLayout.NORTH);

		JPanel izq = new JPanel(new BorderLayout(4, 4));
		izq.setBorder(BorderFactory.createTitledBorder("Productos"));
		listaProductos.setCellRenderer(new DefaultListCellRenderer() {
			@Override
			public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
				super.getListCellRendererComponent(l, v, i, s, f);
				if (v instanceof Producto) {
					Producto p = (Producto) v;
					setText(p.getNombre() + " - $" + String.format("%.0f", p.getPrecio()));
				}
				return this;
			}
		});
		izq.add(new JScrollPane(listaProductos), BorderLayout.CENTER);
		JPanel agregar = new JPanel(new FlowLayout(FlowLayout.LEFT));
		agregar.add(new JLabel("Cantidad:"));
		agregar.add(cantidad);
		JButton btnAgregar = new JButton("Agregar al carrito");
		btnAgregar.addActionListener(e -> agregar());
		agregar.add(btnAgregar);
		izq.add(agregar, BorderLayout.SOUTH);

		JPanel der = new JPanel(new BorderLayout(4, 4));
		der.setBorder(BorderFactory.createTitledBorder("Carrito"));
		der.add(new JScrollPane(tabla), BorderLayout.CENTER);
		JButton btnQuitar = new JButton("Quitar seleccionado");
		btnQuitar.addActionListener(e -> quitar());
		der.add(btnQuitar, BorderLayout.SOUTH);

		JPanel centro = new JPanel(new GridLayout(1, 2, 8, 8));
		centro.add(izq);
		centro.add(der);
		add(centro, BorderLayout.CENTER);

		JPanel opciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
		if (!(comprador instanceof Empleado)) opciones.add(chkCompartido);
		opciones.add(lblPropina); opciones.add(propina);
		opciones.add(new JLabel("Puntos a redimir:")); opciones.add(puntos);
		if (comprador instanceof Socio) {
			opciones.add(new JLabel("Bono:")); opciones.add(comboBono);
		}
		opciones.add(lblUbicacion); opciones.add(comboUbicacion);
		for (Ubicacion u : datos.getUbicaciones()) comboUbicacion.addItem(u);
		comboUbicacion.setRenderer(new DefaultListCellRenderer() {
			@Override
			public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
				super.getListCellRendererComponent(l, v, i, s, f);
				if (v instanceof Ubicacion) setText(((Ubicacion) v).getNombre());
				return this;
			}
		});

		resumen.setEditable(false);
		resumen.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
		JButton btnResumen = new JButton("Ver resumen");
		JButton btnConfirmar = new JButton("Confirmar compra");
		btnResumen.addActionListener(e -> verResumen());
		btnConfirmar.addActionListener(e -> confirmar());
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		botones.add(btnResumen); botones.add(btnConfirmar);

		JPanel sur = new JPanel(new BorderLayout(4, 4));
		sur.add(opciones, BorderLayout.NORTH);
		sur.add(new JScrollPane(resumen), BorderLayout.CENTER);
		sur.add(botones, BorderLayout.SOUTH);
		add(sur, BorderLayout.SOUTH);

		comboLugar.addActionListener(e -> cambiarLugar());
		cargarProductos();
		actualizarPuntosYBonos();
		actualizarVisibilidad();
	}

	private boolean esTienda() {
		return TIENDA.equals(comboLugar.getSelectedItem());
	}

	private void cambiarLugar() {
		carrito.clear();
		tablaCarrito.setRowCount(0);
		resumen.setText("");
		cargarProductos();
		actualizarVisibilidad();
	}

	private void cargarProductos() {
		modeloProductos.clear();
		for (Producto p : datos.getProductos()) {
			boolean sirve = esTienda() ? (p instanceof Articulo) : (p instanceof ProductoCafeteria);
			if (sirve) modeloProductos.addElement(p);
		}
	}

	private void actualizarVisibilidad() {
		boolean t = esTienda();
		lblPropina.setVisible(!t);
		propina.setVisible(!t);
		lblUbicacion.setVisible(t);
		comboUbicacion.setVisible(t);
	}

	private void actualizarPuntosYBonos() {
		int disp = ((Comprador) comprador).getPuntosFidelidad();
		SpinnerNumberModel m = (SpinnerNumberModel) puntos.getModel();
		m.setValue(0);
		m.setMaximum(disp);
		comboBono.removeAllItems();
		comboBono.addItem(NINGUNO);
		if (comprador instanceof Socio) {
			for (BonoDescuento b : ((Socio) comprador).getBonosDisponibles()) comboBono.addItem(b);
		}
	}

	private void agregar() {
		Producto p = listaProductos.getSelectedValue();
		if (p == null) {
			Util.error(this, "Seleccione un producto.");
			return;
		}
		ItemVenta item = new ItemVenta(p, (Integer) cantidad.getValue());
		carrito.add(item);
		tablaCarrito.addRow(new Object[] { p.getNombre(), item.getCantidad(), item.getSubtotal() });
	}

	private void quitar() {
		int f = tabla.getSelectedRow();
		if (f < 0) {
			Util.error(this, "Seleccione una fila del carrito.");
			return;
		}
		carrito.remove(f);
		tablaCarrito.removeRow(f);
	}

	private Venta construirVenta() {
		if (carrito.isEmpty()) throw new IllegalArgumentException("El carrito está vacío.");
		int descuento = CodigoDescuento.calcularPorcentaje((Comprador) comprador, chkCompartido.isSelected());
		ArrayList<ItemVenta> items = new ArrayList<>(carrito);
		Venta v;
		if (esTienda()) {
			v = new VentaTienda(new Date(), comprador, items, descuento);
		} else {
			v = new VentaCafeteria(new Date(), comprador, items, descuento, (Double) propina.getValue());
		}
		int p = (Integer) puntos.getValue();
		if (p > 0) v.redimirPuntos(p);
		Object bono = comboBono.getSelectedItem();
		if (bono instanceof BonoDescuento) v.aplicarBono((BonoDescuento) bono);
		return v;
	}

	private String textoResumen(Venta v) {
		StringBuilder sb = new StringBuilder();
		for (ItemVenta i : v.getItems()) {
			sb.append(i.getCantidad()).append(" x ").append(i.getProducto().getNombre()).append(" = $")
					.append(String.format("%.2f", i.getSubtotal())).append("\n");
		}
		sb.append("--------------------------\n");
		for (Map.Entry<String, Double> r : v.getRubros().entrySet()) {
			sb.append(r.getKey()).append(": $").append(String.format("%.2f", r.getValue())).append("\n");
		}
		sb.append("Puntos que ganará: ").append(v.calcularPuntos()).append("\n");
		if (v instanceof VentaCafeteria) {
			String al = ((VentaCafeteria) v).getAdvertenciaAlergenos();
			if (!al.isEmpty()) sb.append("\n").append(al).append("\n");
		}
		return sb.toString();
	}

	private void verResumen() {
		try {
			resumen.setText(textoResumen(construirVenta()));
			resumen.setCaretPosition(0);
		} catch (RuntimeException ex) {
			Util.error(this, ex.getMessage());
		}
	}

	private void confirmar() {
		try {
			Venta v = construirVenta();
			resumen.setText(textoResumen(v));
			if (!Util.confirmar(this, "¿Confirmar la compra?")) return;
			if (esTienda()) {
				Ubicacion u = (Ubicacion) comboUbicacion.getSelectedItem();
				if (u == null) throw new IllegalArgumentException("No hay ubicaciones.");
				((VentaTienda) v).confirmar(datos.getInventario().getExistencias(), u);
			} else {
				((VentaCafeteria) v).confirmar();
			}
			datos.getRegistroVentas().registrar(v);
			Util.info(this, "Compra confirmada. Puntos actuales: " + ((Comprador) comprador).getPuntosFidelidad());
			carrito.clear();
			tablaCarrito.setRowCount(0);
			resumen.setText("");
			actualizarPuntosYBonos();
		} catch (RuntimeException ex) {
			Util.error(this, ex.getMessage());
		}
	}
}