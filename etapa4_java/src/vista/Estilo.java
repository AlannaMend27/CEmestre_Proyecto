package vista;

import java.awt.Color;
import java.awt.Font;

/** Colores y fuentes de toda la interfaz, en un solo lugar para que se vea uniforme. */
final class Estilo {
    static final Color FONDO = new Color(0xF4F6FA);
    static final Color BORDE = new Color(0xE1E5EE);
    static final Color TEXTO = new Color(0x263238);
    static final Color TEXTO_SUAVE = new Color(0x78909C);
    static final Color VERDE = new Color(0x2E9E6B);
    static final Color ROJO = new Color(0xD64545);
    static final Color SELECCION = new Color(0xE8EEFC);

    static final Font TITULO = new Font("Segoe UI", Font.BOLD, 20);
    static final Font SUBTITULO = new Font("Segoe UI", Font.BOLD, 14);
    static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    static final Font PEQUENA = new Font("Segoe UI", Font.PLAIN, 12);

    /** Colores suaves para distinguir un curso de otro dentro del horario. */
    private static final Color[] PALETA = {
        new Color(0xBBDEFB), new Color(0xC8E6C9), new Color(0xFFE0B2), new Color(0xE1BEE7),
        new Color(0xFFCDD2), new Color(0xB2EBF2), new Color(0xFFF9C4), new Color(0xD7CCC8)
    };

    private Estilo() {
    }

    static Color colorDelCurso(int indice) {
        return PALETA[indice % PALETA.length];
    }
}