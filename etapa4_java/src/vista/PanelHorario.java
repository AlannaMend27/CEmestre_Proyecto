package vista;

import modelo.BloqueHorario;
import modelo.Combinacion;
import modelo.Dia;
import modelo.Grupo;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JPanel;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

/** Dibuja el horario semanal de una combinacion, como el tec digital */
public final class PanelHorario extends JPanel implements Scrollable {

    //Margenes
    private static final int MARGEN_IZQ = 64;
    private static final int ALTO_ENCABEZADO = 36;
    private static final int MARGEN_INFERIOR = 12;

    /** Alto minimo de cada hora (filas) */
    private static final int MIN_ALTO_HORA = 56;

    /** Un bloque ya dibujado, para saber que mostrar cuando el mouse pasa por encima. */
    private record Dibujado(Rectangle area, Grupo grupo, BloqueHorario bloque) {
    }


    //Atributos que guardan el estado del panel
    private Combinacion combinacion;
    private final Map<String, Color> colores = new HashMap<>();
    private final List<Dibujado> dibujados = new ArrayList<>();
    private List<Dia> dias = new ArrayList<>();

    //Esto cambia, es base para no mostrar de mas, calcularRango los recalcula
    private int horaInicio = 7;
    private int horaFin = 18;


    public PanelHorario() {
        //Constructor 
        setBackground(Color.WHITE);
        setToolTipText("");   // activa los tooltips
    }

    /* Cambia la combinacion mostrada y vuelve a dibujar */
    public void setCombinacion(Combinacion nueva) {
        this.combinacion = nueva;
        calcularRango();
        revalidate();
        repaint();
    }

    /** Decide que dias y que horas se muestran, y le da un color a cada curso. */
    private void calcularRango() {

        //Empezamos desde cero, se vacian los colores de la combinacion anterior
        colores.clear();
        dias = new ArrayList<>(List.of(Dia.LUNES, Dia.MARTES, Dia.MIERCOLES, Dia.JUEVES, Dia.VIERNES));
        
        //Rango de horas, se usan minutos
        int minimo = 7 * 60;
        int maximo = 18 * 60;

        //Recorremos toda esa combinacion para msotrar el horario
        if (combinacion != null) {
            int indice = 0;
            for (Grupo g : combinacion.getGrupos()) {
                colores.put(g.clave(), Estilo.colorDelCurso(indice++));
                for (BloqueHorario b : g.getBloques()) {

                    //Obtenemos el rango maximo de las horas de ese horario
                    minimo = Math.min(minimo, b.getInicioMin());
                    maximo = Math.max(maximo, b.getFinMin());

                    //Si hay una clase con dia sabado se agrega
                    if (b.getDia() == Dia.SABADO && !dias.contains(Dia.SABADO)) {
                        dias.add(Dia.SABADO);
                    }
                }
            }
        }

        //Convertimos de nuevo a horas
        horaInicio = minimo / 60;
        horaFin = (maximo + 59) / 60;
    }

    /* Para obtener el tamanio perfecto del bloque de horarios */
    @Override
    public Dimension getPreferredSize() {
        int horas = Math.max(1, horaFin - horaInicio);
        return new Dimension(640, ALTO_ENCABEZADO + horas * MIN_ALTO_HORA + MARGEN_INFERIOR);
    }


    //Si el largo se pasa aniadimos un scroll
    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
        return 24;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
        return orientation == SwingConstants.VERTICAL ? visible.height - 24 : visible.width;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    /** Si la ventana es mas alta que el minimo, el horario se estira; si no, aparece la barra de scroll. */
    @Override
    public boolean getScrollableTracksViewportHeight() {
        return getParent() instanceof JViewport vista && vista.getHeight() > getPreferredSize().height;
    }

    @Override

    protected void paintComponent(Graphics g0) {

        //Dibuja el horario completo, con los nombres de los dias, las lienas de horas etc
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        dibujados.clear();

        //Si no hay nada seleccionado notifica
        if (combinacion == null) {
            g.setFont(Estilo.NORMAL);
            g.setColor(Estilo.TEXTO_SUAVE);
            String texto = "Selecciona una combinación para ver su horario";
            g.drawString(texto, (getWidth() - g.getFontMetrics().stringWidth(texto)) / 2, getHeight() / 2);
            g.dispose();
            return;
        }

        //Obtenemos el tamanio del panel
        int anchoColumna = (getWidth() - MARGEN_IZQ - 12) / dias.size();
        int horas = horaFin - horaInicio;
        double altoHora = (double) (getHeight() - ALTO_ENCABEZADO - MARGEN_INFERIOR) / horas;
        int derecha = MARGEN_IZQ + anchoColumna * dias.size();

        // nombres de los dias
        g.setFont(Estilo.SUBTITULO);
        g.setColor(Estilo.TEXTO);
        //Ajustamos recorriedno los dias (recordar por sabado)
        for (int i = 0; i < dias.size(); i++) {
            String nombre = dias.get(i).etiqueta();
            int x = MARGEN_IZQ + i * anchoColumna + (anchoColumna - g.getFontMetrics().stringWidth(nombre)) / 2;
            g.drawString(nombre, x, 23);
        }

        // lineas y etiquetas de hora, de igual manera
        g.setFont(Estilo.PEQUENA);
        for (int h = 0; h <= horas; h++) {
            int y = ALTO_ENCABEZADO + (int) (h * altoHora);
            g.setColor(Estilo.BORDE);
            g.drawLine(MARGEN_IZQ - 6, y, derecha, y);
            g.setColor(Estilo.TEXTO_SUAVE);
            g.drawString(String.format("%02d:00", horaInicio + h), 10, y + 4);
        }

        //Lineas verticales quie seaparan las columnas de los dias
        g.setColor(Estilo.BORDE);
        for (int i = 0; i <= dias.size(); i++) {
            int x = MARGEN_IZQ + i * anchoColumna;
            g.drawLine(x, ALTO_ENCABEZADO, x, ALTO_ENCABEZADO + (int) (horas * altoHora));
        }

        // bloques de clase, igual con los bloques de las clases
        for (Grupo grupo : combinacion.getGrupos()) {
            for (BloqueHorario bloque : grupo.getBloques()) {
                int columna = dias.indexOf(bloque.getDia());
                if (columna < 0) {
                    continue;
                }
                int x = MARGEN_IZQ + columna * anchoColumna + 3;
                int y = ALTO_ENCABEZADO + (int) ((bloque.getInicioMin() - horaInicio * 60) * altoHora / 60.0) + 1;
                int alto = (int) (bloque.duracionMin() * altoHora / 60.0) - 2;
                Rectangle area = new Rectangle(x, y, anchoColumna - 6, alto);
                dibujarBloque(g, area, grupo, bloque);
                dibujados.add(new Dibujado(area, grupo, bloque));
            }
        }
        g.dispose();
    }

    /** Dibuja un bloque fondo de color, franja lateral y el texto que quepa */
    private void dibujarBloque(Graphics2D g, Rectangle a, Grupo grupo, BloqueHorario bloque) {

        //Ponemos el fondo del bloque 
        Color color = colores.get(grupo.clave());
        RoundRectangle2D forma = new RoundRectangle2D.Float(a.x, a.y, a.width, a.height, 10, 10);
        g.setColor(color);
        g.fill(forma);

        //Dibujamos la franja oscura de la izquierda
        Shape recorteOriginal = g.getClip();
        g.clip(forma);
        g.setColor(color.darker());
        g.fillRect(a.x, a.y, 5, a.height);
        g.setClip(recorteOriginal);

        //Obtenemos las medias dl esto
        int ancho = a.width - 18;
        int x = a.x + 12;
        int y = a.y + 16;
        int limite = a.y + a.height - 5;   

        //El titulo siempre se dibuja
        g.setFont(Estilo.SUBTITULO.deriveFont(13f));
        FontMetrics negrita = g.getFontMetrics();
        String titulo = grupo.getCurso().getCodigo() + "  ·  G" + grupo.getNumeroGrupo();
        g.drawString(recortar(titulo, negrita, ancho), x, y);

        // cuantas lineas caben debajo del titulo?
        int caben = 0;
        for (int yy = y + 16; yy <= limite; yy += (caben == 0 ? 16 : 14)) {
            caben++;
        }
        if (caben == 0) {
            return;
        }


        //Decidimos que texto mostrar
        g.setFont(Estilo.PEQUENA);
        FontMetrics normal = g.getFontMetrics();

        //NOTA: AQUI ESTA LO QUE PIDE EL ENUNCIADO, como minimo
        List<String> nombre = partir(mayuscula(grupo.getCurso().getNombre()), normal, ancho, 2);
        // la hora siempre tiene prioridad sobre la segunda linea del nombre
        boolean conHora = caben >= 2;
        int lineasNombre = Math.min(nombre.size(), conHora ? caben - 1 : caben);
        if (lineasNombre < nombre.size()) {
            nombre = partir(mayuscula(grupo.getCurso().getNombre()), normal, ancho, lineasNombre);
        }

        //POr cada bloque o grupo y crece 16 hacia abajo
        y += 16;
        for (String linea : nombre) {
            g.drawString(linea, x, y);
            y += 14;
        }
        if (conHora) {
            g.setColor(Estilo.TEXTO_SUAVE);
            g.drawString(bloque.inicioTexto() + " - " + bloque.finTexto(), x, y);
        }
    }

    /** Parte un texto en lineas que quepan en el ancho dado  */
    private static List<String> partir(String texto, FontMetrics fm, int ancho, int maxLineas) {
        List<String> lineas = new ArrayList<>();
        String actual = "";
        for (String palabra : texto.split(" ")) {
            String prueba = actual.isEmpty() ? palabra : actual + " " + palabra;
            if (actual.isEmpty() || fm.stringWidth(prueba) <= ancho) {
                actual = prueba;
            } else {
                lineas.add(actual);
                actual = palabra;
            }
        }
        lineas.add(actual);
        if (lineas.size() > maxLineas) {
            lineas = new ArrayList<>(lineas.subList(0, maxLineas));
            lineas.set(maxLineas - 1, lineas.get(maxLineas - 1) + "…");
        }
        return lineas;
    }

    /** Recorta un texto con "..." si no cabe en el ancho dado. */
    private static String recortar(String texto, FontMetrics fm, int ancho) {
        if (fm.stringWidth(texto) <= ancho) {
            return texto;
        }
        String corto = texto;
        while (corto.length() > 1 && fm.stringWidth(corto + "…") > ancho) {
            corto = corto.substring(0, corto.length() - 1);
        }
        //asi
        return corto + "…";
    }

    private static String mayuscula(String texto) {
        return texto.isEmpty() ? texto : Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }

    /** Al pasar el mouse sobre un bloque muestra los datos completos del grupo. */
    @Override
    public String getToolTipText(MouseEvent e) {
        for (Dibujado d : dibujados) {
            if (d.area().contains(e.getPoint())) {
                Grupo g = d.grupo();
                return "<html><b>" + g.getCurso().getCodigo() + " - " + mayuscula(g.getCurso().getNombre())
                        + "</b><br>Grupo " + g.getNumeroGrupo() + " (" + g.getTipo() + ")"
                        + "<br>" + d.bloque()
                        + "<br>Profesor: " + String.join(", ", g.getProfesores()) + "</html>";
            }
        }
        return null;
    }
}