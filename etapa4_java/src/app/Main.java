package cemestre.app;

import cemestre.carga.AdaptadorCatalogoC;
import cemestre.carga.AdaptadorResultadosProlog;
import cemestre.carga.DatosInvalidosException;
import cemestre.carga.FuenteCombinaciones;
import cemestre.json.JsonException;
import cemestre.modelo.BloqueHorario;
import cemestre.modelo.Catalogo;
import cemestre.modelo.Combinacion;
import cemestre.modelo.Grupo;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Punto de entrada. Uso: java -jar cemestre.jar [resultados.json] [catalogo.json]
 * Por ahora solo carga los datos y muestra un resumen en consola; la interfaz
 * grafica se agrega sobre esta misma carga.
 */
public final class Main {
    private static final String RESULTADOS_DEFECTO = "ArchivosEntrada/resultados.json";
    private static final String CATALOGO_DEFECTO = "ArchivosEntrada/catalogo_salida.json";

    private Main() {
    }

    public static void main(String[] args) {
        if (args.length != 0 && args.length != 2) {
            System.err.println("Uso: java -jar cemestre.jar [<resultados.json> <catalogo_salida.json>]");
            System.exit(1);
        }
        Path resultados = Path.of(args.length == 2 ? args[0] : RESULTADOS_DEFECTO);
        Path catalogo = Path.of(args.length == 2 ? args[1] : CATALOGO_DEFECTO);
        for (Path p : List.of(resultados, catalogo)) {
            if (!Files.isRegularFile(p)) {
                System.err.println("No existe el archivo: " + p);
                System.exit(1);
            }
        }
        try {
            Catalogo cat = new AdaptadorCatalogoC().cargar(catalogo);
            FuenteCombinaciones fuente = new AdaptadorResultadosProlog(resultados, cat);
            mostrarResumen(fuente.cargar(), cat);
        } catch (IOException | JsonException | DatosInvalidosException e) {
            System.err.println("Error al cargar los datos: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void mostrarResumen(List<Combinacion> combinaciones, Catalogo cat) {
        long validas = combinaciones.stream().filter(Combinacion::cumple).count();
        System.out.println("Catálogo: " + cat.cantidadCursos() + " cursos, " + cat.cantidadGrupos() + " grupos");
        System.out.println("Combinaciones: " + combinaciones.size()
                + " (válidas: " + validas + ", rechazadas: " + (combinaciones.size() - validas) + ")");
        if (combinaciones.isEmpty()) {
            return;
        }
        Combinacion ejemplo = combinaciones.stream().filter(c -> !c.cumple()).findFirst()
                .orElse(combinaciones.get(0));
        System.out.println();
        System.out.println(ejemplo);
        List<Entrada> entradas = new ArrayList<>();
        for (Grupo g : ejemplo.getGrupos()) {
            for (BloqueHorario b : g.getBloques()) {
                entradas.add(new Entrada(g, b));
            }
        }
        entradas.sort(Comparator.comparing((Entrada e) -> e.bloque.getDia())
                .thenComparingInt(e -> e.bloque.getInicioMin()));
        for (Entrada e : entradas) {
            System.out.printf("  %-10s %s-%s  %s G%s  %s%n", e.bloque.getDia().etiqueta(),
                    e.bloque.inicioTexto(), e.bloque.finTexto(), e.grupo.getCurso().getCodigo(),
                    e.grupo.getNumeroGrupo(), e.grupo.getCurso().getNombre());
        }
    }

    private record Entrada(Grupo grupo, BloqueHorario bloque) {
    }
}
