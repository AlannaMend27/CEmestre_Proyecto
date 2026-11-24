package cemestre.modelo;

import java.util.Objects;

/** Un bloque de clase: un dia y un rango de horas, guardado en minutos desde medianoche. */
public final class BloqueHorario {
    private final Dia dia;
    private final int inicioMin;
    private final int finMin;

    public BloqueHorario(Dia dia, int inicioMin, int finMin) {
        if (inicioMin < 0 || finMin > 24 * 60 || inicioMin >= finMin) {
            throw new IllegalArgumentException("Rango de horas invalido: " + inicioMin + "-" + finMin);
        }
        this.dia = Objects.requireNonNull(dia);
        this.inicioMin = inicioMin;
        this.finMin = finMin;
    }

    public Dia getDia() {
        return dia;
    }

    public int getInicioMin() {
        return inicioMin;
    }

    public int getFinMin() {
        return finMin;
    }

    public int duracionMin() {
        return finMin - inicioMin;
    }

    public String inicioTexto() {
        return formatear(inicioMin);
    }

    public String finTexto() {
        return formatear(finMin);
    }

    private static String formatear(int minutos) {
        return String.format("%02d:%02d", minutos / 60, minutos % 60);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof BloqueHorario b
                && dia == b.dia && inicioMin == b.inicioMin && finMin == b.finMin;
    }

    @Override
    public int hashCode() {
        return Objects.hash(dia, inicioMin, finMin);
    }

    @Override
    public String toString() {
        return dia.etiqueta() + " " + inicioTexto() + "-" + finTexto();
    }
}
