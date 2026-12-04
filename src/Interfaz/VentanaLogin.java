package Interfaz;

import java.awt.*;
import javax.swing.*;
import Persistencia.DatosClub;
import Usuario.Autentication;
import Usuario.Usuario;

/** Pantalla de inicio de sesion. Usa Autentication igual que la consola. */
public class VentanaLogin extends JFrame {
	private final DatosClub datos;
	private final JTextField campoLogin = new JTextField(15);
	private final JPasswordField campoClave = new JPasswordField(15);
	private int intentos = 0;

	public VentanaLogin(DatosClub datos) {
		super("Club Deportivo Séneca - Iniciar sesión");
		this.datos = datos;
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		JPanel p = new JPanel(new GridBagLayout());
		GridBagConstraints c = new GridBagConstraints();
		c.insets = new Insets(6, 6, 6, 6);
		c.gridx = 0;
		c.gridy = 0;
		p.add(new JLabel("Login:"), c);
		c.gridx = 1;
		p.add(campoLogin, c);
		c.gridx = 0;
		c.gridy = 1;
		p.add(new JLabel("Contraseña:"), c);
		c.gridx = 1;
		p.add(campoClave, c);
		JButton entrar = new JButton("Entrar");
		c.gridx = 1;
		c.gridy = 2;
		p.add(entrar, c);
		entrar.addActionListener(e -> intentar());
		campoClave.addActionListener(e -> intentar());
		getRootPane().setDefaultButton(entrar);
		setContentPane(p);
		pack();
		setLocationRelativeTo(null);
	}

	private void intentar() {
		try {
			Usuario u = new Autentication().iniciarSesion(campoLogin.getText().trim(),
					new String(campoClave.getPassword()), datos.getUsuarios());
			new VentanaPrincipal(datos, u).setVisible(true);
			dispose();
		} catch (IllegalArgumentException | IllegalStateException ex) {
			intentos++;
			JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo entrar", JOptionPane.WARNING_MESSAGE);
			if (intentos >= 3)
				System.exit(0);
		}
	}
}