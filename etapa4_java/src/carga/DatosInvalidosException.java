package cemestre.carga;

/** Los archivos de entrada no son consistentes entre si (por ejemplo, un grupo que no esta en el catalogo). */
public class DatosInvalidosException extends RuntimeException {
    public DatosInvalidosException(String mensaje) {
        super(mensaje);
    }
}
