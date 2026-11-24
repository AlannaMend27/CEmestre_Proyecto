package cemestre.carga;

import cemestre.modelo.Razon;
import cemestre.modelo.RazonArea;
import cemestre.modelo.RazonBalance;
import cemestre.modelo.RazonIncompatibilidad;
import cemestre.modelo.SinRazon;
import java.util.List;

/**
 * Patron Factory: crea la subclase de Razon que corresponde al campo "regla"
 * del JSON de Prolog. Agregar una regla nueva implica una subclase y una linea aqui.
 */
public final class FabricaRazon {
    private FabricaRazon() {
    }

    public static Razon crear(String regla, List<String> detalle) {
        switch (regla) {
            case "balance":
                exigir(regla, detalle, 1);
                return new RazonBalance(detalle);
            case "area":
                exigir(regla, detalle, 1);
                return new RazonArea(detalle);
            case "incompatibilidad":
                exigir(regla, detalle, 2);
                return new RazonIncompatibilidad(detalle);
            default:
                throw new DatosInvalidosException("Regla desconocida en el resultado de Prolog: " + regla);
        }
    }

    public static Razon sinRazon() {
        return new SinRazon();
    }

    private static void exigir(String regla, List<String> detalle, int cantidad) {
        if (detalle.size() != cantidad) {
            throw new DatosInvalidosException("La regla '" + regla + "' debe traer " + cantidad
                    + " elemento(s) en detalle y trae " + detalle.size());
        }
    }
}
