package cemestre.modelo;

import java.util.List;
import java.util.Objects;

/** Un grupo de un curso, con sus bloques de horario. */
public final class Grupo {
    private final Curso curso;
    private final int idGrupo;
    private final String numeroGrupo;
    private final String tipo;
    private final List<String> profesores;
    private final List<BloqueHorario> bloques;

    public Grupo(Curso curso, int idGrupo, String numeroGrupo, String tipo,
                 List<String> profesores, List<BloqueHorario> bloques) {
        this.curso = Objects.requireNonNull(curso);
        this.idGrupo = idGrupo;
        this.numeroGrupo = Objects.requireNonNull(numeroGrupo);
        this.tipo = Objects.requireNonNull(tipo);
        this.profesores = List.copyOf(profesores);
        this.bloques = List.copyOf(bloques);
    }

    /** Clave unica del grupo entre etapas: curso + id_grupo. */
    public static String clave(String codigoCurso, int idGrupo) {
        return codigoCurso + "#" + idGrupo;
    }

    public String clave() {
        return clave(curso.getCodigo(), idGrupo);
    }

    public Curso getCurso() {
        return curso;
    }

    public int getIdGrupo() {
        return idGrupo;
    }

    public String getNumeroGrupo() {
        return numeroGrupo;
    }

    public String getTipo() {
        return tipo;
    }

    public List<String> getProfesores() {
        return profesores;
    }

    public List<BloqueHorario> getBloques() {
        return bloques;
    }

    @Override
    public String toString() {
        return curso.getCodigo() + " G" + numeroGrupo;
    }
}
