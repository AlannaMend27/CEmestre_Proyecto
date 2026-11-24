package cemestre.modelo;

import java.text.Normalizer;

/** Dias de la semana en que hay lecciones. */
public enum Dia {
    LUNES("Lunes"),
    MARTES("Martes"),
    MIERCOLES("Miércoles"),
    JUEVES("Jueves"),
    VIERNES("Viernes"),
    SABADO("Sábado");

    private final String etiqueta;

    Dia(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String etiqueta() {
        return etiqueta;
    }

    /** Acepta el texto con o sin tilde y en cualquier combinacion de mayusculas ("Miercoles"). */
    public static Dia desdeTexto(String texto) {
        String buscado = normalizar(texto);
        for (Dia d : values()) {
            if (normalizar(d.name()).equals(buscado)) {
                return d;
            }
        }
        throw new IllegalArgumentException("Dia desconocido: " + texto);
    }

    private static String normalizar(String s) {
        return Normalizer.normalize(s.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase();
    }
}
