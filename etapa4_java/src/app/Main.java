package app;

import carga.AdaptadorCatalogoC;
import carga.AdaptadorResultadosProlog;
import carga.DatosInvalidosException;
import carga.FuenteCombinaciones;
import controlador.ListaCombinaciones;
import criterios.FabricaCriterios;
import json.JsonException;
import modelo.Catalogo;
import modelo.Combinacion;
import vista.VentanaPrincipal;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada. Uso: java -jar cemestre.jar [resultados.json catalogo.json]
 * Carga los datos de Prolog y de C y abre la ventana.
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
            List<Combinacion> combinaciones = fuente.cargar();
            ListaCombinaciones lista =
                    new ListaCombinaciones(combinaciones, FabricaCriterios.criteriosDisponibles().get(0));
            SwingUtilities.invokeLater(() -> abrirVentana(lista));
        } catch (IOException | JsonException | DatosInvalidosException e) {
            System.err.println("Error al cargar los datos: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void abrirVentana(ListaCombinaciones lista) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // si no se puede, se usa el aspecto por defecto de Java
        }
        new VentanaPrincipal(lista).setVisible(true);
    }
}