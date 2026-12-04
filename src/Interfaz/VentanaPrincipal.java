package Interfaz;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;
import Persistencia.DatosClub;
import Usuario.*;


 //Ventana principal: una pestaña por cada funcionalidad, segun el rol.
 //CADA INTEGRANTE reemplaza los "new PanelPendiente(...)" de SUS pestañas
 //por su propio panel (ver LEEME).
 
public class VentanaPrincipal extends JFrame {
	private final DatosClub datos;
	private final Usuario usuario;

	public VentanaPrincipal(DatosClub datos, Usuario usuario) {
		super("Club Deportivo Séneca - " + usuario.getNombre());
		this.datos = datos;
		this.usuario = usuario;
		setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				Aplicacion.guardar(VentanaPrincipal.this.datos);
				System.exit(0);
			}
		});
		JTabbedPane tabs = new JTabbedPane();
		if (usuario instanceof Administrador) {
			armarAdmin(tabs);
		} else if (usuario instanceof Socio) {
			armarSocio(tabs);
		} else if (usuario instanceof Empleado) {
			armarEmpleado(tabs);
		} else {
			armarExterno(tabs);
		}
		setContentPane(tabs);
		setSize(900, 600);
		setLocationRelativeTo(null);
	}

	//ADMINISTRADOR (usuario)
	private void armarAdmin(JTabbedPane t) {
		t.addTab("Turnos", new PanelAdminTurnos(datos, (Administrador) usuario));
		t.addTab("Sugerencias", new PanelAdminSugerencias(datos, (Administrador) usuario));
		t.addTab("Socios", new PanelAdminSocios(datos, (Administrador) usuario));
		t.addTab("Equipos", new PanelPendiente("Admin: equipos"));          // Fede
		t.addTab("Inventario", new PanelPendiente("Admin: inventario"));    // David
		t.addTab("Reportes", new PanelAdminReportes(datos, (Administrador) usuario));
		t.addTab("Torneos", new PanelPendiente("Admin: torneos"));          // Fede
		t.addTab("Gráficas", new PanelGraficas(datos));                       // ver LEEME
	}

	//SOCIO
	private void armarSocio(JTabbedPane t) {
		t.addTab("Perfil", new PanelSocioPerfil((Socio) usuario));
		t.addTab("Equipos", new PanelPendiente("Socio: equipos"));                  // Fede
		t.addTab("Deportes individuales", new PanelPendiente("Socio: ranking"));    // Fede
		t.addTab("Reservar", new PanelSocioReservar(datos, (Socio) usuario));
		t.addTab("Partido práctica", new PanelPendiente("Socio: partido práctica")); // Fede
		t.addTab("Torneos", new PanelPendiente("Socio: torneos y bono"));            // Fede
		t.addTab("Comprar", new PanelPendiente("Socio: compras"));                   // David
	}

	//EMPLEADO (entrenador / fisioterapeuta)
	private void armarEmpleado(JTabbedPane t) {
		t.addTab("Mi turno", new PanelEmpleadoTurno(datos, (Empleado) usuario));
		t.addTab("Comprar", new PanelPendiente("Empleado: compras"));        // David
		t.addTab("Torneos", new PanelPendiente("Empleado: torneos"));        // Fede
		if (usuario instanceof Entrenador) {
			t.addTab("Entrenamientos", new PanelPendiente("Entrenador: sesiones y asistencia"));
		}
	}

	//EXTERNO
	private void armarExterno(JTabbedPane t) {
		t.addTab("Torneos", new PanelPendiente("Externo: torneos"));
	}
}