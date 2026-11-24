package cemestre.json;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Envoltorio de un valor JSON ya leido: objeto, lista, texto, numero, booleano o null. */
public final class NodoJson {
    private final Object valor;

    NodoJson(Object valor) {
        this.valor = valor;
    }

    public boolean esNulo() {
        return valor == null;
    }

    public boolean tiene(String clave) {
        return valor instanceof Map<?, ?> m && m.containsKey(clave);
    }

    /** Campo de un objeto JSON. Falla si el nodo no es objeto o falta el campo. */
    public NodoJson get(String clave) {
        if (!(valor instanceof Map<?, ?> m)) {
            throw new JsonException("Se esperaba un objeto al buscar el campo '" + clave + "'");
        }
        if (!m.containsKey(clave)) {
            throw new JsonException("Falta el campo '" + clave + "'");
        }
        return new NodoJson(m.get(clave));
    }

    public List<NodoJson> elementos() {
        if (!(valor instanceof List<?> lista)) {
            throw new JsonException("Se esperaba una lista");
        }
        List<NodoJson> res = new ArrayList<>();
        for (Object o : lista) {
            res.add(new NodoJson(o));
        }
        return res;
    }

    public String comoTexto() {
        if (!(valor instanceof String s)) {
            throw new JsonException("Se esperaba un texto");
        }
        return s;
    }

    public int comoEntero() {
        if (valor instanceof Long l) {
            return Math.toIntExact(l);
        }
        if (valor instanceof Double d && d == Math.rint(d)) {
            return d.intValue();
        }
        throw new JsonException("Se esperaba un numero entero");
    }

    public boolean comoBooleano() {
        if (!(valor instanceof Boolean b)) {
            throw new JsonException("Se esperaba un booleano");
        }
        return b;
    }

    public List<String> comoListaTextos() {
        List<String> res = new ArrayList<>();
        for (NodoJson n : elementos()) {
            res.add(n.comoTexto());
        }
        return res;
    }
}
