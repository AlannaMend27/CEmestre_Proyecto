package cemestre.json;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lector de JSON sin dependencias externas (asi el .jar corre con java -jar sin
 * librerias). Solo lo usan los adaptadores de carga; el resto del sistema
 * trabaja con el modelo de dominio.
 */
public final class LectorJson {
    private final String texto;
    private int pos;

    private LectorJson(String texto) {
        this.texto = texto;
    }

    public static NodoJson leerArchivo(Path ruta) throws IOException {
        return parsear(Files.readString(ruta, StandardCharsets.UTF_8));
    }

    public static NodoJson parsear(String texto) {
        if (texto.startsWith("\uFEFF")) {
            texto = texto.substring(1);
        }
        LectorJson lector = new LectorJson(texto);
        Object valor = lector.leerValor();
        lector.saltarEspacios();
        if (lector.pos < texto.length()) {
            throw lector.error("Texto sobrante despues del JSON");
        }
        return new NodoJson(valor);
    }

    private Object leerValor() {
        saltarEspacios();
        if (pos >= texto.length()) {
            throw error("Fin inesperado del JSON");
        }
        char c = texto.charAt(pos);
        switch (c) {
            case '{': return leerObjeto();
            case '[': return leerLista();
            case '"': return leerTexto();
            case 't': return leerLiteral("true", Boolean.TRUE);
            case 'f': return leerLiteral("false", Boolean.FALSE);
            case 'n': return leerLiteral("null", null);
            default: return leerNumero();
        }
    }

    private Map<String, Object> leerObjeto() {
        Map<String, Object> mapa = new LinkedHashMap<>();
        pos++; // {
        saltarEspacios();
        if (actual() == '}') {
            pos++;
            return mapa;
        }
        while (true) {
            saltarEspacios();
            if (actual() != '"') {
                throw error("Se esperaba el nombre de un campo");
            }
            String clave = leerTexto();
            saltarEspacios();
            esperar(':');
            mapa.put(clave, leerValor());
            saltarEspacios();
            if (actual() == ',') {
                pos++;
            } else if (actual() == '}') {
                pos++;
                return mapa;
            } else {
                throw error("Se esperaba ',' o '}'");
            }
        }
    }

    private List<Object> leerLista() {
        List<Object> lista = new ArrayList<>();
        pos++; // [
        saltarEspacios();
        if (actual() == ']') {
            pos++;
            return lista;
        }
        while (true) {
            lista.add(leerValor());
            saltarEspacios();
            if (actual() == ',') {
                pos++;
            } else if (actual() == ']') {
                pos++;
                return lista;
            } else {
                throw error("Se esperaba ',' o ']'");
            }
        }
    }

    private String leerTexto() {
        pos++; // comilla inicial
        StringBuilder sb = new StringBuilder();
        while (true) {
            if (pos >= texto.length()) {
                throw error("Texto sin cerrar");
            }
            char c = texto.charAt(pos++);
            if (c == '"') {
                return sb.toString();
            }
            if (c != '\\') {
                sb.append(c);
                continue;
            }
            if (pos >= texto.length()) {
                throw error("Escape incompleto");
            }
            char e = texto.charAt(pos++);
            switch (e) {
                case '"': sb.append('"'); break;
                case '\\': sb.append('\\'); break;
                case '/': sb.append('/'); break;
                case 'b': sb.append('\b'); break;
                case 'f': sb.append('\f'); break;
                case 'n': sb.append('\n'); break;
                case 'r': sb.append('\r'); break;
                case 't': sb.append('\t'); break;
                case 'u':
                    if (pos + 4 > texto.length()) {
                        throw error("Escape \\u incompleto");
                    }
                    try {
                        sb.append((char) Integer.parseInt(texto.substring(pos, pos + 4), 16));
                    } catch (NumberFormatException ex) {
                        throw error("Escape \\u invalido");
                    }
                    pos += 4;
                    break;
                default:
                    throw error("Escape desconocido: \\" + e);
            }
        }
    }

    private Object leerNumero() {
        int inicio = pos;
        while (pos < texto.length() && "+-0123456789.eE".indexOf(texto.charAt(pos)) >= 0) {
            pos++;
        }
        if (inicio == pos) {
            throw error("Valor JSON no reconocido");
        }
        String t = texto.substring(inicio, pos);
        try {
            if (t.contains(".") || t.contains("e") || t.contains("E")) {
                return Double.parseDouble(t);
            }
            return Long.parseLong(t);
        } catch (NumberFormatException ex) {
            throw error("Numero invalido: " + t);
        }
    }

    private Object leerLiteral(String palabra, Object valor) {
        if (!texto.startsWith(palabra, pos)) {
            throw error("Valor JSON no reconocido");
        }
        pos += palabra.length();
        return valor;
    }

    private void saltarEspacios() {
        while (pos < texto.length() && Character.isWhitespace(texto.charAt(pos))) {
            pos++;
        }
    }

    private char actual() {
        if (pos >= texto.length()) {
            throw error("Fin inesperado del JSON");
        }
        return texto.charAt(pos);
    }

    private void esperar(char c) {
        if (actual() != c) {
            throw error("Se esperaba '" + c + "'");
        }
        pos++;
    }

    private JsonException error(String mensaje) {
        return new JsonException(mensaje + " (posicion " + pos + ")");
    }
}
