package cemestre.carga;

import cemestre.json.JsonException;
import cemestre.json.LectorJson;
import cemestre.json.NodoJson;
import cemestre.modelo.BloqueHorario;
import cemestre.modelo.Catalogo;
import cemestre.modelo.Curso;
import cemestre.modelo.Dia;
import cemestre.modelo.Grupo;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Patron Adapter: convierte el catalogo_salida.json de C (cursos, grupos y textos
 * como "Martes - 7:30:10:20") en objetos del dominio.
 */
public final class AdaptadorCatalogoC {
    // "Dia - HH:MM:HH:MM" con minutos sin cero a la izquierda ("13:0:15:50")
    private static final Pattern BLOQUE =
            Pattern.compile("^\\s*(\\w+)\\s*-\\s*(\\d{1,2}):(\\d{1,2}):(\\d{1,2}):(\\d{1,2})\\s*$");

    public Catalogo cargar(Path ruta) throws IOException {
        NodoJson raiz = LectorJson.leerArchivo(ruta);
        Catalogo catalogo = new Catalogo();
        try {
            for (NodoJson nodoCurso : raiz.elementos()) {
                Curso curso = leerCurso(nodoCurso);
                catalogo.agregarCurso(curso);
                for (NodoJson nodoGrupo : nodoCurso.get("grupos").elementos()) {
                    catalogo.agregarGrupo(leerGrupo(curso, nodoGrupo));
                }
            }
        } catch (JsonException | IllegalArgumentException e) {
            throw new DatosInvalidosException("Catálogo inválido (" + ruta + "): " + e.getMessage());
        }
        return catalogo;
    }

    private Curso leerCurso(NodoJson n) {
        return new Curso(
                n.get("codigo").comoTexto(),
                n.get("nombre").comoTexto(),
                n.get("creditos").comoEntero(),
                n.get("area").comoTexto(),
                n.get("carreras").comoListaTextos());
    }

    private Grupo leerGrupo(Curso curso, NodoJson n) {
        List<BloqueHorario> bloques = new ArrayList<>();
        for (String texto : n.get("bloques_horario").comoListaTextos()) {
            bloques.add(leerBloque(texto));
        }
        return new Grupo(
                curso,
                n.get("id_grupo").comoEntero(),
                n.get("numero_grupo").comoTexto(),
                n.get("tipo_grupo").comoTexto(),
                n.get("profesores").comoListaTextos(),
                bloques);
    }

    /** Convierte "Martes - 7:30:10:20" en un BloqueHorario (martes, 450, 620). */
    static BloqueHorario leerBloque(String texto) {
        Matcher m = BLOQUE.matcher(texto);
        if (!m.matches()) {
            throw new IllegalArgumentException("Bloque de horario con formato desconocido: " + texto);
        }
        Dia dia = Dia.desdeTexto(m.group(1));
        int inicio = Integer.parseInt(m.group(2)) * 60 + Integer.parseInt(m.group(3));
        int fin = Integer.parseInt(m.group(4)) * 60 + Integer.parseInt(m.group(5));
        return new BloqueHorario(dia, inicio, fin);
    }
}
