package controlador;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import criterios.CriterioOrden;
import modelo.Combinacion;

/* Esta clase guarda las combinaciones y el criterio de orden actual */
/* La interfaz solo habla con esta clase, no conoce nada de como funcionan los criterios */

public final class ListaCombinaciones {

    private final List<Combinacion> combinaciones;
    private CriterioOrden criterioActual;

    public ListaCombinaciones(List<Combinacion> combinaciones, CriterioOrden criterioInicial) {
        // copiar la lista de combinaciones original
        this.combinaciones = new ArrayList<>(combinaciones);   
        setCriterio(criterioInicial);
    }

    /** Cambia la estrategia de orden y reordena de inmediato. */
    public void setCriterio(CriterioOrden nuevo) {
        if (nuevo == null) {
            throw new IllegalArgumentException("El criterio no puede ser null");
        }
        this.criterioActual = nuevo;

        /*Ordenar las combinaciones brindando el criterio seleccionado por el usuario */
        Collections.sort(combinaciones, criterioActual);
    }

    public CriterioOrden getCriterio() {
        return criterioActual;
    }

    /** Todas las combinaciones, validas y rechazadas, en el orden del criterio actual */
    public List<Combinacion> getTodas() {
        return Collections.unmodifiableList(combinaciones);
    }

    /** Solo las que cumplen las reglas, en el orden del criterio actual */
    public List<Combinacion> getValidas() {
        List<Combinacion> validas = new ArrayList<>();
        for (Combinacion c : combinaciones) {
            if (c.cumple()) {
                validas.add(c);
            }
        }
        return validas;
    }

    /** Solo las rechazadas por Prolog, en el orden del criterio actual */
    public List<Combinacion> getRechazadas() {
        List<Combinacion> rechazadas = new ArrayList<>();
        for (Combinacion c : combinaciones) {
            if (!c.cumple()) {
                rechazadas.add(c);
            }
        }
        return rechazadas;
    }
}