package cemestre.carga;

import cemestre.json.JsonException;
import cemestre.json.LectorJson;
import cemestre.json.NodoJson;
import cemestre.modelo.Catalogo;
import cemestre.modelo.Combinacion;
import cemestre.modelo.Grupo;
import cemestre.modelo.Razon;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Patron Adapter: convierte el resultados.json de Prolog en objetos Combinacion.
 * Prolog solo entrega curso + grupo + veredicto, asi que los nombres y horarios
 * se completan con el catalogo de C.
 */
public final class AdaptadorResultadosProlog implements FuenteCombinaciones {
    private final Path ruta;
    private final Catalogo catalogo;

    public AdaptadorResultadosProlog(Path ruta, Catalogo catalogo) {
        this.ruta = ruta;
        this.catalogo = catalogo;
    }

    @Override
    public List<Combinacion> cargar() throws IOException {
        NodoJson raiz = LectorJson.leerArchivo(ruta);
        List<Combinacion> combinaciones = new ArrayList<>();
        try {
            for (NodoJson n : raiz.get("combinaciones").elementos()) {
                combinaciones.add(leerCombinacion(n));
            }
        } catch (JsonException e) {
            throw new DatosInvalidosException("Resultados inválidos (" + ruta + "): " + e.getMessage());
        }
        return combinaciones;
    }

    private Combinacion leerCombinacion(NodoJson n) {
        int id = n.get("id").comoEntero();
        List<Grupo> grupos = new ArrayList<>();
        for (NodoJson sel : n.get("selecciones").elementos()) {
            grupos.add(buscarGrupo(id, sel));
        }
        Razon razon = leerRazon(id, n.get("cumple").comoBooleano(), n.get("razon"));
        return new Combinacion(id, n.get("creditos_totales").comoEntero(), grupos, razon);
    }

    private Grupo buscarGrupo(int idCombinacion, NodoJson sel) {
        String curso = sel.get("curso").comoTexto();
        int idGrupo = sel.get("id_grupo").comoEntero();
        String numero = sel.get("numero_grupo").comoTexto();
        Grupo grupo = catalogo.buscarGrupo(curso, idGrupo).orElseThrow(() ->
                new DatosInvalidosException("Combinación " + idCombinacion + ": el grupo " + curso
                        + " (id_grupo " + idGrupo + ") no existe en el catálogo"));
        if (!grupo.getNumeroGrupo().equals(numero)) {
            throw new DatosInvalidosException("Combinación " + idCombinacion + ": " + curso + " id_grupo "
                    + idGrupo + " es el grupo " + grupo.getNumeroGrupo() + " en el catálogo, no el " + numero);
        }
        return grupo;
    }

    private Razon leerRazon(int idCombinacion, boolean cumple, NodoJson nodo) {
        if (cumple) {
            if (!nodo.esNulo()) {
                throw new DatosInvalidosException("Combinación " + idCombinacion + ": cumple pero trae razón");
            }
            return FabricaRazon.sinRazon();
        }
        if (nodo.esNulo()) {
            throw new DatosInvalidosException("Combinación " + idCombinacion + ": está rechazada y no trae razón");
        }
        return FabricaRazon.crear(nodo.get("regla").comoTexto(), nodo.get("detalle").comoListaTextos());
    }
}
