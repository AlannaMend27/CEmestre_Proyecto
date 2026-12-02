import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import controlador.ListaCombinaciones;
import criterios.CriterioOrden;
import criterios.FabricaCriterios;
import criterios.HoraPromedioInicio;
import criterios.HorasNocturnas;
import criterios.MenosDias;
import criterios.MenosHuecos;
import modelo.BloqueHorario;
import modelo.Combinacion;
import modelo.Curso;
import modelo.Dia;
import modelo.Grupo;
import modelo.Razon;
import modelo.RazonBalance;
import modelo.SinRazon;

/**
 * Pruebas de los criterios de orden y de ListaCombinaciones, sin librerias externas.
 * Usan combinaciones armadas a mano, asi que no dependen de ArchivosEntrada/.
 * Se ejecutan con ./probar.sh
 */
public final class PruebasCriterios {
    private static int fallos = 0;
    private static int total = 0;

    interface Prueba {
        boolean correr() throws Exception;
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

    // ---- ayudas para armar datos de prueba ----

    /** Hora en minutos desde medianoche: h(7, 30) = 450. */
    static int h(int horas, int minutos) {
        return horas * 60 + minutos;
    }

    static BloqueHorario bloque(Dia dia, int inicio, int fin) {
        return new BloqueHorario(dia, inicio, fin);
    }

    /** Combinacion valida con un solo grupo que tiene los bloques dados. */
    static Combinacion valida(int id, BloqueHorario... bloques) {
        return armar(id, new SinRazon(), bloques);
    }

    /** Combinacion rechazada (por balance) con un solo grupo que tiene los bloques dados. */
    static Combinacion rechazada(int id, BloqueHorario... bloques) {
        return armar(id, new RazonBalance(List.of("Computadores")), bloques);
    }

    static Combinacion armar(int id, Razon razon, BloqueHorario... bloques) {
        Curso curso = new Curso("XX0000", "curso de prueba", 3, "Area", List.of("Computadores"));
        Grupo grupo = new Grupo(curso, 1, "1", "Presencial", List.of("Profe"), List.of(bloques));
        return new Combinacion(id, 3, List.of(grupo), razon);
    }

    /** Ordena una copia de la lista con el criterio y devuelve los ids en ese orden. */
    static List<Integer> ids(CriterioOrden criterio, Combinacion... combinaciones) {
        List<Combinacion> copia = new ArrayList<>(List.of(combinaciones));
        Collections.sort(copia, criterio);
        return idsDe(copia);
    }

    static List<Integer> idsDe(List<Combinacion> lista) {
        List<Integer> res = new ArrayList<>();
        for (Combinacion c : lista) {
            res.add(c.getId());
        }
        return res;
    }

    public static void main(String[] args) {
        // ---- MenosDias ----
        Combinacion dosDias = valida(1, bloque(Dia.LUNES, h(7, 30), h(9, 20)), bloque(Dia.MIERCOLES, h(7, 30), h(9, 20)));
        Combinacion tresDias = valida(2, bloque(Dia.LUNES, h(7, 30), h(9, 20)), bloque(Dia.MARTES, h(7, 30), h(9, 20)),
                bloque(Dia.MIERCOLES, h(7, 30), h(9, 20)));
        Combinacion unDiaDosBloques = valida(3, bloque(Dia.LUNES, h(7, 30), h(9, 20)), bloque(Dia.LUNES, h(13, 0), h(14, 50)));

        prueba("MenosDias: menos dias va primero", () ->
                ids(new MenosDias(), tresDias, dosDias).equals(List.of(1, 2)));
        prueba("MenosDias: dos bloques el mismo dia cuentan como un dia", () ->
                ids(new MenosDias(), dosDias, unDiaDosBloques).equals(List.of(3, 1)));

        // ---- MenosHuecos ----
        Combinacion hueco10 = valida(4, bloque(Dia.LUNES, h(7, 30), h(9, 20)), bloque(Dia.LUNES, h(9, 30), h(11, 20)));
        Combinacion hueco280 = valida(5, bloque(Dia.LUNES, h(7, 30), h(9, 20)), bloque(Dia.LUNES, h(14, 0), h(15, 50)));
        Combinacion sinHuecoPorDias = valida(6, bloque(Dia.LUNES, h(7, 30), h(9, 20)), bloque(Dia.MARTES, h(14, 0), h(15, 50)));

        prueba("MenosHuecos: menos minutos de espera va primero", () ->
                ids(new MenosHuecos(), hueco280, hueco10).equals(List.of(4, 5)));
        prueba("MenosHuecos: bloques de dias distintos no generan hueco", () ->
                ids(new MenosHuecos(), hueco10, sinHuecoPorDias).equals(List.of(6, 4)));

        // ---- HoraPromedioInicio ----
        Combinacion empieza730 = valida(7, bloque(Dia.LUNES, h(7, 30), h(9, 20)));
        Combinacion empieza930 = valida(8, bloque(Dia.LUNES, h(9, 30), h(11, 20)));
        // Solo cuenta la PRIMERA clase de cada dia: la de las 13:00 no sube el promedio.
        Combinacion madrugaYTarde = valida(9, bloque(Dia.LUNES, h(7, 30), h(9, 20)), bloque(Dia.LUNES, h(13, 0), h(14, 50)));
        Combinacion empieza800 = valida(10, bloque(Dia.LUNES, h(8, 0), h(9, 50)));

        prueba("HoraPromedioInicio: de menor a mayor", () ->
                ids(new HoraPromedioInicio(), empieza930, empieza730).equals(List.of(7, 8)));
        prueba("HoraPromedioInicio: solo cuenta la primera clase de cada dia", () ->
                ids(new HoraPromedioInicio(), empieza800, madrugaYTarde).equals(List.of(9, 10)));

        // ---- HorasNocturnas (limite fijo: 18:00) ----
        Combinacion sinNocturnas = valida(11, bloque(Dia.LUNES, h(15, 0), h(17, 50)));
        Combinacion terminaExacto18 = valida(12, bloque(Dia.LUNES, h(16, 0), h(18, 0)));
        Combinacion unDiaNocturno = valida(13, bloque(Dia.LUNES, h(17, 0), h(19, 0)));
        Combinacion dosDiasNocturnos = valida(14, bloque(Dia.LUNES, h(17, 0), h(19, 0)), bloque(Dia.MARTES, h(17, 0), h(19, 0)));
        Combinacion nocturna30 = valida(16, bloque(Dia.LUNES, h(17, 0), h(18, 30)));
        Combinacion nocturna120 = valida(15, bloque(Dia.LUNES, h(18, 0), h(20, 0)));

        prueba("HorasNocturnas: menos dias con clase tardia va primero", () ->
                ids(new HorasNocturnas(), dosDiasNocturnos, unDiaNocturno, sinNocturnas).equals(List.of(11, 13, 14)));
        prueba("HorasNocturnas: terminar justo a las 18:00 no es nocturna", () ->
                ids(new HorasNocturnas(), unDiaNocturno, terminaExacto18).equals(List.of(12, 13)));
        prueba("HorasNocturnas: con los mismos dias, gana quien pasa menos minutos de las 18:00", () ->
                ids(new HorasNocturnas(), nocturna120, nocturna30).equals(List.of(16, 15)));

        // ---- desempate y casos limite ----
        Combinacion copiaA = valida(21, bloque(Dia.LUNES, h(7, 30), h(9, 20)));
        Combinacion copiaB = valida(20, bloque(Dia.LUNES, h(7, 30), h(9, 20)));
        prueba("Empate total: desempata por id (menor primero) con los 4 criterios", () -> {
            for (CriterioOrden criterio : FabricaCriterios.criteriosDisponibles()) {
                if (!ids(criterio, copiaA, copiaB).equals(List.of(20, 21))) {
                    return false;
                }
            }
            return true;
        });
        Combinacion vacia1 = armar(30, new SinRazon());
        Combinacion vacia2 = armar(31, new SinRazon());
        prueba("Combinacion sin bloques: ningun criterio falla ni devuelve NaN", () -> {
            for (CriterioOrden criterio : FabricaCriterios.criteriosDisponibles()) {
                if (!ids(criterio, vacia2, vacia1).equals(List.of(30, 31))) {
                    return false;
                }
            }
            return true;
        });

        // ---- FabricaCriterios ----
        prueba("Fabrica: ofrece 4 criterios con nombre distinto y toString igual al nombre", () -> {
            List<CriterioOrden> criterios = FabricaCriterios.criteriosDisponibles();
            long distintos = criterios.stream().map(CriterioOrden::nombre).distinct().count();
            return criterios.size() == 4 && distintos == 4
                    && criterios.stream().allMatch(c -> !c.nombre().isBlank() && c.toString().equals(c.nombre()));
        });

        // ---- ListaCombinaciones ----
        List<Combinacion> originales = List.of(tresDias, rechazada(40, bloque(Dia.LUNES, h(7, 30), h(9, 20))), dosDias,
                rechazada(41, bloque(Dia.LUNES, h(7, 30), h(9, 20)), bloque(Dia.MARTES, h(7, 30), h(9, 20))));

        prueba("Lista: ordena al crearla con el criterio inicial", () -> {
            ListaCombinaciones lista = new ListaCombinaciones(originales, new MenosDias());
            // un dia: 40; dos dias: 1 y 41; tres dias: 2
            return idsDe(lista.getTodas()).equals(List.of(40, 1, 41, 2));
        });
        prueba("Lista: setCriterio reordena con la nueva estrategia", () -> {
            ListaCombinaciones lista = new ListaCombinaciones(originales, new MenosDias());
            lista.setCriterio(new HoraPromedioInicio());
            // promedio 450 para todas: empatan, asi que desempata por id
            return idsDe(lista.getTodas()).equals(List.of(1, 2, 40, 41)) && lista.getCriterio() instanceof HoraPromedioInicio;
        });
        prueba("Lista: validas y rechazadas se separan y conservan el orden", () -> {
            ListaCombinaciones lista = new ListaCombinaciones(originales, new MenosDias());
            return idsDe(lista.getValidas()).equals(List.of(1, 2))
                    && idsDe(lista.getRechazadas()).equals(List.of(40, 41));
        });
        prueba("Lista: no modifica la lista original", () -> {
            List<Combinacion> copia = new ArrayList<>(originales);
            new ListaCombinaciones(copia, new MenosDias());
            return copia.equals(originales);
        });
        prueba("Lista: criterio null lanza IllegalArgumentException", () -> {
            try {
                new ListaCombinaciones(originales, null);
                return false;
            } catch (IllegalArgumentException e) {
                return true;
            }
        });
        prueba("Lista: getTodas no se puede modificar desde afuera", () -> {
            ListaCombinaciones lista = new ListaCombinaciones(originales, new MenosDias());
            try {
                lista.getTodas().clear();
                return false;
            } catch (UnsupportedOperationException e) {
                return true;
            }
        });

        System.out.println();
        System.out.println((total - fallos) + " de " + total + " pruebas correctas");
        System.exit(fallos == 0 ? 0 : 1);
    }
}