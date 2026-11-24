package cemestre;

import cemestre.carga.AdaptadorCatalogoC;
import cemestre.carga.AdaptadorResultadosProlog;
import cemestre.carga.DatosInvalidosException;
import cemestre.carga.FabricaRazon;
import cemestre.json.JsonException;
import cemestre.json.LectorJson;
import cemestre.json.NodoJson;
import cemestre.modelo.BloqueHorario;
import cemestre.modelo.Catalogo;
import cemestre.modelo.Combinacion;
import cemestre.modelo.Dia;
import cemestre.modelo.Grupo;
import cemestre.modelo.Razon;
import cemestre.modelo.RazonArea;
import cemestre.modelo.RazonBalance;
import cemestre.modelo.RazonIncompatibilidad;
import cemestre.modelo.SinRazon;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Supplier;

/**
 * Pruebas de la carga y del modelo, sin librerias externas. Se ejecutan desde la
 * raiz del proyecto con ./probar.sh (usan los archivos reales de ArchivosEntrada/).
 */
public final class PruebasCarga {
    private static int fallos = 0;
    private static int total = 0;

    interface Prueba {
        boolean correr() throws Exception;
    }

    interface Accion {
        void correr() throws Exception;
    }

    static void prueba(String nombre, Prueba p) {
        total++;
        boolean ok;
        try {
            ok = p.correr();
        } catch (Exception e) {
            ok = false;
        }
        if (!ok) {
            fallos++;
        }
        System.out.println((ok ? "OK     " : "FALLO  ") + nombre);
    }

    static boolean lanza(Class<? extends Throwable> tipo, Accion p) {
        try {
            p.correr();
            return false;
        } catch (Throwable t) {
            return tipo.isInstance(t);
        }
    }

    public static void main(String[] args) throws Exception {
        Path rutaCatalogo = Path.of("ArchivosEntrada/catalogo_salida.json");
        Path rutaResultados = Path.of("ArchivosEntrada/resultados.json");

        // lector JSON
        prueba("JSON: objeto, lista, numeros, booleano y null", () -> {
            NodoJson n = LectorJson.parsear("{\"a\": [1, 2.5, -3], \"b\": true, \"c\": null, \"d\": {}}");
            return n.get("a").elementos().size() == 3
                    && n.get("a").elementos().get(0).comoEntero() == 1
                    && n.get("b").comoBooleano() && n.get("c").esNulo() && n.tiene("d") && !n.tiene("z");
        });
        prueba("JSON: tildes, escapes y tabuladores", () -> {
            NodoJson n = LectorJson.parsear("{\t\"t\":\t\"Matemática \\\"x\\\" \\u00f1\"\n}");
            return n.get("t").comoTexto().equals("Matemática \"x\" ñ");
        });
        prueba("JSON: texto mal formado lanza JsonException",
                () -> lanza(JsonException.class, () -> LectorJson.parsear("{\"a\": ")));
        prueba("JSON: campo que falta lanza JsonException",
                () -> lanza(JsonException.class, () -> LectorJson.parsear("{}").get("x")));

        // modelo
        prueba("Dia acepta 'Miercoles' sin tilde", () -> Dia.desdeTexto("Miercoles") == Dia.MIERCOLES);
        prueba("Dia desconocido lanza excepcion", () -> lanza(IllegalArgumentException.class, () -> Dia.desdeTexto("Domingo")));
        prueba("BloqueHorario: formato y duracion", () -> {
            BloqueHorario b = new BloqueHorario(Dia.MARTES, 450, 620);
            return b.inicioTexto().equals("07:30") && b.finTexto().equals("10:20") && b.duracionMin() == 170;
        });
        prueba("BloqueHorario: inicio >= fin lanza excepcion",
                () -> lanza(IllegalArgumentException.class, () -> new BloqueHorario(Dia.LUNES, 600, 600)));

        // catalogo de C
        Catalogo catalogo = new AdaptadorCatalogoC().cargar(rutaCatalogo);
        prueba("Catalogo: 51 cursos y 409 grupos", () -> catalogo.cantidadCursos() == 51 && catalogo.cantidadGrupos() == 409);
        prueba("Catalogo: bloque '17:0:18:50' se lee como 17:00-18:50", () -> {
            Grupo g = catalogo.buscarGrupo("CE1103", 1).orElseThrow();
            return g.getBloques().size() == 2
                    && g.getBloques().get(0).equals(new BloqueHorario(Dia.MIERCOLES, 17 * 60, 18 * 60 + 50));
        });
        prueba("Catalogo: curso sin grupos (CI0205) se carga", () ->
                catalogo.buscarCurso("CI0205").isPresent() && catalogo.buscarGrupo("CI0205", 1).isEmpty());
        prueba("Catalogo: grupo inexistente da Optional vacio", () -> catalogo.buscarGrupo("XX0000", 1).isEmpty());

        // resultados de Prolog
        List<Combinacion> combinaciones = new AdaptadorResultadosProlog(rutaResultados, catalogo).cargar();
        prueba("Resultados: 69 combinaciones (28 validas, 41 rechazadas)", () ->
                combinaciones.size() == 69
                        && combinaciones.stream().filter(Combinacion::cumple).count() == 28);
        Combinacion c13 = combinaciones.stream().filter(c -> c.getId() == 13).findFirst().orElseThrow();
        prueba("Combinacion 13: rechazada por balance de Computadores", () ->
                !c13.cumple() && c13.getRazon() instanceof RazonBalance rb && rb.carrera().equals("Computadores"));
        prueba("Combinacion 13: 3 grupos con nombre y 11 creditos", () ->
                c13.getGrupos().size() == 3 && c13.getCreditosTotales() == 11
                        && c13.getGrupos().stream().anyMatch(g -> g.getCurso().getNombre().startsWith("algoritmos")));
        prueba("Combinacion 13: 6 bloques de horario", () -> c13.bloques().size() == 6);
        prueba("Combinaciones validas tienen SinRazon", () ->
                combinaciones.stream().filter(Combinacion::cumple).allMatch(c -> c.getRazon() instanceof SinRazon));
        prueba("Polimorfismo: toda razon se describe y las validas no son violacion", () ->
                combinaciones.stream().allMatch(c -> !c.getRazon().describir().isBlank()
                        && c.getRazon().esViolacion() == !c.cumple()));

        // fabrica
        prueba("Fabrica: crea la subclase segun la regla", () ->
                FabricaRazon.crear("balance", List.of("Computadores")) instanceof RazonBalance
                        && FabricaRazon.crear("area", List.of("Matemática")) instanceof RazonArea
                        && FabricaRazon.crear("incompatibilidad", List.of("SE1100", "SE1400")) instanceof RazonIncompatibilidad);
        prueba("Fabrica: regla desconocida lanza excepcion",
                () -> lanza(DatosInvalidosException.class, () -> FabricaRazon.crear("otra", List.of("x"))));
        prueba("Fabrica: incompatibilidad exige 2 elementos",
                () -> lanza(DatosInvalidosException.class, () -> FabricaRazon.crear("incompatibilidad", List.of("SE1100"))));
        prueba("RazonIncompatibilidad redacta ambos cursos", () -> {
            Razon r = FabricaRazon.crear("incompatibilidad", List.of("SE1100", "SE1400"));
            return r.describir().contains("SE1100") && r.describir().contains("SE1400");
        });

        // consistencia entre archivos
        prueba("Catalogo vacio: los resultados lanzan DatosInvalidosException", () ->
                lanza(DatosInvalidosException.class,
                        () -> new AdaptadorResultadosProlog(rutaResultados, new Catalogo()).cargar()));

        System.out.println();
        System.out.println((total - fallos) + " de " + total + " pruebas correctas");
        System.exit(fallos == 0 ? 0 : 1);
    }
}
