package graficas;

import java.awt.Color;

public class Colores {
	private static final Color[] PALETA = { new Color(0x2E86AB), new Color(0xE4572E), new Color(0x76B041),
			new Color(0xF2A541), new Color(0x8E5572), new Color(0x4D9078), new Color(0x7D7D7D) };

	public static Color de(int i) {
		return PALETA[i % PALETA.length];
	}

}
