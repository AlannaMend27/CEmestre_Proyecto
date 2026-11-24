package cemestre.modelo;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Cursos y grupos del catalogo de C, para buscar un grupo por curso + id_grupo. */
public final class Catalogo {
    private final Map<String, Curso> cursos = new LinkedHashMap<>();
    private final Map<String, Grupo> grupos = new LinkedHashMap<>();

    public void agregarCurso(Curso curso) {
        cursos.put(curso.getCodigo(), curso);
    }

    public void agregarGrupo(Grupo grupo) {
        grupos.put(grupo.clave(), grupo);
    }

    public Optional<Curso> buscarCurso(String codigo) {
        return Optional.ofNullable(cursos.get(codigo));
    }

    public Optional<Grupo> buscarGrupo(String codigoCurso, int idGrupo) {
        return Optional.ofNullable(grupos.get(Grupo.clave(codigoCurso, idGrupo)));
    }

    public int cantidadCursos() {
        return cursos.size();
    }

    public int cantidadGrupos() {
        return grupos.size();
    }
}
