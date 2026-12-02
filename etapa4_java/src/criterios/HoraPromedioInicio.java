package criterios;
import modelo.BloqueHorario;
import modelo.Combinacion;
import modelo.Dia;

/** criterio que busca las combinaciones donde la primera clase de cada dia empieza mas tarde en promedio */
public final class HoraPromedioInicio extends CriterioPorMetrica {

    @Override
    public String nombre() {
        return "Hora promedio de inicio (menor a mayor)";
    }

    /** Promedio, en minutos desde medianoche, de la hora de la primera clase de cada dia. */
    @Override
    protected double metrica(Combinacion c) {
        int sumaInicios = 0;
        int diasConClase = 0;

        for (Dia dia : Dia.values()) {
            int primerInicio = Integer.MAX_VALUE;
            boolean hayClase = false;

            for (BloqueHorario b : c.bloques()) {
                if (b.getDia() == dia) {
                    hayClase = true;
                    if (b.getInicioMin() < primerInicio) {
                        primerInicio = b.getInicioMin();
                    }
                }
            }

            if (hayClase) {
                sumaInicios += primerInicio;
                diasConClase++;
            }
        }

        if (diasConClase == 0) {
            return 0;  
        }

        /*calcular promedio de horas de entrada a la universidad */
        
        double promedio = (double) sumaInicios/diasConClase;
        return promedio;
    }
}