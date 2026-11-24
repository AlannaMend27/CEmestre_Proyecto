package cemestre.modelo;

import java.util.List;
import java.util.Objects;

/** Un curso del plan de estudios (datos que vienen del catalogo de C). */
public final class Curso {
    private final String codigo;
    private final String nombre;
    private final int creditos;
    private final String area;
    private final List<String> carreras;

    public Curso(String codigo, String nombre, int creditos, String area, List<String> carreras) {
        this.codigo = Objects.requireNonNull(codigo);
        this.nombre = Objects.requireNonNull(nombre);
        this.creditos = creditos;
        this.area = Objects.requireNonNull(area);
        this.carreras = List.copyOf(carreras);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCreditos() {
        return creditos;
    }

    public String getArea() {
        return area;
    }

    public List<String> getCarreras() {
        return carreras;
    }

    @Override
    public String toString() {
        return codigo + " " + nombre;
    }
}
