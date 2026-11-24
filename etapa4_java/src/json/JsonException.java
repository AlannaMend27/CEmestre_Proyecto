package cemestre.json;

/** Error al leer o interpretar un JSON. */
public class JsonException extends RuntimeException {
    public JsonException(String mensaje) {
        super(mensaje);
    }
}
